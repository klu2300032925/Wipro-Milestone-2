USE vehicle_rental_db;

DELIMITER //
DROP PROCEDURE IF EXISTS add_trip_option_columns//
CREATE PROCEDURE add_trip_option_columns()
BEGIN
  -- Vehicles: live fuel level / EV battery % at hub
  IF NOT EXISTS (SELECT 1 FROM INFORMATION_SCHEMA.COLUMNS WHERE TABLE_SCHEMA='vehicle_rental_db' AND TABLE_NAME='vehicles' AND COLUMN_NAME='current_fuel_level') THEN
    ALTER TABLE vehicles ADD COLUMN current_fuel_level VARCHAR(20) NOT NULL DEFAULT 'Full';
  END IF;
  IF NOT EXISTS (SELECT 1 FROM INFORMATION_SCHEMA.COLUMNS WHERE TABLE_SCHEMA='vehicle_rental_db' AND TABLE_NAME='vehicles' AND COLUMN_NAME='current_battery_percent') THEN
    ALTER TABLE vehicles ADD COLUMN current_battery_percent INT NULL;
  END IF;

  -- Bookings: driving option, fuel plan, pickup method, trip protection
  IF NOT EXISTS (SELECT 1 FROM INFORMATION_SCHEMA.COLUMNS WHERE TABLE_SCHEMA='vehicle_rental_db' AND TABLE_NAME='bookings' AND COLUMN_NAME='driving_option') THEN
    ALTER TABLE bookings ADD COLUMN driving_option VARCHAR(20) NOT NULL DEFAULT 'SELF_DRIVE';
  END IF;
  IF NOT EXISTS (SELECT 1 FROM INFORMATION_SCHEMA.COLUMNS WHERE TABLE_SCHEMA='vehicle_rental_db' AND TABLE_NAME='bookings' AND COLUMN_NAME='fuel_plan') THEN
    ALTER TABLE bookings ADD COLUMN fuel_plan VARCHAR(20) NOT NULL DEFAULT 'SAME_TO_SAME';
  END IF;
  IF NOT EXISTS (SELECT 1 FROM INFORMATION_SCHEMA.COLUMNS WHERE TABLE_SCHEMA='vehicle_rental_db' AND TABLE_NAME='bookings' AND COLUMN_NAME='pickup_method') THEN
    ALTER TABLE bookings ADD COLUMN pickup_method VARCHAR(25) NOT NULL DEFAULT 'HUB_PICKUP';
  END IF;
  IF NOT EXISTS (SELECT 1 FROM INFORMATION_SCHEMA.COLUMNS WHERE TABLE_SCHEMA='vehicle_rental_db' AND TABLE_NAME='bookings' AND COLUMN_NAME='trip_protection') THEN
    ALTER TABLE bookings ADD COLUMN trip_protection TINYINT(1) NOT NULL DEFAULT 0;
  END IF;

  -- Rental Charges: transparent separate lines for each option
  IF NOT EXISTS (SELECT 1 FROM INFORMATION_SCHEMA.COLUMNS WHERE TABLE_SCHEMA='vehicle_rental_db' AND TABLE_NAME='rental_charges' AND COLUMN_NAME='driver_fee') THEN
    ALTER TABLE rental_charges ADD COLUMN driver_fee DECIMAL(10,2) NOT NULL DEFAULT 0.00;
  END IF;
  IF NOT EXISTS (SELECT 1 FROM INFORMATION_SCHEMA.COLUMNS WHERE TABLE_SCHEMA='vehicle_rental_db' AND TABLE_NAME='rental_charges' AND COLUMN_NAME='fuel_plan_fee') THEN
    ALTER TABLE rental_charges ADD COLUMN fuel_plan_fee DECIMAL(10,2) NOT NULL DEFAULT 0.00;
  END IF;
  IF NOT EXISTS (SELECT 1 FROM INFORMATION_SCHEMA.COLUMNS WHERE TABLE_SCHEMA='vehicle_rental_db' AND TABLE_NAME='rental_charges' AND COLUMN_NAME='doorstep_fee') THEN
    ALTER TABLE rental_charges ADD COLUMN doorstep_fee DECIMAL(10,2) NOT NULL DEFAULT 0.00;
  END IF;
  IF NOT EXISTS (SELECT 1 FROM INFORMATION_SCHEMA.COLUMNS WHERE TABLE_SCHEMA='vehicle_rental_db' AND TABLE_NAME='rental_charges' AND COLUMN_NAME='protection_fee') THEN
    ALTER TABLE rental_charges ADD COLUMN protection_fee DECIMAL(10,2) NOT NULL DEFAULT 0.00;
  END IF;
END//
DELIMITER ;
CALL add_trip_option_columns();
DROP PROCEDURE IF EXISTS add_trip_option_columns;

-- Populate realistic starting fuel / EV battery % across fleet
UPDATE vehicles SET current_fuel_level = 'Full', current_battery_percent = NULL WHERE fuel_type <> 'Electric';
UPDATE vehicles SET current_fuel_level = '3/4', current_battery_percent = NULL WHERE fuel_type <> 'Electric' AND id % 4 = 0;
UPDATE vehicles SET current_fuel_level = '100%', current_battery_percent = 95 WHERE fuel_type = 'Electric';
UPDATE vehicles SET current_fuel_level = '85%',  current_battery_percent = 85 WHERE fuel_type = 'Electric' AND id % 2 = 0;
