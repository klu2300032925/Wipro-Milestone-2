USE vehicle_rental_db;

-- 1. Category-specific configurable Rental Policies (editable via Admin Dashboard)
CREATE TABLE IF NOT EXISTS category_policies (
    id                          BIGINT AUTO_INCREMENT PRIMARY KEY,
    category_id                 BIGINT        NOT NULL,
    security_deposit            DECIMAL(10,2) NOT NULL DEFAULT 1000.00,
    daily_km_limit              INT           NOT NULL DEFAULT 200,
    unlimited_mileage_available TINYINT(1)    NOT NULL DEFAULT 1,
    unlimited_mileage_daily_fee DECIMAL(10,2) NOT NULL DEFAULT 299.00,
    extra_km_rate               DECIMAL(10,2) NOT NULL DEFAULT 8.00,
    refuel_charge_per_step      DECIMAL(10,2) NOT NULL DEFAULT 250.00,
    ev_charge_penalty_per_pct   DECIMAL(10,2) NOT NULL DEFAULT 5.00,
    late_fee_per_hour           DECIMAL(10,2) NOT NULL DEFAULT 150.00,
    free_cancel_hours_before    INT           NOT NULL DEFAULT 24,
    cancel_penalty_percent      DECIMAL(5,2)  NOT NULL DEFAULT 20.00,
    min_driver_age              INT           NOT NULL DEFAULT 21,
    safety_rules                VARCHAR(300)  NOT NULL,
    fuel_policy_text            VARCHAR(400)  NOT NULL,
    damage_policy_text          VARCHAR(400)  NOT NULL,
    cancellation_policy_text    VARCHAR(400)  NOT NULL,
    driving_rules_text          VARCHAR(400)  NOT NULL,
    breakdown_policy_text       VARCHAR(400)  NOT NULL,
    insurance_terms             VARCHAR(400)  NOT NULL,
    updated_at                  DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT uk_category_policies_cat UNIQUE (category_id),
    CONSTRAINT fk_category_policies_cat FOREIGN KEY (category_id) REFERENCES vehicle_categories(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 2. Pickup & Return Vehicle Inspections (fuel, EV battery, odometer, scratches, photos)
CREATE TABLE IF NOT EXISTS vehicle_inspections (
    id                    BIGINT AUTO_INCREMENT PRIMARY KEY,
    booking_id            BIGINT       NOT NULL,
    inspection_type       VARCHAR(20)  NOT NULL,
    fuel_level            VARCHAR(20)  NULL,
    battery_percent       INT          NULL,
    odometer_reading      INT          NULL,
    condition_status      VARCHAR(30)  NOT NULL DEFAULT 'GOOD',
    existing_scratches    TEXT         NULL,
    damage_notes          TEXT         NULL,
    photo_urls            TEXT         NULL,
    inspected_by_admin_id BIGINT       NULL,
    inspected_at          DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_inspections_booking FOREIGN KEY (booking_id) REFERENCES bookings(id) ON DELETE CASCADE,
    CONSTRAINT fk_inspections_admin FOREIGN KEY (inspected_by_admin_id) REFERENCES admins(id) ON DELETE SET NULL,
    CONSTRAINT chk_inspections_type CHECK (inspection_type IN ('PICKUP', 'RETURN')),
    INDEX idx_inspections_booking (booking_id, inspection_type)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 3. Breakdown, Accident & Damage Incident Reports
CREATE TABLE IF NOT EXISTS incident_reports (
    id                   BIGINT AUTO_INCREMENT PRIMARY KEY,
    booking_id           BIGINT        NOT NULL,
    customer_id          BIGINT        NOT NULL,
    vehicle_id           BIGINT        NOT NULL,
    report_type          VARCHAR(20)   NOT NULL,
    severity             VARCHAR(20)   NOT NULL DEFAULT 'MEDIUM',
    description          TEXT          NOT NULL,
    location             VARCHAR(255)  NULL,
    photo_url            VARCHAR(500)  NULL,
    customer_fault       TINYINT(1)    NOT NULL DEFAULT 0,
    insurance_covered    TINYINT(1)    NOT NULL DEFAULT 0,
    repair_estimate      DECIMAL(10,2) NOT NULL DEFAULT 0.00,
    insurance_deductible DECIMAL(10,2) NOT NULL DEFAULT 0.00,
    customer_liability   DECIMAL(10,2) NOT NULL DEFAULT 0.00,
    status               VARCHAR(20)   NOT NULL DEFAULT 'OPEN',
    admin_notes          TEXT          NULL,
    created_at           DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at           DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_incidents_booking FOREIGN KEY (booking_id) REFERENCES bookings(id) ON DELETE CASCADE,
    CONSTRAINT fk_incidents_customer FOREIGN KEY (customer_id) REFERENCES customers(id) ON DELETE CASCADE,
    CONSTRAINT fk_incidents_vehicle FOREIGN KEY (vehicle_id) REFERENCES vehicles(id) ON DELETE CASCADE,
    CONSTRAINT chk_incidents_type CHECK (report_type IN ('BREAKDOWN', 'ACCIDENT', 'DAMAGE')),
    CONSTRAINT chk_incidents_status CHECK (status IN ('OPEN', 'IN_REVIEW', 'RESOLVED', 'CLOSED')),
    INDEX idx_incidents_booking (booking_id),
    INDEX idx_incidents_customer (customer_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 4. Booking Extension Requests
CREATE TABLE IF NOT EXISTS booking_extensions (
    id                        BIGINT AUTO_INCREMENT PRIMARY KEY,
    booking_id                BIGINT        NOT NULL,
    customer_id               BIGINT        NOT NULL,
    requested_return_datetime DATETIME      NOT NULL,
    extra_charge              DECIMAL(10,2) NOT NULL DEFAULT 0.00,
    reason                    VARCHAR(300)  NULL,
    status                    VARCHAR(20)   NOT NULL DEFAULT 'PENDING',
    admin_notes               VARCHAR(300)  NULL,
    created_at                DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at                DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_extensions_booking FOREIGN KEY (booking_id) REFERENCES bookings(id) ON DELETE CASCADE,
    CONSTRAINT fk_extensions_customer FOREIGN KEY (customer_id) REFERENCES customers(id) ON DELETE CASCADE,
    CONSTRAINT chk_extensions_status CHECK (status IN ('PENDING', 'APPROVED', 'REJECTED')),
    INDEX idx_extensions_booking (booking_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 5. Additive columns on bookings
DELIMITER //
DROP PROCEDURE IF EXISTS add_policy_columns//
CREATE PROCEDURE add_policy_columns()
BEGIN
  IF NOT EXISTS (SELECT 1 FROM INFORMATION_SCHEMA.COLUMNS WHERE TABLE_SCHEMA='vehicle_rental_db' AND TABLE_NAME='bookings' AND COLUMN_NAME='terms_accepted') THEN
    ALTER TABLE bookings ADD COLUMN terms_accepted TINYINT(1) NOT NULL DEFAULT 0;
  END IF;
  IF NOT EXISTS (SELECT 1 FROM INFORMATION_SCHEMA.COLUMNS WHERE TABLE_SCHEMA='vehicle_rental_db' AND TABLE_NAME='bookings' AND COLUMN_NAME='terms_accepted_at') THEN
    ALTER TABLE bookings ADD COLUMN terms_accepted_at DATETIME NULL;
  END IF;
  IF NOT EXISTS (SELECT 1 FROM INFORMATION_SCHEMA.COLUMNS WHERE TABLE_SCHEMA='vehicle_rental_db' AND TABLE_NAME='bookings' AND COLUMN_NAME='unlimited_mileage') THEN
    ALTER TABLE bookings ADD COLUMN unlimited_mileage TINYINT(1) NOT NULL DEFAULT 0;
  END IF;
  IF NOT EXISTS (SELECT 1 FROM INFORMATION_SCHEMA.COLUMNS WHERE TABLE_SCHEMA='vehicle_rental_db' AND TABLE_NAME='bookings' AND COLUMN_NAME='cancellation_fee') THEN
    ALTER TABLE bookings ADD COLUMN cancellation_fee DECIMAL(10,2) NOT NULL DEFAULT 0.00;
  END IF;
  IF NOT EXISTS (SELECT 1 FROM INFORMATION_SCHEMA.COLUMNS WHERE TABLE_SCHEMA='vehicle_rental_db' AND TABLE_NAME='bookings' AND COLUMN_NAME='refund_amount') THEN
    ALTER TABLE bookings ADD COLUMN refund_amount DECIMAL(10,2) NOT NULL DEFAULT 0.00;
  END IF;
  IF NOT EXISTS (SELECT 1 FROM INFORMATION_SCHEMA.COLUMNS WHERE TABLE_SCHEMA='vehicle_rental_db' AND TABLE_NAME='bookings' AND COLUMN_NAME='refund_status') THEN
    ALTER TABLE bookings ADD COLUMN refund_status VARCHAR(20) NOT NULL DEFAULT 'NONE';
  END IF;
  IF NOT EXISTS (SELECT 1 FROM INFORMATION_SCHEMA.COLUMNS WHERE TABLE_SCHEMA='vehicle_rental_db' AND TABLE_NAME='bookings' AND COLUMN_NAME='cancelled_at') THEN
    ALTER TABLE bookings ADD COLUMN cancelled_at DATETIME NULL;
  END IF;

  -- rental_charges columns
  IF NOT EXISTS (SELECT 1 FROM INFORMATION_SCHEMA.COLUMNS WHERE TABLE_SCHEMA='vehicle_rental_db' AND TABLE_NAME='rental_charges' AND COLUMN_NAME='security_deposit') THEN
    ALTER TABLE rental_charges ADD COLUMN security_deposit DECIMAL(10,2) NOT NULL DEFAULT 0.00;
  END IF;
  IF NOT EXISTS (SELECT 1 FROM INFORMATION_SCHEMA.COLUMNS WHERE TABLE_SCHEMA='vehicle_rental_db' AND TABLE_NAME='rental_charges' AND COLUMN_NAME='deposit_status') THEN
    ALTER TABLE rental_charges ADD COLUMN deposit_status VARCHAR(25) NOT NULL DEFAULT 'NOT_COLLECTED';
  END IF;
  IF NOT EXISTS (SELECT 1 FROM INFORMATION_SCHEMA.COLUMNS WHERE TABLE_SCHEMA='vehicle_rental_db' AND TABLE_NAME='rental_charges' AND COLUMN_NAME='deposit_refunded_amount') THEN
    ALTER TABLE rental_charges ADD COLUMN deposit_refunded_amount DECIMAL(10,2) NOT NULL DEFAULT 0.00;
  END IF;
  IF NOT EXISTS (SELECT 1 FROM INFORMATION_SCHEMA.COLUMNS WHERE TABLE_SCHEMA='vehicle_rental_db' AND TABLE_NAME='rental_charges' AND COLUMN_NAME='unlimited_mileage_fee') THEN
    ALTER TABLE rental_charges ADD COLUMN unlimited_mileage_fee DECIMAL(10,2) NOT NULL DEFAULT 0.00;
  END IF;
  IF NOT EXISTS (SELECT 1 FROM INFORMATION_SCHEMA.COLUMNS WHERE TABLE_SCHEMA='vehicle_rental_db' AND TABLE_NAME='rental_charges' AND COLUMN_NAME='fuel_charge') THEN
    ALTER TABLE rental_charges ADD COLUMN fuel_charge DECIMAL(10,2) NOT NULL DEFAULT 0.00;
  END IF;
  IF NOT EXISTS (SELECT 1 FROM INFORMATION_SCHEMA.COLUMNS WHERE TABLE_SCHEMA='vehicle_rental_db' AND TABLE_NAME='rental_charges' AND COLUMN_NAME='excess_km_charge') THEN
    ALTER TABLE rental_charges ADD COLUMN excess_km_charge DECIMAL(10,2) NOT NULL DEFAULT 0.00;
  END IF;
  IF NOT EXISTS (SELECT 1 FROM INFORMATION_SCHEMA.COLUMNS WHERE TABLE_SCHEMA='vehicle_rental_db' AND TABLE_NAME='rental_charges' AND COLUMN_NAME='extra_km') THEN
    ALTER TABLE rental_charges ADD COLUMN extra_km INT NOT NULL DEFAULT 0;
  END IF;

  -- returns columns
  IF NOT EXISTS (SELECT 1 FROM INFORMATION_SCHEMA.COLUMNS WHERE TABLE_SCHEMA='vehicle_rental_db' AND TABLE_NAME='returns' AND COLUMN_NAME='battery_percent') THEN
    ALTER TABLE `returns` ADD COLUMN battery_percent INT NULL;
  END IF;
  IF NOT EXISTS (SELECT 1 FROM INFORMATION_SCHEMA.COLUMNS WHERE TABLE_SCHEMA='vehicle_rental_db' AND TABLE_NAME='returns' AND COLUMN_NAME='fuel_charge') THEN
    ALTER TABLE `returns` ADD COLUMN fuel_charge DECIMAL(10,2) NOT NULL DEFAULT 0.00;
  END IF;
  IF NOT EXISTS (SELECT 1 FROM INFORMATION_SCHEMA.COLUMNS WHERE TABLE_SCHEMA='vehicle_rental_db' AND TABLE_NAME='returns' AND COLUMN_NAME='excess_km') THEN
    ALTER TABLE `returns` ADD COLUMN excess_km INT NOT NULL DEFAULT 0;
  END IF;
  IF NOT EXISTS (SELECT 1 FROM INFORMATION_SCHEMA.COLUMNS WHERE TABLE_SCHEMA='vehicle_rental_db' AND TABLE_NAME='returns' AND COLUMN_NAME='excess_km_charge') THEN
    ALTER TABLE `returns` ADD COLUMN excess_km_charge DECIMAL(10,2) NOT NULL DEFAULT 0.00;
  END IF;
  IF NOT EXISTS (SELECT 1 FROM INFORMATION_SCHEMA.COLUMNS WHERE TABLE_SCHEMA='vehicle_rental_db' AND TABLE_NAME='returns' AND COLUMN_NAME='insurance_deductible') THEN
    ALTER TABLE `returns` ADD COLUMN insurance_deductible DECIMAL(10,2) NOT NULL DEFAULT 0.00;
  END IF;
  IF NOT EXISTS (SELECT 1 FROM INFORMATION_SCHEMA.COLUMNS WHERE TABLE_SCHEMA='vehicle_rental_db' AND TABLE_NAME='returns' AND COLUMN_NAME='photo_urls') THEN
    ALTER TABLE `returns` ADD COLUMN photo_urls TEXT NULL;
  END IF;
END//
DELIMITER ;
CALL add_policy_columns();
DROP PROCEDURE IF EXISTS add_policy_columns;

-- 6. Seed realistic configurable policies for ALL 9 active vehicle categories
INSERT INTO category_policies (
    category_id, security_deposit, daily_km_limit, unlimited_mileage_available, unlimited_mileage_daily_fee,
    extra_km_rate, refuel_charge_per_step, ev_charge_penalty_per_pct, late_fee_per_hour,
    free_cancel_hours_before, cancel_penalty_percent, min_driver_age, safety_rules,
    fuel_policy_text, damage_policy_text, cancellation_policy_text, driving_rules_text, breakdown_policy_text, insurance_terms
) VALUES
(6,  500.00, 120, 1,  99.00,  4.00, 100.00,  3.00,  60.00, 12, 15.00, 18,
 'BIS-certified helmet is strictly compulsory for rider & pillion. Max 2 riders.',
 'Same-to-same fuel level. ₹100 per 25% drop if returned lower. EV scooters: ₹3 per missing battery % below pickup level.',
 'Pickup & return photos recorded. Customer liable for negligent damage up to repair estimate; third-party cover included.',
 'Free cancellation up to 12 hours before pickup. 15% cancellation fee applies after that; security deposit refunded 100%.',
 'Valid 2-wheeler DL (MCWG/MCWOG) mandatory. Minimum age 18 yrs. No drunk driving or racing.',
 'Report breakdowns via Customer Dashboard. ₹0 charge for normal mechanical failures unrelated to negligence.',
 'Basic third-party insurance included. Zero-dep damage cap ₹500 deductible on insured accidents.'),

(7,  750.00, 150, 1, 149.00,  6.00, 150.00,  4.00,  90.00, 12, 15.00, 20,
 'Authorized passenger/cargo load only. Do not exceed rated seating or payload.',
 'Same-to-same fuel policy. ₹150 per 25% fuel shortage. E-autos/E-rickshaws: ₹4 per missing battery %.',
 'Mandatory pre-pickup & post-return inspection photos. Scratches logged before handover.',
 'Free cancellation up to 12 hours prior to pickup. 15% late cancellation fee; full deposit refunded.',
 'Valid 3-wheeler/commercial DL mandatory. Minimum age 20 yrs. Only authorized driver may operate.',
 '24/7 roadside support available. Normal electrical/mechanical issues carry ₹0 customer charge.',
 'Third-party commercial cover included. Insured accidental deductible ₹1,000.'),

(1, 2000.00, 250, 1, 299.00,  9.00, 350.00,  6.00, 199.00, 24, 20.00, 21,
 'Seat belts compulsory for all passengers. Child seat available on request.',
 'Return with the same fuel level recorded at pickup (₹350 per 25% shortage). Refueling during trip is customer responsibility.',
 'Full 4-angle pickup & return photos logged. Report accidents immediately. Actual repair estimate applies if negligent.',
 'Free cancellation up to 24 hours before pickup. 20% fee within 24 hours. Refund & deposit processed cleanly.',
 'Valid LMV driving licence mandatory. Minimum age 21 yrs. Strictly no drunk driving or illegal usage.',
 'Contact Gamyra Support or report breakdown in dashboard. Replacement car provided for mechanical failure (₹0 charge).',
 'Comprehensive insurance included. Customer liability capped at ₹2,000 deductible for insured accidental claims.'),

(8, 8000.00, 300, 0,   0.00, 22.00, 900.00,  0.00, 599.00, 48, 25.00, 23,
 'Wear seat belts, carry permit documents, and strictly obey highway payload limits.',
 'Same-to-same diesel level required. ₹900 per 25% fuel shortage recorded during return inspection.',
 'Detailed cabin, tyre & cargo-body inspection photos required before & after trip.',
 'Free cancellation up to 48 hours before pickup. 25% retention within 48 hours.',
 'Valid Heavy Motor Vehicle (HMV) commercial DL mandatory. Minimum age 23 yrs. No overloading.',
 'Highway breakdown dispatch team included. ₹0 charge for normal wear or mechanical breakdown.',
 'Commercial goods & comprehensive vehicle cover included. Insured deductible ₹5,000.'),

(9, 4000.00, 250, 0,   0.00, 16.00, 600.00,  0.00, 399.00, 24, 20.00, 21,
 'Load must be secured properly. Never exceed rated cargo capacity.',
 'Same-to-same fuel level at return. ₹600 charged per 25% fuel drop.',
 'Pickup & return inspection photographs covering flatbed/container/tipper body.',
 'Free cancellation up to 24 hours before pickup. 20% fee within 24 hours.',
 'Valid LMV-TR / HMV licence required. Minimum age 21 yrs. Authorized drivers only.',
 'Report breakdowns anytime. Normal mechanical failures are NOT charged to customers.',
 'Comprehensive commercial cover included. Insured deductible ₹3,500.'),

(10,5000.00, 300, 1, 599.00, 18.00, 700.00,  0.00, 499.00, 48, 25.00, 23,
 'Seat belts mandatory where fitted. First-aid kit & emergency exit must remain clear.',
 'Return with identical fuel level. ₹700 per 25% shortage.',
 'Interior, seating & exterior photos logged at pickup and return inspection.',
 'Free cancellation up to 48 hours before pickup. 25% fee within 48 hours.',
 'Valid PSV/Commercial badge & DL mandatory. Minimum age 23 yrs.',
 'Priority replacement bus/van dispatched for mechanical breakdowns at ₹0 customer cost.',
 'Passenger liability & comprehensive insurance included. Deductible ₹4,000.'),

(11,3000.00, 220, 1, 349.00, 12.00, 450.00,  5.00, 299.00, 24, 20.00, 21,
 'Adhere to commercial city entry timings and rated load weight.',
 'Same-to-same fuel level. ₹450 per 25% fuel drop.',
 'Exterior & cargo bay condition recorded with photos at pickup and return.',
 'Free cancellation up to 24 hours before pickup. 20% fee within 24 hours.',
 'Valid commercial DL required. Minimum age 21 yrs. Only listed driver permitted.',
 '24/7 commercial fleet support. ₹0 fee for normal mechanical issues.',
 'Commercial comprehensive cover included. Insured deductible ₹2,500.'),

(4,10000.00, 200, 1, 799.00, 30.00, 800.00,  0.00, 799.00, 48, 25.00, 25,
 'Seat belts compulsory. Strictly no smoking, pets, racing, or track usage.',
 'Same-to-same premium fuel policy. ₹800 per 25% fuel shortage.',
 'High-resolution inspection photos captured on pickup & return. Cosmetic scratches assessed via authorized showroom quote.',
 'Free cancellation up to 48 hours before pickup. 25% cancellation fee inside 48 hours.',
 'Valid LMV DL (min 3 yrs experience) mandatory. Minimum age 25 yrs.',
 'Dedicated luxury concierge & replacement vehicle for any mechanical fault (₹0 customer charge).',
 'Premium bumper-to-bumper cover included. Customer deductible capped at ₹10,000 for insured claims.'),

(5, 2500.00, 220, 1, 249.00,  7.00,   0.00,  8.00, 199.00, 24, 15.00, 21,
 'Use helmets for EV 2-wheelers and seat belts for EV cars/buses. Charge only at certified stations.',
 'EV Battery Policy: Return with at least the pickup battery %. ₹8 per missing % below pickup level.',
 'Pickup & return inspection photos including charging port & battery readout.',
 'Free cancellation up to 24 hours before pickup. 15% fee inside 24 hours.',
 'Valid DL matching EV class mandatory. Minimum age 21 yrs (18 for EV scooters).',
 'Free roadside charging rescue/support for battery/mechanical issues unrelated to negligence.',
 'EV comprehensive insurance covering battery pack. Insured deductible ₹2,000.')
ON DUPLICATE KEY UPDATE
  security_deposit = VALUES(security_deposit),
  daily_km_limit = VALUES(daily_km_limit),
  extra_km_rate = VALUES(extra_km_rate);
