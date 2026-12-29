USE vehicle_rental_db;

-- Update existing vehicles (1-8) to realistic INR (Rs.) pricing
UPDATE vehicles SET daily_price = 5500.00, hourly_price = 750.00 WHERE id = 1;  -- Toyota Camry XLE
UPDATE vehicles SET daily_price = 4200.00, hourly_price = 580.00 WHERE id = 2;  -- Honda Civic Touring
UPDATE vehicles SET daily_price = 3200.00, hourly_price = 420.00 WHERE id = 3;  -- Hyundai Creta SX
UPDATE vehicles SET daily_price = 5200.00, hourly_price = 680.00 WHERE id = 4;  -- Ford Endeavour Titanium
UPDATE vehicles SET daily_price = 1800.00, hourly_price = 260.00 WHERE id = 5;  -- Honda Jazz ZX
UPDATE vehicles SET daily_price = 7500.00, hourly_price = 1050.00 WHERE id = 6; -- Tesla Model 3 Long Range
UPDATE vehicles SET daily_price = 12000.00, hourly_price = 1650.00 WHERE id = 7;-- BMW 5 Series 530i
UPDATE vehicles SET daily_price = 5800.00, hourly_price = 780.00 WHERE id = 8;  -- Toyota Fortuner Legender

-- Update existing booking #1 rental_charges and payment to match Toyota Camry XLE INR rate
UPDATE rental_charges
SET unit_rate = 5500.00, base_amount = 5500.00, discount_amount = 0.00, tax_amount = 550.00, total_amount = 6050.00
WHERE booking_id = 1 AND unit_rate = 65.00;

UPDATE payments
SET amount = 6050.00
WHERE booking_id = 1 AND amount = 71.50;

-- Update existing maintenance #1 cost to INR
UPDATE maintenance SET cost = 12500.00 WHERE id = 1 AND cost = 420.00;

-- Update coupons to realistic INR amounts
UPDATE coupons
SET description = '10% off your first rental booking (up to ₹2,000)',
    min_booking_amount = 1500.00,
    max_discount_amount = 2000.00
WHERE code = 'WELCOME10';

UPDATE coupons
SET description = 'Flat ₹500 discount on bookings over ₹3,000',
    discount_value = 500.00,
    min_booking_amount = 3000.00,
    max_discount_amount = 500.00
WHERE code = 'WEEKEND25';

UPDATE coupons
SET description = '15% off luxury and multi-day rentals (up to ₹5,000)',
    min_booking_amount = 8000.00,
    max_discount_amount = 5000.00
WHERE code = 'VIP15';

-- Add additional popular brands (idempotent)
INSERT IGNORE INTO vehicle_brands (name, country, description) VALUES
('Volvo', 'Sweden', 'Safety-focused Scandinavian luxury SUVs and sedans'),
('Maruti Suzuki', 'India', 'India''s most trusted, fuel-efficient hatchbacks and SUVs'),
('Tata', 'India', 'Sturdy Indian passenger vehicles and leading EVs'),
('Mahindra', 'India', 'Bold, feature-packed SUVs built for Indian highways'),
('Kia', 'South Korea', 'Stylish connected SUVs and compact crossovers'),
('Mercedes-Benz', 'Germany', 'Iconic luxury sedans and executive performance cars'),
('Audi', 'Germany', 'Sophisticated German engineering with quattro performance'),
('Royal Enfield', 'India', 'Classic cruisers built for city and touring rides');

-- Add rich fleet vehicles (idempotent via unique registration_number)
INSERT IGNORE INTO vehicles (
    name, brand_id, category_id, model, registration_number,
    fuel_type, transmission, seating_capacity, manufacturing_year,
    daily_price, hourly_price, image_url, description, color, mileage, status
) VALUES
('Hyundai Venue SX(O)', (SELECT id FROM vehicle_brands WHERE name='Hyundai'), (SELECT id FROM vehicle_categories WHERE name='SUV'), 'Venue 2024', 'AP-16-HY-1101', 'Petrol', 'Automatic', 5, 2024, 2400.00, 320.00, '/images/suv.svg', 'Compact urban SUV with connected infotainment, electric sunroof, wireless charging, and smooth DCT.', 'Fiery Red', '18 km/l', 'AVAILABLE'),
('Volvo XC90 Recharge', (SELECT id FROM vehicle_brands WHERE name='Volvo'), (SELECT id FROM vehicle_categories WHERE name='SUV'), 'XC90 2024', 'AP-16-VL-2201', 'Hybrid', 'Automatic', 7, 2024, 13500.00, 1850.00, '/images/luxury.svg', 'Flagship 7-seater Scandinavian luxury SUV featuring plug-in hybrid power, Bowers & Wilkins audio, and air suspension.', 'Crystal White', '36 km/l', 'AVAILABLE'),
('Volvo XC60 B5', (SELECT id FROM vehicle_brands WHERE name='Volvo'), (SELECT id FROM vehicle_categories WHERE name='Luxury'), 'XC60 2024', 'AP-16-VL-2202', 'Petrol', 'Automatic', 5, 2024, 10500.00, 1450.00, '/images/luxury.svg', 'Refined luxury crossover with panoramic sunroof, Pilot Assist, and plush Nappa leather cabin.', 'Onyx Black', '13 km/l', 'AVAILABLE'),
('Toyota Camry Hybrid ZX', (SELECT id FROM vehicle_brands WHERE name='Toyota'), (SELECT id FROM vehicle_categories WHERE name='Sedan'), 'Camry 2025', 'AP-16-TY-3301', 'Hybrid', 'Automatic', 5, 2025, 5800.00, 790.00, '/images/sedan.svg', 'Latest-generation hybrid Camry offering whisper-quiet cruising, reclining rear seats, and executive comfort.', 'Platinum White', '23 km/l', 'AVAILABLE'),
('Hyundai Verna SX Turbo', (SELECT id FROM vehicle_brands WHERE name='Hyundai'), (SELECT id FROM vehicle_categories WHERE name='Sedan'), 'Verna 2024', 'AP-16-HY-1102', 'Petrol', 'Automatic', 5, 2024, 2800.00, 380.00, '/images/sedan.svg', 'Sleek turbo-petrol sedan with dual 10.25-inch displays, ventilated front seats, and Level 2 ADAS.', 'Abyss Black', '20 km/l', 'AVAILABLE'),
('Maruti Suzuki Swift ZXi+', (SELECT id FROM vehicle_brands WHERE name='Maruti Suzuki'), (SELECT id FROM vehicle_categories WHERE name='Hatchback'), 'Swift 2024', 'AP-16-MS-4401', 'Petrol', 'Manual', 5, 2024, 1500.00, 220.00, '/images/hatchback.svg', 'Peppy, ultra-efficient city hatchback ideal for everyday commutes and quick weekend errands.', 'Sizzling Red', '24 km/l', 'AVAILABLE'),
('Maruti Suzuki Grand Vitara', (SELECT id FROM vehicle_brands WHERE name='Maruti Suzuki'), (SELECT id FROM vehicle_categories WHERE name='SUV'), 'Grand Vitara 2024', 'AP-16-MS-4402', 'Hybrid', 'Automatic', 5, 2024, 2700.00, 360.00, '/images/suv.svg', 'Fuel-saving strong-hybrid SUV with panoramic sunroof, 360-degree camera, and heads-up display.', 'Nexa Blue', '27 km/l', 'AVAILABLE'),
('Tata Nexon EV Empowered', (SELECT id FROM vehicle_brands WHERE name='Tata'), (SELECT id FROM vehicle_categories WHERE name='Electric'), 'Nexon EV 2024', 'AP-16-TT-5501', 'Electric', 'Automatic', 5, 2024, 2900.00, 390.00, '/images/electric.svg', 'India''s favorite electric SUV with 400+ km range, fast charging, V2L support, and 5-star safety rating.', 'Empowered Oxide', '420 km/charge', 'AVAILABLE'),
('Mahindra XUV700 AX7', (SELECT id FROM vehicle_brands WHERE name='Mahindra'), (SELECT id FROM vehicle_categories WHERE name='SUV'), 'XUV700 2024', 'AP-16-MH-6601', 'Diesel', 'Automatic', 7, 2024, 4200.00, 560.00, '/images/suv.svg', 'Powerful 7-seater highway cruiser with Skyroof, Sony 3D audio, and smart ADAS safety suite.', 'Midnight Black', '16 km/l', 'AVAILABLE'),
('Kia Seltos GTX+', (SELECT id FROM vehicle_brands WHERE name='Kia'), (SELECT id FROM vehicle_categories WHERE name='SUV'), 'Seltos 2024', 'AP-16-KA-7701', 'Petrol', 'Automatic', 5, 2024, 3300.00, 440.00, '/images/suv.svg', 'Sporty compact SUV loaded with Bose audio, dual-zone climate control, and ambient lighting.', 'Pewter Olive', '17 km/l', 'AVAILABLE'),
('Mercedes-Benz E-Class E200', (SELECT id FROM vehicle_brands WHERE name='Mercedes-Benz'), (SELECT id FROM vehicle_categories WHERE name='Luxury'), 'E-Class 2024', 'AP-16-MB-8801', 'Petrol', 'Automatic', 5, 2024, 14000.00, 1900.00, '/images/luxury.svg', 'Executive long-wheelbase luxury sedan crafted for VIP travel, weddings, and corporate events.', 'Obsidian Black', '13 km/l', 'AVAILABLE'),
('Audi Q5 Technology', (SELECT id FROM vehicle_brands WHERE name='Audi'), (SELECT id FROM vehicle_categories WHERE name='Luxury'), 'Q5 2024', 'AP-16-AD-9901', 'Petrol', 'Automatic', 5, 2024, 12500.00, 1700.00, '/images/luxury.svg', 'All-wheel-drive luxury SUV combining refined comfort, virtual cockpit, and agile handling.', 'Navarra Blue', '13 km/l', 'AVAILABLE'),
('Royal Enfield Classic 350', (SELECT id FROM vehicle_brands WHERE name='Royal Enfield'), (SELECT id FROM vehicle_categories WHERE name='Two-Wheeler'), 'Classic 350', 'AP-16-RE-1010', 'Petrol', 'Manual', 2, 2024, 900.00, 140.00, '/images/twowheeler.svg', 'Iconic cruiser motorcycle ideal for coastal rides, city trips, and weekend highway tours.', 'Halcyon Green', '35 km/l', 'AVAILABLE');
