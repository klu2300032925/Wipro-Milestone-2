USE vehicle_rental_db;

-- 1. Create offers table for Combos, Festive Deals, and Customer Perks
CREATE TABLE IF NOT EXISTS offers (
    id              BIGINT AUTO_INCREMENT PRIMARY KEY,
    title           VARCHAR(120) NOT NULL,
    badge           VARCHAR(40)  NOT NULL,
    offer_type      VARCHAR(30)  NOT NULL DEFAULT 'COMBO',
    discount_label  VARCHAR(50)  NOT NULL,
    description     VARCHAR(300) NOT NULL,
    perks           VARCHAR(400) NULL,
    coupon_code     VARCHAR(40)  NULL,
    theme           VARCHAR(30)  NOT NULL DEFAULT 'blue',
    valid_until     DATE         NOT NULL,
    featured        TINYINT(1)   NOT NULL DEFAULT 1,
    active          TINYINT(1)   NOT NULL DEFAULT 1,
    created_at      DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 2. Make all vehicle rental rates much more affordable in INR (Rs.)
UPDATE vehicles SET daily_price = 2499.00, hourly_price = 299.00 WHERE id = 1;  -- Toyota Camry XLE
UPDATE vehicles SET daily_price = 1899.00, hourly_price = 229.00 WHERE id = 2;  -- Honda Civic Touring
UPDATE vehicles SET daily_price = 1499.00, hourly_price = 179.00 WHERE id = 3;  -- Hyundai Creta SX
UPDATE vehicles SET daily_price = 2699.00, hourly_price = 319.00 WHERE id = 4;  -- Ford Endeavour Titanium
UPDATE vehicles SET daily_price = 899.00,  hourly_price = 119.00 WHERE id = 5;  -- Honda Jazz ZX
UPDATE vehicles SET daily_price = 3999.00, hourly_price = 449.00 WHERE id = 6;  -- Tesla Model 3 Long Range
UPDATE vehicles SET daily_price = 5499.00, hourly_price = 599.00 WHERE id = 7;  -- BMW 5 Series 530i
UPDATE vehicles SET daily_price = 2999.00, hourly_price = 349.00 WHERE id = 8;  -- Toyota Fortuner Legender
UPDATE vehicles SET daily_price = 1199.00, hourly_price = 149.00 WHERE registration_number = 'AP-16-HY-1101'; -- Hyundai Venue SX(O)
UPDATE vehicles SET daily_price = 5999.00, hourly_price = 649.00 WHERE registration_number = 'AP-16-VL-2201'; -- Volvo XC90 Recharge
UPDATE vehicles SET daily_price = 4799.00, hourly_price = 529.00 WHERE registration_number = 'AP-16-VL-2202'; -- Volvo XC60 B5
UPDATE vehicles SET daily_price = 2799.00, hourly_price = 329.00 WHERE registration_number = 'AP-16-TY-3301'; -- Toyota Camry Hybrid ZX
UPDATE vehicles SET daily_price = 1399.00, hourly_price = 169.00 WHERE registration_number = 'AP-16-HY-1102'; -- Hyundai Verna SX Turbo
UPDATE vehicles SET daily_price = 799.00,  hourly_price = 99.00  WHERE registration_number = 'AP-16-MS-4401'; -- Maruti Suzuki Swift ZXi+
UPDATE vehicles SET daily_price = 1299.00, hourly_price = 159.00 WHERE registration_number = 'AP-16-MS-4402'; -- Maruti Suzuki Grand Vitara
UPDATE vehicles SET daily_price = 1399.00, hourly_price = 169.00 WHERE registration_number = 'AP-16-TT-5501'; -- Tata Nexon EV Empowered
UPDATE vehicles SET daily_price = 2199.00, hourly_price = 259.00 WHERE registration_number = 'AP-16-MH-6601'; -- Mahindra XUV700 AX7
UPDATE vehicles SET daily_price = 1599.00, hourly_price = 189.00 WHERE registration_number = 'AP-16-KA-7701'; -- Kia Seltos GTX+
UPDATE vehicles SET daily_price = 6499.00, hourly_price = 699.00 WHERE registration_number = 'AP-16-MB-8801'; -- Mercedes-Benz E-Class E200
UPDATE vehicles SET daily_price = 5799.00, hourly_price = 649.00 WHERE registration_number = 'AP-16-AD-9901'; -- Audi Q5 Technology
UPDATE vehicles SET daily_price = 399.00,  hourly_price = 59.00  WHERE registration_number = 'AP-16-RE-1010'; -- Royal Enfield Classic 350

-- Sync existing booking #1 (Toyota Camry XLE) to the new affordable rate
UPDATE rental_charges
SET unit_rate = 2499.00, base_amount = 2499.00, tax_amount = 249.90, total_amount = 2748.90
WHERE booking_id = 1;

UPDATE payments
SET amount = 2748.90
WHERE booking_id = 1;

-- Sync existing maintenance cost to affordable Indian service rate
UPDATE maintenance SET cost = 6500.00 WHERE id = 1;

-- 3. Update existing coupons + add exciting combo coupons (idempotent)
UPDATE coupons
SET description = '10% off any booking (up to ₹750)', min_booking_amount = 500.00, max_discount_amount = 750.00
WHERE code = 'WELCOME10';

UPDATE coupons
SET description = 'Flat ₹300 off weekend bookings above ₹1,500', discount_value = 300.00, min_booking_amount = 1500.00, max_discount_amount = 300.00
WHERE code = 'WEEKEND25';

UPDATE coupons
SET description = '15% off luxury & multi-day trips (up to ₹2,000)', min_booking_amount = 3500.00, max_discount_amount = 2000.00
WHERE code = 'VIP15';

INSERT IGNORE INTO coupons (code, description, discount_type, discount_value, min_booking_amount, max_discount_amount, valid_from, valid_until, usage_limit, active) VALUES
('WELCOME15',    'First Ride Special: 15% OFF up to ₹1,000',            'PERCENTAGE', 15.00, 700.00,  1000.00, '2025-01-01', '2027-12-31', 1000, 1),
('WEEKENDCOMBO', 'Weekend Roadtrip Combo: Flat ₹350 OFF + Free GPS',    'FLAT',       350.00, 1500.00, 350.00,  '2025-01-01', '2027-12-31', 500,  1),
('FAMILYCOMBO',  'Family SUV Combo: 20% OFF up to ₹1,500 + Free Extras','PERCENTAGE', 20.00, 2500.00, 1500.00, '2025-01-01', '2027-12-31', 400,  1),
('LONGTRIP25',   'Long Trip Saver (3+ Days): 25% OFF up to ₹2,500',     'PERCENTAGE', 25.00, 4000.00, 2500.00, '2025-01-01', '2027-12-31', 400,  1),
('STUDENT10',    'Student City Saver: 10% OFF on budget cars & bikes',  'PERCENTAGE', 10.00, 350.00,  400.00,  '2025-01-01', '2027-12-31', 1000, 1),
('COUPLELUX',    'Luxury & Wedding Combo: Flat ₹999 OFF',               'FLAT',       999.00, 4500.00, 999.00,  '2025-01-01', '2027-12-31', 200,  1),
('EVGREEN20',    'Go Green EV Combo: 20% OFF + Free Fast Charging',     'PERCENTAGE', 20.00, 1200.00, 1000.00, '2025-01-01', '2027-12-31', 350,  1);

-- 4. Seed exciting Gamyra Combo Offers & Promotions (clear old duplicates safely on re-run)
DELETE FROM offers WHERE coupon_code IN ('WELCOME15','WEEKENDCOMBO','FAMILYCOMBO','LONGTRIP25','STUDENT10','COUPLELUX','EVGREEN20');

INSERT INTO offers (title, badge, offer_type, discount_label, description, perks, coupon_code, theme, valid_until, featured, active) VALUES
('Weekend Roadtrip Combo', 'BESTSELLER', 'COMBO', 'FLAT ₹350 OFF',
 'Turn Friday to Sunday into an effortless getaway with bonus kilometers and zero hidden charges.',
 'Free GPS Mount|Zero Security Deposit|Extra 100 KM Included|Free Cancellation',
 'WEEKENDCOMBO', 'blue', '2027-12-31', 1, 1),

('Family SUV Saver Pack', 'FAMILY COMBO', 'COMBO', '20% OFF',
 'Ideal for family outings in Venue, Creta, XUV700, Endeavour, or Volvo XC90.',
 'Free Child Safety Seat|Free Doorstep Pickup|Extra Luggage Rack|24/7 Highway Assist',
 'FAMILYCOMBO', 'teal', '2027-12-31', 1, 1),

('Long Trip Super Saver', 'MEGA DEAL', 'LONG_TRIP', 'UP TO 25% OFF',
 'Book for 3+ days and unlock our lowest effective daily rate with unlimited driving freedom.',
 'Unlimited Kilometers|Free FASTag Bonus|Priority Replacement Car|Zero Convenience Fee',
 'LONGTRIP25', 'purple', '2027-12-31', 1, 1),

('First Ride Welcome Bonus', 'NEW USER', 'FIRST_RIDE', '15% OFF',
 'New to Gamyra? Grab an instant welcome discount on your very first booking above ₹700.',
 'Instant Approval|Zero Booking Fee|Free 2-Hr Grace Buffer|Sanitized Cabin Guarantee',
 'WELCOME15', 'orange', '2027-12-31', 1, 1),

('Student City Cruiser Pack', 'BUDGET PICK', 'STUDENT', '10% OFF',
 'Ultra-affordable rides on Royal Enfield (₹399/d), Swift (₹799/d), and Jazz (₹899/d).',
 'Free Helmet / Phone Holder|Low Hourly Billing|Instant UPI Checkout|Flexible Return Time',
 'STUDENT10', 'green', '2027-12-31', 1, 1),

('Luxury & Wedding Combo', 'VIP COMBO', 'COMBO', 'FLAT ₹999 OFF',
 'Arrive in style with BMW, Volvo, Audi, or Mercedes-Benz for weddings, dates, and VIP events.',
 'Complimentary Ribbon Decor|Showroom Wash & Polish|Airport Meet & Greet|Dedicated Concierge',
 'COUPLELUX', 'gold', '2027-12-31', 1, 1),

('Go Green EV Combo', 'ECO BONUS', 'COMBO', '20% OFF',
 'Drive zero-emission electric cars like Tata Nexon EV or Tesla Model 3 at unbeatable rates.',
 'Free Fast Charging Credit|Zero Emission Ride|Whisper-Quiet Cabin|Priority Hub Pickup',
 'EVGREEN20', 'emerald', '2027-12-31', 1, 1);
