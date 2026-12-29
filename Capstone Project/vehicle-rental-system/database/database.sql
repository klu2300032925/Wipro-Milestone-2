-- =====================================================================
-- Vehicle Rental Management System - MySQL 8.0 Schema & Initial Seed
-- Database: vehicle_rental_db
-- =====================================================================

CREATE DATABASE IF NOT EXISTS vehicle_rental_db
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE vehicle_rental_db;

SET FOREIGN_KEY_CHECKS = 0;
DROP TABLE IF EXISTS `returns`;
DROP TABLE IF EXISTS maintenance;
DROP TABLE IF EXISTS payments;
DROP TABLE IF EXISTS rental_charges;
DROP TABLE IF EXISTS bookings;
DROP TABLE IF EXISTS coupons;
DROP TABLE IF EXISTS vehicles;
DROP TABLE IF EXISTS vehicle_brands;
DROP TABLE IF EXISTS vehicle_categories;
DROP TABLE IF EXISTS customers;
DROP TABLE IF EXISTS admins;
SET FOREIGN_KEY_CHECKS = 1;

-- 1. Admins
CREATE TABLE admins (
    id              BIGINT AUTO_INCREMENT PRIMARY KEY,
    username        VARCHAR(60)  NOT NULL,
    email           VARCHAR(120) NOT NULL,
    password_hash   VARCHAR(255) NOT NULL,
    full_name       VARCHAR(120) NOT NULL,
    phone           VARCHAR(25)  NULL,
    role            VARCHAR(30)  NOT NULL DEFAULT 'ADMIN',
    active          TINYINT(1)   NOT NULL DEFAULT 1,
    created_at      DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at      DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT uk_admins_username UNIQUE (username),
    CONSTRAINT uk_admins_email UNIQUE (email)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 2. Customers
CREATE TABLE customers (
    id                      BIGINT AUTO_INCREMENT PRIMARY KEY,
    full_name               VARCHAR(120) NOT NULL,
    email                   VARCHAR(120) NOT NULL,
    password_hash           VARCHAR(255) NOT NULL,
    phone                   VARCHAR(25)  NOT NULL,
    address                 VARCHAR(300) NULL,
    date_of_birth           DATE         NULL,
    driving_license_number  VARCHAR(60)  NULL,
    license_expiry_date     DATE         NULL,
    id_proof_type           VARCHAR(40)  NULL,
    id_proof_number         VARCHAR(60)  NULL,
    verification_status     VARCHAR(20)  NOT NULL DEFAULT 'PENDING',
    active                  TINYINT(1)   NOT NULL DEFAULT 1,
    created_at              DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at              DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT uk_customers_email UNIQUE (email),
    CONSTRAINT uk_customers_license UNIQUE (driving_license_number),
    CONSTRAINT chk_customers_verification CHECK (verification_status IN ('PENDING', 'VERIFIED', 'REJECTED'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 3. Vehicle Categories
CREATE TABLE vehicle_categories (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    name        VARCHAR(80)  NOT NULL,
    description VARCHAR(255) NULL,
    active      TINYINT(1)   NOT NULL DEFAULT 1,
    created_at  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uk_vehicle_categories_name UNIQUE (name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 4. Vehicle Brands
CREATE TABLE vehicle_brands (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    name        VARCHAR(80)  NOT NULL,
    country     VARCHAR(80)  NULL,
    description VARCHAR(255) NULL,
    active      TINYINT(1)   NOT NULL DEFAULT 1,
    created_at  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uk_vehicle_brands_name UNIQUE (name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 5. Vehicles
CREATE TABLE vehicles (
    id                  BIGINT AUTO_INCREMENT PRIMARY KEY,
    name                VARCHAR(120)   NOT NULL,
    brand_id            BIGINT         NOT NULL,
    category_id         BIGINT         NOT NULL,
    model               VARCHAR(80)    NOT NULL,
    registration_number VARCHAR(40)    NOT NULL,
    fuel_type           VARCHAR(30)    NOT NULL,
    transmission        VARCHAR(30)    NOT NULL,
    seating_capacity    INT            NOT NULL,
    manufacturing_year  INT            NOT NULL,
    daily_price         DECIMAL(10,2)  NOT NULL,
    hourly_price        DECIMAL(10,2)  NOT NULL,
    image_url           VARCHAR(500)   NULL,
    description         TEXT           NULL,
    color               VARCHAR(40)    NULL,
    mileage             VARCHAR(40)    NULL,
    status              VARCHAR(20)    NOT NULL DEFAULT 'AVAILABLE',
    created_at          DATETIME       NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at          DATETIME       NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT uk_vehicles_reg_no UNIQUE (registration_number),
    CONSTRAINT fk_vehicles_brand FOREIGN KEY (brand_id) REFERENCES vehicle_brands(id) ON DELETE RESTRICT,
    CONSTRAINT fk_vehicles_category FOREIGN KEY (category_id) REFERENCES vehicle_categories(id) ON DELETE RESTRICT,
    CONSTRAINT chk_vehicles_status CHECK (status IN ('AVAILABLE', 'BOOKED', 'MAINTENANCE')),
    CONSTRAINT chk_vehicles_seats CHECK (seating_capacity > 0),
    CONSTRAINT chk_vehicles_daily_price CHECK (daily_price > 0),
    CONSTRAINT chk_vehicles_hourly_price CHECK (hourly_price > 0),
    INDEX idx_vehicles_status (status),
    INDEX idx_vehicles_category (category_id),
    INDEX idx_vehicles_brand (brand_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 6. Coupons
CREATE TABLE coupons (
    id                  BIGINT AUTO_INCREMENT PRIMARY KEY,
    code                VARCHAR(40)    NOT NULL,
    description         VARCHAR(255)   NULL,
    discount_type       VARCHAR(20)    NOT NULL,
    discount_value      DECIMAL(10,2)  NOT NULL,
    min_booking_amount  DECIMAL(10,2)  NOT NULL DEFAULT 0.00,
    max_discount_amount DECIMAL(10,2)  NULL,
    valid_from          DATE           NOT NULL,
    valid_until         DATE           NOT NULL,
    usage_limit         INT            NULL,
    used_count          INT            NOT NULL DEFAULT 0,
    active              TINYINT(1)     NOT NULL DEFAULT 1,
    created_at          DATETIME       NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uk_coupons_code UNIQUE (code),
    CONSTRAINT chk_coupons_type CHECK (discount_type IN ('PERCENTAGE', 'FLAT')),
    CONSTRAINT chk_coupons_value CHECK (discount_value > 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 7. Bookings
CREATE TABLE bookings (
    id                      BIGINT AUTO_INCREMENT PRIMARY KEY,
    booking_code            VARCHAR(40)  NOT NULL,
    customer_id             BIGINT       NOT NULL,
    vehicle_id              BIGINT       NOT NULL,
    coupon_id               BIGINT       NULL,
    pickup_datetime         DATETIME     NOT NULL,
    return_datetime         DATETIME     NOT NULL,
    actual_return_datetime  DATETIME     NULL,
    pickup_location         VARCHAR(200) NOT NULL,
    dropoff_location        VARCHAR(200) NOT NULL,
    rental_mode             VARCHAR(20)  NOT NULL DEFAULT 'DAILY',
    status                  VARCHAR(20)  NOT NULL DEFAULT 'PENDING',
    notes                   TEXT         NULL,
    rejection_reason        VARCHAR(300) NULL,
    created_at              DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at              DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT uk_bookings_code UNIQUE (booking_code),
    CONSTRAINT fk_bookings_customer FOREIGN KEY (customer_id) REFERENCES customers(id) ON DELETE RESTRICT,
    CONSTRAINT fk_bookings_vehicle FOREIGN KEY (vehicle_id) REFERENCES vehicles(id) ON DELETE RESTRICT,
    CONSTRAINT fk_bookings_coupon FOREIGN KEY (coupon_id) REFERENCES coupons(id) ON DELETE SET NULL,
    CONSTRAINT chk_bookings_mode CHECK (rental_mode IN ('DAILY', 'HOURLY')),
    CONSTRAINT chk_bookings_status CHECK (status IN ('PENDING', 'CONFIRMED', 'ACTIVE', 'COMPLETED', 'CANCELLED')),
    INDEX idx_bookings_vehicle_dates (vehicle_id, status, pickup_datetime, return_datetime),
    INDEX idx_bookings_customer (customer_id),
    INDEX idx_bookings_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 8. Rental Charges
CREATE TABLE rental_charges (
    id                   BIGINT AUTO_INCREMENT PRIMARY KEY,
    booking_id           BIGINT        NOT NULL,
    billing_unit         VARCHAR(20)   NOT NULL,
    units_billed         INT           NOT NULL,
    unit_rate            DECIMAL(10,2) NOT NULL,
    base_amount          DECIMAL(10,2) NOT NULL,
    discount_amount      DECIMAL(10,2) NOT NULL DEFAULT 0.00,
    late_fee             DECIMAL(10,2) NOT NULL DEFAULT 0.00,
    damage_fee           DECIMAL(10,2) NOT NULL DEFAULT 0.00,
    tax_amount           DECIMAL(10,2) NOT NULL DEFAULT 0.00,
    total_amount         DECIMAL(10,2) NOT NULL,
    calculated_at        DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at           DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT uk_rental_charges_booking UNIQUE (booking_id),
    CONSTRAINT fk_rental_charges_booking FOREIGN KEY (booking_id) REFERENCES bookings(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 9. Payments
CREATE TABLE payments (
    id                    BIGINT AUTO_INCREMENT PRIMARY KEY,
    receipt_number        VARCHAR(40)   NOT NULL,
    booking_id            BIGINT        NOT NULL,
    customer_id           BIGINT        NOT NULL,
    amount                DECIMAL(10,2) NOT NULL,
    payment_method        VARCHAR(30)   NOT NULL,
    transaction_reference VARCHAR(100)  NULL,
    status                VARCHAR(20)   NOT NULL DEFAULT 'PENDING',
    paid_at               DATETIME      NULL,
    notes                 VARCHAR(300)  NULL,
    created_at            DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at            DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT uk_payments_receipt UNIQUE (receipt_number),
    CONSTRAINT fk_payments_booking FOREIGN KEY (booking_id) REFERENCES bookings(id) ON DELETE RESTRICT,
    CONSTRAINT fk_payments_customer FOREIGN KEY (customer_id) REFERENCES customers(id) ON DELETE RESTRICT,
    CONSTRAINT chk_payments_method CHECK (payment_method IN ('CARD', 'UPI', 'NET_BANKING', 'CASH')),
    CONSTRAINT chk_payments_status CHECK (status IN ('PENDING', 'PAID', 'FAILED', 'REFUNDED')),
    INDEX idx_payments_status_paid (status, paid_at),
    INDEX idx_payments_customer (customer_id),
    INDEX idx_payments_booking (booking_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 10. Maintenance
CREATE TABLE maintenance (
    id                       BIGINT AUTO_INCREMENT PRIMARY KEY,
    vehicle_id               BIGINT        NOT NULL,
    title                    VARCHAR(120)  NOT NULL,
    description              TEXT          NULL,
    service_type             VARCHAR(60)   NOT NULL,
    cost                     DECIMAL(10,2) NOT NULL DEFAULT 0.00,
    service_date             DATE          NOT NULL,
    expected_completion_date DATE          NULL,
    actual_completion_date   DATE          NULL,
    vendor_name              VARCHAR(120)  NULL,
    status                   VARCHAR(20)   NOT NULL DEFAULT 'SCHEDULED',
    created_at               DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at               DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_maintenance_vehicle FOREIGN KEY (vehicle_id) REFERENCES vehicles(id) ON DELETE RESTRICT,
    CONSTRAINT chk_maintenance_status CHECK (status IN ('SCHEDULED', 'IN_PROGRESS', 'COMPLETED', 'CANCELLED')),
    INDEX idx_maintenance_vehicle (vehicle_id, status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 11. Returns (backticked because RETURNS is a reserved keyword in MySQL)
CREATE TABLE `returns` (
    id                    BIGINT AUTO_INCREMENT PRIMARY KEY,
    booking_id            BIGINT        NOT NULL,
    returned_at           DATETIME      NOT NULL,
    condition_status      VARCHAR(30)   NOT NULL DEFAULT 'GOOD',
    fuel_level            VARCHAR(30)   NULL,
    odometer_reading      INT           NULL,
    late_hours            INT           NOT NULL DEFAULT 0,
    late_fee              DECIMAL(10,2) NOT NULL DEFAULT 0.00,
    damage_fee            DECIMAL(10,2) NOT NULL DEFAULT 0.00,
    damage_notes          TEXT          NULL,
    processed_by_admin_id BIGINT        NULL,
    created_at            DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uk_returns_booking UNIQUE (booking_id),
    CONSTRAINT fk_returns_booking FOREIGN KEY (booking_id) REFERENCES bookings(id) ON DELETE RESTRICT,
    CONSTRAINT fk_returns_admin FOREIGN KEY (processed_by_admin_id) REFERENCES admins(id) ON DELETE SET NULL,
    CONSTRAINT chk_returns_condition CHECK (condition_status IN ('GOOD', 'MINOR_DAMAGE', 'MAJOR_DAMAGE'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 12. Offers & Combo Packs
CREATE TABLE offers (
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

-- =====================================================================
-- Initial Reference Data (Required Admin + Starter Catalog)
-- Default admin credentials: admin / admin@vehiclerental.com | Admin@123
-- =====================================================================

INSERT INTO admins (username, email, password_hash, full_name, phone, role, active)
VALUES ('admin', 'admin@vehiclerental.com', '$2a$10$JweWZgOJ3UMMoSRulliDke6iYzJ5zU.QHqzRM8Ohot40.KGQ5kyp2', 'System Administrator', '+1-555-0100', 'ADMIN', 1);

INSERT INTO vehicle_categories (name, description) VALUES
('Sedan', 'Comfortable four-door passenger cars ideal for city and highway travel'),
('SUV', 'Spacious sport utility vehicles suited for families and long trips'),
('Hatchback', 'Compact and fuel-efficient cars ideal for everyday urban driving'),
('Luxury', 'Executive premium vehicles with high-end interiors and performance'),
('Electric', 'Zero-emission modern electric vehicles with low running cost'),
('Two-Wheeler', 'Agile motorcycles and scooters for quick city commutes');

INSERT INTO vehicle_brands (name, country, description) VALUES
('Toyota', 'Japan', 'Known for reliability, efficiency, and comfort'),
('Honda', 'Japan', 'Dependable sedans, SUVs, and hatchbacks'),
('Hyundai', 'South Korea', 'Feature-rich vehicles with sleek modern styling'),
('Tesla', 'United States', 'Leading electric performance and autonomous tech'),
('BMW', 'Germany', 'Precision luxury engineering and driving dynamics'),
('Ford', 'United States', 'Durable SUVs and versatile passenger vehicles'),
('Volvo', 'Sweden', 'Safety-focused Scandinavian luxury SUVs and sedans'),
('Maruti Suzuki', 'India', 'India''s most trusted, fuel-efficient hatchbacks and SUVs'),
('Tata', 'India', 'Sturdy Indian passenger vehicles and leading EVs'),
('Mahindra', 'India', 'Bold, feature-packed SUVs built for Indian highways'),
('Kia', 'South Korea', 'Stylish connected SUVs and compact crossovers'),
('Mercedes-Benz', 'Germany', 'Iconic luxury sedans and executive performance cars'),
('Audi', 'Germany', 'Sophisticated German engineering with quattro performance'),
('Royal Enfield', 'India', 'Classic cruisers built for city and touring rides');

INSERT INTO vehicles (
    name, brand_id, category_id, model, registration_number,
    fuel_type, transmission, seating_capacity, manufacturing_year,
    daily_price, hourly_price, image_url, description, color, mileage, status
) VALUES
('Toyota Camry XLE', 1, 1, 'Camry 2024', 'KA-01-AB-1001', 'Hybrid', 'Automatic', 5, 2024, 2499.00, 299.00, '/images/sedan.svg', 'Smooth hybrid midsize sedan with adaptive cruise control, leather seating, and generous trunk space.', 'Pearl White', '21 km/l', 'AVAILABLE'),
('Honda Civic Touring', 2, 1, 'Civic 2024', 'KA-01-AB-1002', 'Petrol', 'Automatic', 5, 2024, 1899.00, 229.00, '/images/sedan.svg', 'Sporty and fuel-efficient sedan featuring digital cockpit, Apple CarPlay, and lane-keep assist.', 'Meteor Gray', '18 km/l', 'AVAILABLE'),
('Hyundai Creta SX', 3, 2, 'Creta 2024', 'KA-02-CD-2001', 'Diesel', 'Automatic', 5, 2024, 1499.00, 179.00, '/images/suv.svg', 'Modern compact SUV with panoramic sunroof, ventilated seats, and elevated highway visibility.', 'Phantom Black', '19 km/l', 'AVAILABLE'),
('Ford Endeavour Titanium', 6, 2, 'Endeavour 2023', 'KA-02-CD-2002', 'Diesel', 'Automatic', 7, 2023, 2699.00, 319.00, '/images/suv.svg', 'Rugged 7-seater SUV equipped for mountain terrain, family road trips, and heavy luggage.', 'Deep Blue', '12 km/l', 'AVAILABLE'),
('Honda Jazz ZX', 2, 3, 'Jazz 2023', 'KA-03-EF-3001', 'Petrol', 'Manual', 5, 2023, 899.00, 119.00, '/images/hatchback.svg', 'Nimble hatchback with magic fold seats, effortless parking, and low fuel consumption.', 'Radiant Red', '17 km/l', 'AVAILABLE'),
('Tesla Model 3 Long Range', 4, 5, 'Model 3 2024', 'KA-04-GH-4001', 'Electric', 'Automatic', 5, 2024, 3999.00, 449.00, '/images/electric.svg', 'All-electric sedan delivering instant torque, minimalist glass roof cabin, and 500+ km range.', 'Midnight Silver', '520 km/charge', 'AVAILABLE'),
('BMW 5 Series 530i', 5, 4, '530i M Sport', 'KA-05-IJ-5001', 'Petrol', 'Automatic', 5, 2024, 5499.00, 599.00, '/images/luxury.svg', 'Executive luxury sedan crafted for business travel and special occasions with premium sound.', 'Alpine White', '14 km/l', 'AVAILABLE'),
('Toyota Fortuner Legender', 1, 2, 'Fortuner 2024', 'KA-05-IJ-5002', 'Diesel', 'Automatic', 7, 2024, 2999.00, 349.00, '/images/suv.svg', 'Commanding full-size SUV offering exceptional road presence and long-distance comfort.', 'Graphite Metallic', '14 km/l', 'MAINTENANCE'),
('Hyundai Venue SX(O)', 3, 2, 'Venue 2024', 'AP-16-HY-1101', 'Petrol', 'Automatic', 5, 2024, 1199.00, 149.00, '/images/suv.svg', 'Compact urban SUV with connected infotainment, electric sunroof, wireless charging, and smooth DCT.', 'Fiery Red', '18 km/l', 'AVAILABLE'),
('Volvo XC90 Recharge', 7, 2, 'XC90 2024', 'AP-16-VL-2201', 'Hybrid', 'Automatic', 7, 2024, 5999.00, 649.00, '/images/luxury.svg', 'Flagship 7-seater Scandinavian luxury SUV featuring plug-in hybrid power, Bowers & Wilkins audio, and air suspension.', 'Crystal White', '36 km/l', 'AVAILABLE'),
('Volvo XC60 B5', 7, 4, 'XC60 2024', 'AP-16-VL-2202', 'Petrol', 'Automatic', 5, 2024, 4799.00, 529.00, '/images/luxury.svg', 'Refined luxury crossover with panoramic sunroof, Pilot Assist, and plush Nappa leather cabin.', 'Onyx Black', '13 km/l', 'AVAILABLE'),
('Toyota Camry Hybrid ZX', 1, 1, 'Camry 2025', 'AP-16-TY-3301', 'Hybrid', 'Automatic', 5, 2025, 2799.00, 329.00, '/images/sedan.svg', 'Latest-generation hybrid Camry offering whisper-quiet cruising, reclining rear seats, and executive comfort.', 'Platinum White', '23 km/l', 'AVAILABLE'),
('Hyundai Verna SX Turbo', 3, 1, 'Verna 2024', 'AP-16-HY-1102', 'Petrol', 'Automatic', 5, 2024, 1399.00, 169.00, '/images/sedan.svg', 'Sleek turbo-petrol sedan with dual 10.25-inch displays, ventilated front seats, and Level 2 ADAS.', 'Abyss Black', '20 km/l', 'AVAILABLE'),
('Maruti Suzuki Swift ZXi+', 8, 3, 'Swift 2024', 'AP-16-MS-4401', 'Petrol', 'Manual', 5, 2024, 799.00, 99.00, '/images/hatchback.svg', 'Peppy, ultra-efficient city hatchback ideal for everyday commutes and quick weekend errands.', 'Sizzling Red', '24 km/l', 'AVAILABLE'),
('Maruti Suzuki Grand Vitara', 8, 2, 'Grand Vitara 2024', 'AP-16-MS-4402', 'Hybrid', 'Automatic', 5, 2024, 1299.00, 159.00, '/images/suv.svg', 'Fuel-saving strong-hybrid SUV with panoramic sunroof, 360-degree camera, and heads-up display.', 'Nexa Blue', '27 km/l', 'AVAILABLE'),
('Tata Nexon EV Empowered', 9, 5, 'Nexon EV 2024', 'AP-16-TT-5501', 'Electric', 'Automatic', 5, 2024, 1399.00, 169.00, '/images/electric.svg', 'India''s favorite electric SUV with 400+ km range, fast charging, V2L support, and 5-star safety rating.', 'Empowered Oxide', '420 km/charge', 'AVAILABLE'),
('Mahindra XUV700 AX7', 10, 2, 'XUV700 2024', 'AP-16-MH-6601', 'Diesel', 'Automatic', 7, 2024, 2199.00, 259.00, '/images/suv.svg', 'Powerful 7-seater highway cruiser with Skyroof, Sony 3D audio, and smart ADAS safety suite.', 'Midnight Black', '16 km/l', 'AVAILABLE'),
('Kia Seltos GTX+', 11, 2, 'Seltos 2024', 'AP-16-KA-7701', 'Petrol', 'Automatic', 5, 2024, 1599.00, 189.00, '/images/suv.svg', 'Sporty compact SUV loaded with Bose audio, dual-zone climate control, and ambient lighting.', 'Pewter Olive', '17 km/l', 'AVAILABLE'),
('Mercedes-Benz E-Class E200', 12, 4, 'E-Class 2024', 'AP-16-MB-8801', 'Petrol', 'Automatic', 5, 2024, 6499.00, 699.00, '/images/luxury.svg', 'Executive long-wheelbase luxury sedan crafted for VIP travel, weddings, and corporate events.', 'Obsidian Black', '13 km/l', 'AVAILABLE'),
('Audi Q5 Technology', 13, 4, 'Q5 2024', 'AP-16-AD-9901', 'Petrol', 'Automatic', 5, 2024, 5799.00, 649.00, '/images/luxury.svg', 'All-wheel-drive luxury SUV combining refined comfort, virtual cockpit, and agile handling.', 'Navarra Blue', '13 km/l', 'AVAILABLE'),
('Royal Enfield Classic 350', 14, 6, 'Classic 350', 'AP-16-RE-1010', 'Petrol', 'Manual', 2, 2024, 399.00, 59.00, '/images/twowheeler.svg', 'Iconic cruiser motorcycle ideal for coastal rides, city trips, and weekend highway tours.', 'Halcyon Green', '35 km/l', 'AVAILABLE');

INSERT INTO coupons (code, description, discount_type, discount_value, min_booking_amount, max_discount_amount, valid_from, valid_until, usage_limit, active)
VALUES
('WELCOME10', '10% off any booking (up to ₹750)', 'PERCENTAGE', 10.00, 500.00, 750.00, '2025-01-01', '2027-12-31', 500, 1),
('WEEKEND25', 'Flat ₹300 off weekend bookings above ₹1,500', 'FLAT', 300.00, 1500.00, 300.00, '2025-01-01', '2027-12-31', 300, 1),
('VIP15', '15% off luxury & multi-day trips (up to ₹2,000)', 'PERCENTAGE', 15.00, 3500.00, 2000.00, '2025-01-01', '2027-12-31', 200, 1),
('WELCOME15', 'First Ride Special: 15% OFF up to ₹1,000', 'PERCENTAGE', 15.00, 700.00, 1000.00, '2025-01-01', '2027-12-31', 1000, 1),
('WEEKENDCOMBO', 'Weekend Roadtrip Combo: Flat ₹350 OFF + Free GPS', 'FLAT', 350.00, 1500.00, 350.00, '2025-01-01', '2027-12-31', 500, 1),
('FAMILYCOMBO', 'Family SUV Combo: 20% OFF up to ₹1,500 + Free Extras', 'PERCENTAGE', 20.00, 2500.00, 1500.00, '2025-01-01', '2027-12-31', 400, 1),
('LONGTRIP25', 'Long Trip Saver (3+ Days): 25% OFF up to ₹2,500', 'PERCENTAGE', 25.00, 4000.00, 2500.00, '2025-01-01', '2027-12-31', 400, 1),
('STUDENT10', 'Student City Saver: 10% OFF on budget cars & bikes', 'PERCENTAGE', 10.00, 350.00, 400.00, '2025-01-01', '2027-12-31', 1000, 1),
('COUPLELUX', 'Luxury & Wedding Combo: Flat ₹999 OFF', 'FLAT', 999.00, 4500.00, 999.00, '2025-01-01', '2027-12-31', 200, 1),
('EVGREEN20', 'Go Green EV Combo: 20% OFF + Free Fast Charging', 'PERCENTAGE', 20.00, 1200.00, 1000.00, '2025-01-01', '2027-12-31', 350, 1);

INSERT INTO offers (title, badge, offer_type, discount_label, description, perks, coupon_code, theme, valid_until, featured, active) VALUES
('Weekend Roadtrip Combo', 'BESTSELLER', 'COMBO', 'FLAT ₹350 OFF', 'Turn Friday to Sunday into an effortless getaway with bonus kilometers and zero hidden charges.', 'Free GPS Mount|Zero Security Deposit|Extra 100 KM Included|Free Cancellation', 'WEEKENDCOMBO', 'blue', '2027-12-31', 1, 1),
('Family SUV Saver Pack', 'FAMILY COMBO', 'COMBO', '20% OFF', 'Ideal for family outings in Venue, Creta, XUV700, Endeavour, or Volvo XC90.', 'Free Child Safety Seat|Free Doorstep Pickup|Extra Luggage Rack|24/7 Highway Assist', 'FAMILYCOMBO', 'teal', '2027-12-31', 1, 1),
('Long Trip Super Saver', 'MEGA DEAL', 'LONG_TRIP', 'UP TO 25% OFF', 'Book for 3+ days and unlock our lowest effective daily rate with unlimited driving freedom.', 'Unlimited Kilometers|Free FASTag Bonus|Priority Replacement Car|Zero Convenience Fee', 'LONGTRIP25', 'purple', '2027-12-31', 1, 1),
('First Ride Welcome Bonus', 'NEW USER', 'FIRST_RIDE', '15% OFF', 'New to Gamyra? Grab an instant welcome discount on your very first booking above ₹700.', 'Instant Approval|Zero Booking Fee|Free 2-Hr Grace Buffer|Sanitized Cabin Guarantee', 'WELCOME15', 'orange', '2027-12-31', 1, 1),
('Student City Cruiser Pack', 'BUDGET PICK', 'STUDENT', '10% OFF', 'Ultra-affordable rides on Royal Enfield (₹399/d), Swift (₹799/d), and Jazz (₹899/d).', 'Free Helmet / Phone Holder|Low Hourly Billing|Instant UPI Checkout|Flexible Return Time', 'STUDENT10', 'green', '2027-12-31', 1, 1),
('Luxury & Wedding Combo', 'VIP COMBO', 'COMBO', 'FLAT ₹999 OFF', 'Arrive in style with BMW, Volvo, Audi, or Mercedes-Benz for weddings, dates, and VIP events.', 'Complimentary Ribbon Decor|Showroom Wash & Polish|Airport Meet & Greet|Dedicated Concierge', 'COUPLELUX', 'gold', '2027-12-31', 1, 1),
('Go Green EV Combo', 'ECO BONUS', 'COMBO', '20% OFF', 'Drive zero-emission electric cars like Tata Nexon EV or Tesla Model 3 at unbeatable rates.', 'Free Fast Charging Credit|Zero Emission Ride|Whisper-Quiet Cabin|Priority Hub Pickup', 'EVGREEN20', 'emerald', '2027-12-31', 1, 1);

INSERT INTO maintenance (vehicle_id, title, description, service_type, cost, service_date, expected_completion_date, vendor_name, status)
VALUES (8, '40,000 km Periodic Service', 'Brake pad replacement, oil filter change, and suspension inspection.', 'Periodic Service', 6500.00, CURDATE(), DATE_ADD(CURDATE(), INTERVAL 2 DAY), 'Authorized Toyota Care Center', 'IN_PROGRESS');
