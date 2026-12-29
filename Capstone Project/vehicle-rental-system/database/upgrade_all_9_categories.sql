USE vehicle_rental_db;

-- 1. Add sub_type column safely if it doesn't exist yet
SET @col_exists := (
  SELECT COUNT(*) FROM INFORMATION_SCHEMA.COLUMNS
  WHERE TABLE_SCHEMA = 'vehicle_rental_db' AND TABLE_NAME = 'vehicles' AND COLUMN_NAME = 'sub_type'
);
SET @sql_stmt := IF(@col_exists = 0, 'ALTER TABLE vehicles ADD COLUMN sub_type VARCHAR(60) NULL AFTER category_id', 'SELECT 1');
PREPARE stmt FROM @sql_stmt;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- 2. Fix existing paid bookings stuck in PENDING -> CONFIRMED, and mark their vehicles BOOKED
UPDATE bookings b
JOIN rental_charges rc ON rc.booking_id = b.id
JOIN (
  SELECT booking_id, COALESCE(SUM(amount), 0) AS total_paid
  FROM payments
  WHERE status = 'PAID'
  GROUP BY booking_id
) p ON p.booking_id = b.id
SET b.status = 'CONFIRMED'
WHERE b.status = 'PENDING' AND rc.total_amount > 0 AND p.total_paid >= rc.total_amount;

UPDATE vehicles v
JOIN bookings b ON b.vehicle_id = v.id
LEFT JOIN maintenance m ON m.vehicle_id = v.id AND m.status = 'IN_PROGRESS'
SET v.status = 'BOOKED'
WHERE b.status IN ('CONFIRMED', 'ACTIVE') AND m.id IS NULL;

-- 3. Configure the exact 9 neat Vehicle Categories (preserving existing IDs 1,4,5,6 so FKs stay intact)
UPDATE vehicle_categories SET name = 'Four-Wheelers', description = 'Hatchbacks, Sedans, Compact SUVs, SUVs, MUV/MPVs & Family Cars', active = 1 WHERE id = 1;
UPDATE vehicle_categories SET active = 0 WHERE id IN (2, 3);
UPDATE vehicle_categories SET name = 'Luxury Vehicles', description = 'Premium Hatchbacks, Luxury Sedans, SUVs, Vans & Sports Cars', active = 1 WHERE id = 4;
UPDATE vehicle_categories SET name = 'Electric Vehicles (EVs)', description = 'Zero-emission E-Scooters, E-Bikes, E-Autos, E-Cars, E-Cargo & E-Buses', active = 1 WHERE id = 5;
UPDATE vehicle_categories SET name = 'Two-Wheelers', description = 'Scooters, Commuter Bikes, Sports Bikes, Premium Bikes & E-Scooters', active = 1 WHERE id = 6;

INSERT INTO vehicle_categories (id, name, description, active) VALUES
(7,  'Three-Wheelers', 'Passenger Autos, Electric Autos, Cargo Autos & E-Rickshaws', 1),
(8,  'Heavy-Duty Vehicles', 'Light, Medium, Heavy-Duty, Multi-Axle & Trailer Trucks', 1),
(9,  'Heavy Load / Cargo Vehicles', 'Mini Trucks, Pickups, Tippers, Container, Flatbed & Refrigerated Trucks', 1),
(10, 'Passenger Transport Vehicles', 'Passenger Vans, Mini Buses, School Buses, Tourist Buses & Luxury Coaches', 1),
(11, 'Commercial Vehicles', 'Delivery Vans, Goods Carriers, Cargo Pickups & Commercial Vans', 1)
ON DUPLICATE KEY UPDATE
  name = VALUES(name),
  description = VALUES(description),
  active = 1;

-- 4. Reassign existing vehicles (1-21) cleanly into the 9 categories with sub_type & fresh SVGs
UPDATE vehicles SET category_id = 1, sub_type = 'Sedan Car',     image_url = '/images/sedan.svg'     WHERE id IN (1, 2, 12, 13);
UPDATE vehicles SET category_id = 1, sub_type = 'SUV',           image_url = '/images/suv.svg'       WHERE id IN (3, 4, 8, 15, 17, 18);
UPDATE vehicles SET category_id = 1, sub_type = 'Compact SUV',   image_url = '/images/suv.svg'       WHERE id = 9;
UPDATE vehicles SET category_id = 1, sub_type = 'Hatchback Car', image_url = '/images/hatchback.svg' WHERE id IN (5, 14);
UPDATE vehicles SET category_id = 5, sub_type = 'Electric Car',  image_url = '/images/electric.svg'  WHERE id IN (6, 16);
UPDATE vehicles SET category_id = 4, sub_type = 'Luxury Sedan',  image_url = '/images/luxury.svg'    WHERE id IN (7, 19);
UPDATE vehicles SET category_id = 4, sub_type = 'Luxury SUV',    image_url = '/images/luxury.svg'    WHERE id IN (10, 11, 20);
UPDATE vehicles SET category_id = 6, sub_type = 'Premium Bike',  image_url = '/images/bike.svg'      WHERE id = 21;

-- 5. Add all requested brands (idempotent)
INSERT IGNORE INTO vehicle_brands (name, country, description) VALUES
('Hero', 'India', 'India''s largest two-wheeler manufacturer'),
('TVS', 'India', 'Reliable scooters, commuter bikes, Apache sports bikes & EVs'),
('Suzuki', 'Japan', 'Refined scooters and efficient passenger vehicles'),
('Bajaj', 'India', 'Popular bikes, auto rickshaws & electric Chetak scooters'),
('Yamaha', 'Japan', 'Performance-oriented sports motorcycles'),
('KTM', 'Austria', 'High-performance street & adventure motorcycles'),
('Ola Electric', 'India', 'Next-gen smart electric scooters'),
('Ather', 'India', 'Premium intelligent electric scooters'),
('Piaggio', 'Italy', 'Iconic passenger and cargo three-wheelers'),
('Lohia', 'India', 'Electric rickshaws and last-mile passenger EVs'),
('YC Electric', 'India', 'Affordable passenger e-rickshaws'),
('Renault', 'France', 'Budget-friendly hatchbacks and compact crossovers'),
('Nissan', 'Japan', 'Compact SUVs and modern passenger vehicles'),
('Eicher', 'India', 'Commercial trucks, buses, and fleet solutions'),
('Ashok Leyland', 'India', 'Heavy-duty trucks, tippers, and passenger buses'),
('BharatBenz', 'Germany', 'Heavy commercial trucks, tippers, and trailers'),
('Scania', 'Sweden', 'Premium trailer trucks and luxury touring coaches'),
('Isuzu', 'Japan', 'Durable pickup trucks and utility vehicles'),
('Force', 'India', 'Traveller vans and group passenger transport'),
('Mini', 'United Kingdom', 'Iconic compact premium hatchbacks'),
('Jeep', 'United States', 'Capable premium SUVs built for adventure'),
('MG', 'United Kingdom', 'Connected premium SUVs and urban EVs'),
('Land Rover', 'United Kingdom', 'Flagship British luxury SUVs'),
('Porsche', 'Germany', 'Legendary German sports and performance cars'),
('Hero Electric', 'India', 'Accessible electric scooters for city commutes'),
('Revolt', 'India', 'AI-enabled electric commuter motorcycles'),
('Oben', 'India', 'Performance electric city motorcycles'),
('Euler', 'India', 'Heavy-duty electric commercial cargo three-wheelers'),
('Olectra', 'India', 'Zero-emission electric buses for modern transit'),
('JBM', 'India', 'Smart electric city and intercity buses');

-- 6. Seed complete fleet across ALL 9 CATEGORIES (affordable to premium, idempotent via registration_number)
INSERT IGNORE INTO vehicles (
    name, brand_id, category_id, sub_type, model, registration_number,
    fuel_type, transmission, seating_capacity, manufacturing_year,
    daily_price, hourly_price, image_url, description, color, mileage, status
) VALUES
-- === 1. TWO-WHEELERS (category_id = 6) ===
('Hero Pleasure Plus',       (SELECT id FROM vehicle_brands WHERE name='Hero'),         6, 'Scooter',         'Pleasure+ 2024', 'AP-16-TW-1001', 'Petrol',   'Automatic', 2, 2024,  249.00,  35.00, '/images/scooter.svg', 'Lightweight city scooter ideal for quick errands and college commutes.', 'Matte Gray', '50 km/l', 'AVAILABLE'),
('Honda Activa 6G',          (SELECT id FROM vehicle_brands WHERE name='Honda'),        6, 'Scooter',         'Activa 6G',      'AP-16-TW-1002', 'Petrol',   'Automatic', 2, 2024,  299.00,  42.00, '/images/scooter.svg', 'India''s favorite dependable scooter with smooth engine and under-seat storage.', 'Pearl Blue', '48 km/l', 'AVAILABLE'),
('TVS Jupiter 125',          (SELECT id FROM vehicle_brands WHERE name='TVS'),          6, 'Scooter',         'Jupiter 125',    'AP-16-TW-1003', 'Petrol',   'Automatic', 2, 2024,  319.00,  45.00, '/images/scooter.svg', 'Comfort-first family scooter with spacious boot and external fuel fill.', 'Titanium Grey', '50 km/l', 'AVAILABLE'),
('Suzuki Access 125',        (SELECT id FROM vehicle_brands WHERE name='Suzuki'),       6, 'Scooter',         'Access 125',     'AP-16-TW-1004', 'Petrol',   'Automatic', 2, 2024,  349.00,  49.00, '/images/scooter.svg', 'Peppy 125cc scooter with Bluetooth console and effortless pickup.', 'Pearl White', '45 km/l', 'AVAILABLE'),
('Hero Splendor Plus',       (SELECT id FROM vehicle_brands WHERE name='Hero'),         6, 'Commuter Bike',   'Splendor+ 2024', 'AP-16-TW-1005', 'Petrol',   'Manual',    2, 2024,  279.00,  39.00, '/images/bike.svg',    'Ultra-economical commuter bike built for unbeatable mileage and reliability.', 'Black Silver', '65 km/l', 'AVAILABLE'),
('Hero HF Deluxe',           (SELECT id FROM vehicle_brands WHERE name='Hero'),         6, 'Commuter Bike',   'HF Deluxe',      'AP-16-TW-1006', 'Petrol',   'Manual',    2, 2024,  259.00,  35.00, '/images/bike.svg',    'Budget-friendly everyday motorcycle with low running cost.', 'Nexus Blue', '65 km/l', 'AVAILABLE'),
('Honda Shine 125',          (SELECT id FROM vehicle_brands WHERE name='Honda'),        6, 'Commuter Bike',   'Shine 125',      'AP-16-TW-1007', 'Petrol',   'Manual',    2, 2024,  329.00,  45.00, '/images/bike.svg',    'Refined 125cc commuter offering silky gearbox and comfortable seating.', 'Geny Grey', '55 km/l', 'AVAILABLE'),
('Bajaj Platina 110',        (SELECT id FROM vehicle_brands WHERE name='Bajaj'),        6, 'Commuter Bike',   'Platina 110',    'AP-16-TW-1008', 'Petrol',   'Manual',    2, 2024,  269.00,  38.00, '/images/bike.svg',    'Mileage champion commuter motorcycle with plush suspension.', 'Ebony Black', '70 km/l', 'AVAILABLE'),
('Yamaha R15 V4',            (SELECT id FROM vehicle_brands WHERE name='Yamaha'),       6, 'Sports Bike',     'R15 V4 2024',    'AP-16-TW-1009', 'Petrol',   'Manual',    2, 2024,  699.00,  99.00, '/images/bike.svg',    'Track-inspired faired sports bike with quickshifter and traction control.', 'Racing Blue', '40 km/l', 'AVAILABLE'),
('KTM Duke 250',             (SELECT id FROM vehicle_brands WHERE name='KTM'),          6, 'Sports Bike',     'Duke 250',       'AP-16-TW-1010', 'Petrol',   'Manual',    2, 2024,  799.00, 110.00, '/images/bike.svg',    'Sharp naked streetfighter with exhilarating acceleration and dual-channel ABS.', 'Electronic Orange', '32 km/l', 'AVAILABLE'),
('TVS Apache RTR 200',       (SELECT id FROM vehicle_brands WHERE name='TVS'),          6, 'Sports Bike',     'Apache RTR 200', 'AP-16-TW-1011', 'Petrol',   'Manual',    2, 2024,  599.00,  85.00, '/images/bike.svg',    'Agile street sports bike with ride modes and slipper clutch.', 'Pearl White', '38 km/l', 'AVAILABLE'),
('Bajaj Pulsar NS200',       (SELECT id FROM vehicle_brands WHERE name='Bajaj'),        6, 'Sports Bike',     'Pulsar NS200',   'AP-16-TW-1012', 'Petrol',   'Manual',    2, 2024,  549.00,  79.00, '/images/bike.svg',    'Muscular naked bike built for thrilling city and highway rides.', 'Pewter Grey', '36 km/l', 'AVAILABLE'),
('Royal Enfield Himalayan',  (SELECT id FROM vehicle_brands WHERE name='Royal Enfield'),6, 'Premium Bike',    'Himalayan 450',  'AP-16-TW-1013', 'Petrol',   'Manual',    2, 2024,  999.00, 139.00, '/images/bike.svg',    'Long-travel adventure tourer engineered for highways, ghats, and trails.', 'Slate Blue', '30 km/l', 'AVAILABLE'),
('KTM Adventure 390',        (SELECT id FROM vehicle_brands WHERE name='KTM'),          6, 'Premium Bike',    '390 Adventure',  'AP-16-TW-1014', 'Petrol',   'Manual',    2, 2024, 1199.00, 169.00, '/images/bike.svg',    'Feature-packed adventure motorcycle with TFT dash and cruise capability.', 'Orange White', '28 km/l', 'AVAILABLE'),
('Ola S1 Pro',               (SELECT id FROM vehicle_brands WHERE name='Ola Electric'), 6, 'Electric Scooter','S1 Pro Gen 2',   'AP-16-TW-1015', 'Electric', 'Automatic', 2, 2024,  349.00,  49.00, '/images/scooter.svg', 'High-range smart electric scooter with Hyper mode and touchscreen.', 'Jet Black', '195 km/charge', 'AVAILABLE'),
('TVS iQube ST',             (SELECT id FROM vehicle_brands WHERE name='TVS'),          6, 'Electric Scooter','iQube ST',       'AP-16-TW-1016', 'Electric', 'Automatic', 2, 2024,  329.00,  46.00, '/images/scooter.svg', 'Silent family electric scooter with smart navigation and reverse assist.', 'Copper Bronze', '145 km/charge', 'AVAILABLE'),
('Ather Rizta Z',            (SELECT id FROM vehicle_brands WHERE name='Ather'),        6, 'Electric Scooter','Rizta Z',        'AP-16-TW-1017', 'Electric', 'Automatic', 2, 2024,  369.00,  52.00, '/images/scooter.svg', 'Spacious family e-scooter with skid control and huge under-seat storage.', 'Pangong Blue', '160 km/charge', 'AVAILABLE'),
('Bajaj Chetak Premium',     (SELECT id FROM vehicle_brands WHERE name='Bajaj'),        6, 'Electric Scooter','Chetak 2024',    'AP-16-TW-1018', 'Electric', 'Automatic', 2, 2024,  359.00,  49.00, '/images/scooter.svg', 'Metal-body classic-modern electric scooter ideal for stylish city travel.', 'Indigo Metallic', '126 km/charge', 'AVAILABLE'),

-- === 2. THREE-WHEELERS (category_id = 7) ===
('Bajaj RE Compact',         (SELECT id FROM vehicle_brands WHERE name='Bajaj'),        7, 'Passenger Auto',  'RE 2024',        'AP-16-TH-2001', 'Petrol',   'Manual',    4, 2024,  499.00,  69.00, '/images/auto.svg', 'Dependable passenger auto rickshaw for city rides and local events.', 'Green Yellow', '35 km/l', 'AVAILABLE'),
('Piaggio Ape City',         (SELECT id FROM vehicle_brands WHERE name='Piaggio'),      7, 'Passenger Auto',  'Ape City 2024',  'AP-16-TH-2002', 'Diesel',   'Manual',    4, 2024,  549.00,  75.00, '/images/auto.svg', 'Spacious passenger auto offering smooth city suspension.', 'Yellow Black', '36 km/l', 'AVAILABLE'),
('TVS King Deluxe',          (SELECT id FROM vehicle_brands WHERE name='TVS'),          7, 'Passenger Auto',  'King Deluxe',    'AP-16-TH-2003', 'Petrol',   'Manual',    4, 2024,  519.00,  72.00, '/images/auto.svg', 'Comfortable 3-wheeler with low maintenance and durable body.', 'Green', '34 km/l', 'AVAILABLE'),
('Mahindra Treo Auto',       (SELECT id FROM vehicle_brands WHERE name='Mahindra'),     7, 'Electric Auto',   'Treo 2024',      'AP-16-TH-2004', 'Electric', 'Automatic', 4, 2024,  449.00,  65.00, '/images/auto.svg', 'Zero-emission electric auto rickshaw with zero vibration and smooth ride.', 'White Blue', '130 km/charge', 'AVAILABLE'),
('Piaggio Ape E-City',       (SELECT id FROM vehicle_brands WHERE name='Piaggio'),      7, 'Electric Auto',   'Ape E-City',     'AP-16-TH-2005', 'Electric', 'Automatic', 4, 2024,  479.00,  69.00, '/images/auto.svg', 'Smart electric passenger auto featuring swappable battery convenience.', 'Eco Green', '110 km/charge', 'AVAILABLE'),
('Bajaj RE E-TEC 9.0',       (SELECT id FROM vehicle_brands WHERE name='Bajaj'),        7, 'Electric Auto',   'RE E-TEC 9.0',   'AP-16-TH-2006', 'Electric', 'Automatic', 4, 2024,  499.00,  72.00, '/images/auto.svg', 'Next-gen electric auto rickshaw delivering high range and safety.', 'Teal White', '178 km/charge', 'AVAILABLE'),
('Piaggio Ape Xtra LDX',     (SELECT id FROM vehicle_brands WHERE name='Piaggio'),      7, 'Cargo Auto',      'Ape Xtra LDX',   'AP-16-TH-2007', 'Diesel',   'Manual',    2, 2024,  649.00,  89.00, '/images/cargo.svg', 'Heavy-duty cargo auto perfect for shop supplies and local shifting.', 'Cargo Yellow', '28 km/l', 'AVAILABLE'),
('Bajaj Maxima Cargo',       (SELECT id FROM vehicle_brands WHERE name='Bajaj'),        7, 'Cargo Auto',      'Maxima C',       'AP-16-TH-2008', 'Diesel',   'Manual',    2, 2024,  679.00,  95.00, '/images/cargo.svg', 'Rugged 3-wheeler loader designed for high payload urban delivery.', 'Blue', '30 km/l', 'AVAILABLE'),
('Lohia Comfort E-Rickshaw', (SELECT id FROM vehicle_brands WHERE name='Lohia'),        7, 'E-Rickshaw',      'Comfort 2024',   'AP-16-TH-2009', 'Electric', 'Automatic', 5, 2024,  399.00,  59.00, '/images/auto.svg', 'Affordable passenger e-rickshaw for campus, resort, and town commutes.', 'Ocean Blue', '100 km/charge', 'AVAILABLE'),
('YC Electric Yatri',        (SELECT id FROM vehicle_brands WHERE name='YC Electric'),  7, 'E-Rickshaw',      'Yatri 2024',     'AP-16-TH-2010', 'Electric', 'Automatic', 5, 2024,  379.00,  55.00, '/images/auto.svg', 'Spacious passenger e-rickshaw ideal for low-cost short-distance travel.', 'Red Silver', '95 km/charge', 'AVAILABLE'),

-- === 3. FOUR-WHEELERS (category_id = 1) ===
('Maruti Alto K10 VXi',      (SELECT id FROM vehicle_brands WHERE name='Maruti Suzuki'),1, 'Hatchback Car',   'Alto K10 2024',  'AP-16-FW-3001', 'Petrol',   'Manual',    5, 2024,  649.00,  89.00, '/images/hatchback.svg', 'Most affordable city car with easy parking and superb fuel economy.', 'White', '24 km/l', 'AVAILABLE'),
('Renault Kwid Climber',     (SELECT id FROM vehicle_brands WHERE name='Renault'),      1, 'Hatchback Car',   'Kwid 2024',      'AP-16-FW-3002', 'Petrol',   'Automatic', 5, 2024,  699.00,  95.00, '/images/hatchback.svg', 'SUV-inspired budget hatchback with touchscreen and high ground clearance.', 'Zanskar Blue', '22 km/l', 'AVAILABLE'),
('Tata Tiago XZ+',           (SELECT id FROM vehicle_brands WHERE name='Tata'),         1, 'Hatchback Car',   'Tiago 2024',     'AP-16-FW-3003', 'Petrol',   'Manual',    5, 2024,  799.00, 109.00, '/images/hatchback.svg', 'Safe and solidly built hatchback with Harman audio system.', 'Daytona Grey', '20 km/l', 'AVAILABLE'),
('Maruti Dzire ZXi+',        (SELECT id FROM vehicle_brands WHERE name='Maruti Suzuki'),1, 'Sedan Car',       'Dzire 2024',     'AP-16-FW-3004', 'Petrol',   'Automatic', 5, 2024, 1099.00, 145.00, '/images/sedan.svg', 'Top-selling compact sedan ideal for airport transfers and family trips.', 'Gallant Red', '23 km/l', 'AVAILABLE'),
('Hyundai Aura SX',          (SELECT id FROM vehicle_brands WHERE name='Hyundai'),      1, 'Sedan Car',       'Aura 2024',      'AP-16-FW-3005', 'Petrol',   'Manual',    5, 2024, 1049.00, 139.00, '/images/sedan.svg', 'Comfortable compact sedan with roomy boot and rear AC vents.', 'Starry Night', '21 km/l', 'AVAILABLE'),
('Honda Amaze VX',           (SELECT id FROM vehicle_brands WHERE name='Honda'),        1, 'Sedan Car',       'Amaze 2024',     'AP-16-FW-3006', 'Petrol',   'Automatic', 5, 2024, 1149.00, 149.00, '/images/sedan.svg', 'Smooth CVT sedan offering spacious rear cabin and refined ride.', 'Lunar Silver', '19 km/l', 'AVAILABLE'),
('Honda City ZX',            (SELECT id FROM vehicle_brands WHERE name='Honda'),        1, 'Sedan Car',       'City 2024',      'AP-16-FW-3007', 'Petrol',   'Automatic', 5, 2024, 1599.00, 199.00, '/images/sedan.svg', 'Iconic executive sedan with Honda Sensing ADAS and plush seating.', 'Obsidian Blue', '18 km/l', 'AVAILABLE'),
('Tata Punch Creative',      (SELECT id FROM vehicle_brands WHERE name='Tata'),         1, 'Compact SUV',     'Punch 2024',     'AP-16-FW-3008', 'Petrol',   'Automatic', 5, 2024, 1099.00, 145.00, '/images/suv.svg', '5-star rated micro-SUV ideal for both city lanes and rough roads.', 'Tornado Blue', '20 km/l', 'AVAILABLE'),
('Nissan Magnite XV',        (SELECT id FROM vehicle_brands WHERE name='Nissan'),       1, 'Compact SUV',     'Magnite 2024',   'AP-16-FW-3009', 'Petrol',   'Automatic', 5, 2024, 1049.00, 139.00, '/images/suv.svg', 'Value-packed compact SUV with 360-degree camera and turbo performance.', 'Flare Garnet', '20 km/l', 'AVAILABLE'),
('Hyundai Exter SX',         (SELECT id FROM vehicle_brands WHERE name='Hyundai'),      1, 'Compact SUV',     'Exter 2024',     'AP-16-FW-3010', 'Petrol',   'Automatic', 5, 2024, 1099.00, 145.00, '/images/suv.svg', 'Feature-rich compact SUV with dashcam, sunroof, and 6 airbags.', 'Ranger Khaki', '19 km/l', 'AVAILABLE'),
('Tata Nexon Fearless',      (SELECT id FROM vehicle_brands WHERE name='Tata'),         1, 'Compact SUV',     'Nexon 2024',     'AP-16-FW-3011', 'Petrol',   'Automatic', 5, 2024, 1299.00, 169.00, '/images/suv.svg', 'Bold 5-star compact SUV with ventilated seats and digital cockpit.', 'Purple', '17 km/l', 'AVAILABLE'),
('Toyota Urban Cruiser Hyryder',(SELECT id FROM vehicle_brands WHERE name='Toyota'),    1, 'SUV',             'Hyryder 2024',   'AP-16-FW-3012', 'Hybrid',   'Automatic', 5, 2024, 1699.00, 219.00, '/images/suv.svg', 'Strong-hybrid family SUV with outstanding mileage and panoramic sunroof.', 'Cave Black', '27 km/l', 'AVAILABLE'),
('Maruti Ertiga ZXi+',       (SELECT id FROM vehicle_brands WHERE name='Maruti Suzuki'),1, 'MUV / MPV',       'Ertiga 2024',    'AP-16-FW-3013', 'Petrol',   'Automatic', 7, 2024, 1499.00, 189.00, '/images/suv.svg', 'Practical 7-seater family MPV with low cost and ample legroom.', 'Splendid Silver', '20 km/l', 'AVAILABLE'),
('Kia Carens Luxury Plus',   (SELECT id FROM vehicle_brands WHERE name='Kia'),          1, 'MUV / MPV',       'Carens 2024',    'AP-16-FW-3014', 'Diesel',   'Automatic', 7, 2024, 1799.00, 229.00, '/images/suv.svg', 'Premium 7-seat recreational vehicle with ventilated seats and air purifier.', 'Imperial Blue', '21 km/l', 'AVAILABLE'),
('Toyota Innova Crysta VX',  (SELECT id FROM vehicle_brands WHERE name='Toyota'),       1, 'MUV / MPV',       'Innova Crysta',  'AP-16-FW-3015', 'Diesel',   'Manual',    7, 2024, 2199.00, 279.00, '/images/suv.svg', 'India''s most trusted long-distance highway touring MPV.', 'Super White', '14 km/l', 'AVAILABLE'),

-- === 4. HEAVY-DUTY VEHICLES (category_id = 8) ===
('Tata 407 Gold SFC',        (SELECT id FROM vehicle_brands WHERE name='Tata'),         8, 'Light Commercial Truck', '407 Gold',    'AP-16-HD-4001', 'Diesel', 'Manual', 3, 2024, 2499.00, 320.00, '/images/truck.svg', 'Versatile light commercial truck ideal for regional freight and logistics.', 'White', '10 km/l', 'AVAILABLE'),
('Eicher Pro 2049',          (SELECT id FROM vehicle_brands WHERE name='Eicher'),       8, 'Light Commercial Truck', 'Pro 2049',    'AP-16-HD-4002', 'Diesel', 'Manual', 3, 2024, 2599.00, 340.00, '/images/truck.svg', 'Efficient urban-to-highway light truck with tight turning radius.', 'Blue White', '11 km/l', 'AVAILABLE'),
('Tata LPT 1618',            (SELECT id FROM vehicle_brands WHERE name='Tata'),         8, 'Medium-Duty Truck',      'LPT 1618',    'AP-16-HD-4003', 'Diesel', 'Manual', 3, 2024, 3999.00, 499.00, '/images/truck.svg', 'High-payload medium-duty truck suited for intercity wholesale movement.', 'Saffron', '6 km/l', 'AVAILABLE'),
('Ashok Leyland Ecomet 1415',(SELECT id FROM vehicle_brands WHERE name='Ashok Leyland'),8, 'Medium-Duty Truck',      'Ecomet 1415', 'AP-16-HD-4004', 'Diesel', 'Manual', 3, 2024, 4199.00, 520.00, '/images/truck.svg', 'Reliable medium-duty hauler engineered for tough highway schedules.', 'Green White', '7 km/l', 'AVAILABLE'),
('Tata Signa 2823.K',        (SELECT id FROM vehicle_brands WHERE name='Tata'),         8, 'Heavy-Duty Truck',       'Signa 2823',  'AP-16-HD-4005', 'Diesel', 'Manual', 3, 2024, 5999.00, 749.00, '/images/truck.svg', 'Flagship heavy-duty truck built for industrial and infrastructure loads.', 'White Orange', '4.5 km/l', 'AVAILABLE'),
('BharatBenz 3523R',         (SELECT id FROM vehicle_brands WHERE name='BharatBenz'),   8, 'Multi-Axle Truck',       '3523R',       'AP-16-HD-4006', 'Diesel', 'Manual', 3, 2024, 6999.00, 849.00, '/images/truck.svg', 'German-engineered multi-axle truck delivering long-haul durability.', 'Silver', '4 km/l', 'AVAILABLE'),
('Volvo FH16 Trailer Truck', (SELECT id FROM vehicle_brands WHERE name='Volvo'),        8, 'Trailer Truck',          'FH16',        'AP-16-HD-4007', 'Diesel', 'Automatic', 2, 2024, 8999.00, 1099.00, '/images/truck.svg', 'Heavy prime-mover trailer truck built for oversized interstate cargo.', 'Metallic Blue', '3.5 km/l', 'AVAILABLE'),
('Scania R500 Trailer',      (SELECT id FROM vehicle_brands WHERE name='Scania'),       8, 'Trailer Truck',          'R500 V8',     'AP-16-HD-4008', 'Diesel', 'Automatic', 2, 2024, 9499.00, 1149.00, '/images/truck.svg', 'High-torque V8 trailer tractor offering premium driver ergonomics.', 'Crimson', '3.5 km/l', 'AVAILABLE'),

-- === 5. HEAVY LOAD / CARGO VEHICLES (category_id = 9) ===
('Tata Ace Gold Diesel',     (SELECT id FROM vehicle_brands WHERE name='Tata'),         9, 'Mini Truck',         'Ace Gold',       'AP-16-CG-5001', 'Diesel', 'Manual', 2, 2024,  999.00, 149.00, '/images/cargo.svg', 'Popular mini truck (Chota Hathi) perfect for home shifting and retail loads.', 'White', '22 km/l', 'AVAILABLE'),
('Ashok Leyland Dost+',      (SELECT id FROM vehicle_brands WHERE name='Ashok Leyland'),9, 'Mini Truck',         'Dost+ 2024',     'AP-16-CG-5002', 'Diesel', 'Manual', 2, 2024, 1299.00, 179.00, '/images/cargo.svg', 'High-payload compact goods carrier with spacious cargo deck.', 'Cream White', '19 km/l', 'AVAILABLE'),
('Mahindra Bolero Pickup',   (SELECT id FROM vehicle_brands WHERE name='Mahindra'),     9, 'Pickup Truck',       'Bolero Pickup',  'AP-16-CG-5003', 'Diesel', 'Manual', 2, 2024, 1499.00, 199.00, '/images/cargo.svg', 'Rugged utility pickup trusted across farms, construction sites, and towns.', 'White', '17 km/l', 'AVAILABLE'),
('Tata Yodha 2.0',           (SELECT id FROM vehicle_brands WHERE name='Tata'),         9, 'Pickup Truck',       'Yodha 2.0',      'AP-16-CG-5004', 'Diesel', 'Manual', 2, 2024, 1599.00, 215.00, '/images/cargo.svg', 'Strong 2-ton payload pickup designed for heavy rural & urban hauls.', 'White', '15 km/l', 'AVAILABLE'),
('Isuzu D-Max S-Cab',        (SELECT id FROM vehicle_brands WHERE name='Isuzu'),        9, 'Pickup Truck',       'D-Max S-Cab',    'AP-16-CG-5005', 'Diesel', 'Manual', 5, 2024, 1999.00, 259.00, '/images/cargo.svg', 'Dual-purpose crew-cab pickup combining 5 seats with generous load bed.', 'Silver', '14 km/l', 'AVAILABLE'),
('Tata Signa Tipper',        (SELECT id FROM vehicle_brands WHERE name='Tata'),         9, 'Tipper / Dump Truck','Signa 2823.TK',  'AP-16-CG-5006', 'Diesel', 'Manual', 3, 2024, 5499.00, 699.00, '/images/truck.svg', 'Hydraulic dump tipper suited for sand, gravel, and construction debris.', 'Yellow', '4 km/l', 'AVAILABLE'),
('Ashok Leyland Container',  (SELECT id FROM vehicle_brands WHERE name='Ashok Leyland'),9, 'Container Truck',    'AVTR Container', 'AP-16-CG-5007', 'Diesel', 'Manual', 3, 2024, 4999.00, 649.00, '/images/truck.svg', 'Weatherproof enclosed container truck for secure e-commerce & electronics.', 'White Blue', '5 km/l', 'AVAILABLE'),
('BharatBenz Flatbed Truck', (SELECT id FROM vehicle_brands WHERE name='BharatBenz'),   9, 'Flatbed Truck',      '1923C Flatbed',  'AP-16-CG-5008', 'Diesel', 'Manual', 3, 2024, 5299.00, 679.00, '/images/truck.svg', 'Open flatbed carrier built for machinery, steel beams, and pipes.', 'Grey', '4.5 km/l', 'AVAILABLE'),
('Eicher Refrigerated Reefer',(SELECT id FROM vehicle_brands WHERE name='Eicher'),      9, 'Refrigerated Truck', 'Pro 3015 Reefer','AP-16-CG-5009', 'Diesel', 'Manual', 3, 2024, 5799.00, 729.00, '/images/truck.svg', 'Temperature-controlled reefer truck for pharma, dairy, and fresh produce.', 'Arctic White', '5.5 km/l', 'AVAILABLE'),

-- === 6. PASSENGER TRANSPORT VEHICLES (category_id = 10) ===
('Maruti Eeco 7-Seater',     (SELECT id FROM vehicle_brands WHERE name='Maruti Suzuki'),10, 'Passenger Van',   'Eeco 2024',       'AP-16-PT-6001', 'Petrol', 'Manual', 7, 2024, 1199.00, 159.00, '/images/commercial.svg', 'Practical group van for short city transfers, outings, and staff shuttles.', 'White', '19 km/l', 'AVAILABLE'),
('Force Traveller 17-Seater',(SELECT id FROM vehicle_brands WHERE name='Force'),        10, 'Passenger Van',   'Traveller 3700',  'AP-16-PT-6002', 'Diesel', 'Manual', 17, 2024, 3499.00, 449.00, '/images/bus.svg', 'AC pushback-seat traveller ideal for family pilgrimages and corporate tours.', 'Pearl White', '11 km/l', 'AVAILABLE'),
('Tata Winger 15-Seater',    (SELECT id FROM vehicle_brands WHERE name='Tata'),         10, 'Mini Bus',        'Winger Tourist',  'AP-16-PT-6003', 'Diesel', 'Manual', 15, 2024, 2999.00, 389.00, '/images/bus.svg', 'Smooth monocoque mini bus with individual AC vents and ample luggage space.', 'Silver', '12 km/l', 'AVAILABLE'),
('Eicher Starline School Bus',(SELECT id FROM vehicle_brands WHERE name='Eicher'),      10, 'School Bus',      'Starline 32S',    'AP-16-PT-6004', 'Diesel', 'Manual', 32, 2024, 4499.00, 569.00, '/images/bus.svg', 'Safety-certified school & institution bus with GPS tracking and speed limiter.', 'School Yellow', '8 km/l', 'AVAILABLE'),
('Ashok Leyland Tourist Bus',(SELECT id FROM vehicle_brands WHERE name='Ashok Leyland'),10, 'Tourist Bus',     'Viking 45S AC',   'AP-16-PT-6005', 'Diesel', 'Manual', 45, 2024, 6999.00, 849.00, '/images/bus.svg', 'Full-size AC tourist coach built for weddings, group trips, and excursions.', 'White Teal', '6 km/l', 'AVAILABLE'),
('Volvo 9600 Luxury Coach',  (SELECT id FROM vehicle_brands WHERE name='Volvo'),        10, 'Luxury Coach',    '9600 Multi-Axle', 'AP-16-PT-6006', 'Diesel', 'Automatic', 45, 2024, 11999.00, 1499.00, '/images/bus.svg', 'Ultra-luxury air-suspension Volvo coach with recliner seats and entertainment.', 'Royal White', '4.5 km/l', 'AVAILABLE'),

-- === 7. COMMERCIAL VEHICLES (category_id = 11) ===
('Maruti Eeco Cargo',        (SELECT id FROM vehicle_brands WHERE name='Maruti Suzuki'),11, 'Delivery Van',           'Eeco Cargo',   'AP-16-CM-7001', 'Petrol', 'Manual', 2, 2024,  999.00, 139.00, '/images/commercial.svg', 'Compact covered delivery van great for courier, grocery, and bakery fleets.', 'White', '20 km/l', 'AVAILABLE'),
('Tata Intra V50',           (SELECT id FROM vehicle_brands WHERE name='Tata'),         11, 'Delivery Van',           'Intra V50',    'AP-16-CM-7002', 'Diesel', 'Manual', 2, 2024, 1399.00, 189.00, '/images/commercial.svg', 'Smart commercial pickup with high payload and effortless city maneuverability.', 'White', '17 km/l', 'AVAILABLE'),
('Mahindra Supro Profit',    (SELECT id FROM vehicle_brands WHERE name='Mahindra'),     11, 'Delivery Van',           'Supro Cargo',  'AP-16-CM-7003', 'Diesel', 'Manual', 2, 2024, 1299.00, 175.00, '/images/commercial.svg', 'Dependable enclosed van engineered for daily B2B deliveries.', 'Diamond White', '21 km/l', 'AVAILABLE'),
('Mahindra Jeeto Plus',      (SELECT id FROM vehicle_brands WHERE name='Mahindra'),     11, 'Goods Carrier',          'Jeeto Plus',   'AP-16-CM-7004', 'Diesel', 'Manual', 2, 2024,  899.00, 125.00, '/images/cargo.svg', 'Economical last-mile goods carrier built for tight city streets.', 'White', '28 km/l', 'AVAILABLE'),
('Mahindra Cold-Chain Van',  (SELECT id FROM vehicle_brands WHERE name='Mahindra'),     11, 'Refrigerated Delivery',  'Supro Reefer', 'AP-16-CM-7005', 'Diesel', 'Manual', 2, 2024, 2499.00, 329.00, '/images/commercial.svg', 'Insulated chilled delivery van for ice cream, flowers, and medicines.', 'Ice White', '16 km/l', 'AVAILABLE'),

-- === 8. LUXURY VEHICLES (category_id = 4) ===
('Mini Cooper S',            (SELECT id FROM vehicle_brands WHERE name='Mini'),         4, 'Premium Hatchback', 'Cooper S 2024',  'AP-16-LX-8001', 'Petrol', 'Automatic', 4, 2024, 3999.00, 499.00, '/images/hatchback.svg', 'Iconic British go-kart handling hatchback with panoramic glass roof.', 'British Racing Green', '15 km/l', 'AVAILABLE'),
('BMW 3 Series Gran Limo',   (SELECT id FROM vehicle_brands WHERE name='BMW'),          4, 'Luxury Sedan',      '330Li M Sport',  'AP-16-LX-8002', 'Petrol', 'Automatic', 5, 2024, 4999.00, 599.00, '/images/luxury.svg', 'Long-wheelbase German luxury sedan with dynamic drive and ambient lighting.', 'Mineral White', '14 km/l', 'AVAILABLE'),
('Mercedes-Benz C-Class',    (SELECT id FROM vehicle_brands WHERE name='Mercedes-Benz'),4, 'Luxury Sedan',      'C200 2024',      'AP-16-LX-8003', 'Petrol', 'Automatic', 5, 2024, 5299.00, 629.00, '/images/luxury.svg', 'Baby S-Class interior with vertical OLED display and effortless refinement.', 'Selenite Grey', '14 km/l', 'AVAILABLE'),
('Audi A4 Technology',       (SELECT id FROM vehicle_brands WHERE name='Audi'),         4, 'Luxury Sedan',      'A4 2024',        'AP-16-LX-8004', 'Petrol', 'Automatic', 5, 2024, 4699.00, 569.00, '/images/luxury.svg', 'Refined luxury sedan featuring Bang & Olufsen audio and virtual cockpit.', 'Mythos Black', '15 km/l', 'AVAILABLE'),
('Jeep Meridian Overland',   (SELECT id FROM vehicle_brands WHERE name='Jeep'),         4, 'Premium SUV',       'Meridian 4x4',   'AP-16-LX-8005', 'Diesel', 'Automatic', 7, 2024, 3499.00, 429.00, '/images/suv.svg', 'Refined 7-seater 4x4 SUV built for luxury highway and hill-station drives.', 'Velvet Red', '14 km/l', 'AVAILABLE'),
('MG Gloster Savvy',         (SELECT id FROM vehicle_brands WHERE name='MG'),           4, 'Premium SUV',       'Gloster 2024',   'AP-16-LX-8006', 'Diesel', 'Automatic', 7, 2024, 3299.00, 399.00, '/images/suv.svg', 'Full-size tech-loaded SUV featuring Level-1 ADAS and massaging seats.', 'Metal Black', '12 km/l', 'AVAILABLE'),
('BMW X5 xDrive40i',         (SELECT id FROM vehicle_brands WHERE name='BMW'),          4, 'Luxury SUV',        'X5 2024',        'AP-16-LX-8007', 'Petrol', 'Automatic', 5, 2024, 7499.00, 899.00, '/images/luxury.svg', 'Flagship athletic luxury SUV with air suspension and curved OLED dash.', 'Skyscraper Grey', '12 km/l', 'AVAILABLE'),
('Range Rover Velar',        (SELECT id FROM vehicle_brands WHERE name='Land Rover'),   4, 'Luxury SUV',        'Velar 2024',     'AP-16-LX-8008', 'Diesel', 'Automatic', 5, 2024, 8999.00, 1049.00, '/images/luxury.svg', 'Minimalist British luxury SUV exuding unmatched elegance and presence.', 'Santorini Black', '13 km/l', 'AVAILABLE'),
('Kia Carnival Limousine',   (SELECT id FROM vehicle_brands WHERE name='Kia'),          4, 'Premium Van',       'Carnival 2024',  'AP-16-LX-8009', 'Diesel', 'Automatic', 7, 2024, 4299.00, 529.00, '/images/luxury.svg', 'VIP lounge MPV with powered sliding doors and ottoman captain seats.', 'Glacier White', '14 km/l', 'AVAILABLE'),
('Toyota Vellfire VIP',      (SELECT id FROM vehicle_brands WHERE name='Toyota'),       4, 'Premium Van',       'Vellfire Hybrid','AP-16-LX-8010', 'Hybrid', 'Automatic', 7, 2024, 8499.00, 999.00, '/images/luxury.svg', 'Executive private-jet-like cabin with reclining executive lounges.', 'Burning Black', '16 km/l', 'AVAILABLE'),
('Porsche 911 Carrera',      (SELECT id FROM vehicle_brands WHERE name='Porsche'),      4, 'Sports Car',        '911 Carrera',    'AP-16-LX-8011', 'Petrol', 'Automatic', 2, 2024, 14999.00, 1899.00, '/images/luxury.svg', 'Iconic rear-engine sports car built for weddings, shoots & dream drives.', 'Guards Red', '9 km/l', 'AVAILABLE'),

-- === 9. ELECTRIC VEHICLES (EVs) (category_id = 5) ===
('Hero Electric Optima',     (SELECT id FROM vehicle_brands WHERE name='Hero Electric'),5, 'Electric Scooter',  'Optima CX 5.0',  'AP-16-EV-9001', 'Electric', 'Automatic', 2, 2024,  249.00,  35.00, '/images/scooter.svg', 'Zero-emission affordable e-scooter perfect for campus and short errands.', 'Blue', '135 km/charge', 'AVAILABLE'),
('Revolt RV400',             (SELECT id FROM vehicle_brands WHERE name='Revolt'),       5, 'Electric Bike',     'RV400 2024',     'AP-16-EV-9002', 'Electric', 'Automatic', 2, 2024,  449.00,  65.00, '/images/bike.svg', 'Smart electric commuter motorcycle with artificial exhaust sound & swappable battery.', 'Stealth Black', '150 km/charge', 'AVAILABLE'),
('Oben Rorr',                (SELECT id FROM vehicle_brands WHERE name='Oben'),         5, 'Electric Bike',     'Rorr 2024',      'AP-16-EV-9003', 'Electric', 'Automatic', 2, 2024,  499.00,  69.00, '/images/bike.svg', 'High-torque urban electric bike offering 100 km/h top speed and fast charge.', 'Voltaic Yellow', '187 km/charge', 'AVAILABLE'),
('Tata Tiago EV XZ+',        (SELECT id FROM vehicle_brands WHERE name='Tata'),         5, 'Electric Car',      'Tiago EV LR',    'AP-16-EV-9004', 'Electric', 'Automatic', 5, 2024, 1099.00, 145.00, '/images/electric.svg', 'Affordable electric city hatchback with quiet drive and fast charging.', 'Teal Blue', '315 km/charge', 'AVAILABLE'),
('MG Comet EV Plush',        (SELECT id FROM vehicle_brands WHERE name='MG'),           5, 'Electric Car',      'Comet EV 2024',  'AP-16-EV-9005', 'Electric', 'Automatic', 4, 2024,  899.00, 119.00, '/images/electric.svg', 'Ultra-compact smart city EV with dual 10.25-inch screens and easy parking.', 'Candy White', '230 km/charge', 'AVAILABLE'),
('Tata Punch EV Empowered',  (SELECT id FROM vehicle_brands WHERE name='Tata'),         5, 'Electric Car',      'Punch EV LR',    'AP-16-EV-9006', 'Electric', 'Automatic', 5, 2024, 1299.00, 165.00, '/images/electric.svg', '5-star electric compact SUV featuring ventilated seats and frunk storage.', 'Seaweed Green', '421 km/charge', 'AVAILABLE'),
('Tata Ace EV',              (SELECT id FROM vehicle_brands WHERE name='Tata'),         5, 'Electric Commercial','Ace EV 2024',   'AP-16-EV-9007', 'Electric', 'Automatic', 2, 2024, 1199.00, 159.00, '/images/commercial.svg', 'Zero-emission commercial cargo truck ideal for green city deliveries.', 'White Green', '154 km/charge', 'AVAILABLE'),
('Euler HiLoad EV',          (SELECT id FROM vehicle_brands WHERE name='Euler'),        5, 'Electric Commercial','HiLoad EV',     'AP-16-EV-9008', 'Electric', 'Automatic', 2, 2024,  799.00, 109.00, '/images/cargo.svg', 'High-payload electric cargo 3-wheeler built for last-mile logistics.', 'White Blue', '170 km/charge', 'AVAILABLE'),
('Olectra K9 Electric Bus',  (SELECT id FROM vehicle_brands WHERE name='Olectra'),      5, 'Electric Bus',      'K9 City AC',     'AP-16-EV-9009', 'Electric', 'Automatic', 40, 2024, 7999.00, 999.00, '/images/bus.svg', 'Silent, zero-emission air-conditioned electric bus for corporate & event shuttles.', 'Electric Green', '250 km/charge', 'AVAILABLE'),
('JBM Eco-Life EV Bus',      (SELECT id FROM vehicle_brands WHERE name='JBM'),          5, 'Electric Bus',      'Eco-Life 12m',   'AP-16-EV-9010', 'Electric', 'Automatic', 42, 2024, 8499.00, 1049.00, '/images/bus.svg', 'Modern low-floor smart electric bus with USB charging & CCTV.', 'White Teal', '280 km/charge', 'AVAILABLE');

-- 7. Lower minimum booking amount for affordable starter coupons so scooters/bikes/autos can apply them easily!
UPDATE coupons SET min_booking_amount = 150.00, description = '10% off ANY vehicle including scooters & bikes (up to ₹750)' WHERE code = 'WELCOME10';
UPDATE coupons SET min_booking_amount = 200.00, description = 'Student City Saver: 10% OFF scooters, bikes & budget cars' WHERE code = 'STUDENT10';
UPDATE coupons SET min_booking_amount = 300.00, description = 'First Ride Special: 15% OFF up to ₹1,000 on all vehicles' WHERE code = 'WELCOME15';
UPDATE coupons SET min_booking_amount = 500.00, description = 'Go Green EV Combo: 20% OFF on e-scooters, e-autos, e-cars & e-buses' WHERE code = 'EVGREEN20';
