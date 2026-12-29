USE vehicle_rental_db;

-- 1. Notifications table (powers NotificationService)
CREATE TABLE IF NOT EXISTS notifications (
    id                 BIGINT AUTO_INCREMENT PRIMARY KEY,
    recipient_role     VARCHAR(20)  NOT NULL,
    recipient_id       BIGINT       NOT NULL,
    title              VARCHAR(140) NOT NULL,
    message            VARCHAR(500) NOT NULL,
    notification_type  VARCHAR(30)  NOT NULL DEFAULT 'GENERAL',
    reference_code     VARCHAR(50)  NULL,
    is_read            TINYINT(1)   NOT NULL DEFAULT 0,
    created_at         DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_notif_recipient (recipient_role, recipient_id, is_read),
    INDEX idx_notif_created (created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 2. Vehicle Feedback & Ratings table (Functional Module #8)
CREATE TABLE IF NOT EXISTS vehicle_feedback (
    id           BIGINT AUTO_INCREMENT PRIMARY KEY,
    booking_id   BIGINT       NOT NULL,
    customer_id  BIGINT       NOT NULL,
    vehicle_id   BIGINT       NOT NULL,
    rating       INT          NOT NULL,
    comment      VARCHAR(800) NULL,
    created_at   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uk_feedback_booking UNIQUE (booking_id),
    CONSTRAINT fk_feedback_booking FOREIGN KEY (booking_id) REFERENCES bookings(id) ON DELETE CASCADE,
    CONSTRAINT fk_feedback_customer FOREIGN KEY (customer_id) REFERENCES customers(id) ON DELETE CASCADE,
    CONSTRAINT fk_feedback_vehicle FOREIGN KEY (vehicle_id) REFERENCES vehicles(id) ON DELETE CASCADE,
    CONSTRAINT chk_feedback_rating CHECK (rating BETWEEN 1 AND 5),
    INDEX idx_feedback_vehicle (vehicle_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
