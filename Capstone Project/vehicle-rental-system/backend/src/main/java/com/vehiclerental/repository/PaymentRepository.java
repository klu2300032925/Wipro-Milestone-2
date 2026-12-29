package com.vehiclerental.repository;

import com.vehiclerental.entity.Payment;
import com.vehiclerental.entity.enums.PaymentStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public interface PaymentRepository extends JpaRepository<Payment, Long> {
    List<Payment> findAllByOrderByCreatedAtDesc();
    List<Payment> findByCustomerIdOrderByCreatedAtDesc(Long customerId);
    List<Payment> findByBookingIdOrderByCreatedAtDesc(Long bookingId);
    List<Payment> findByStatusOrderByPaidAtDesc(PaymentStatus status);
    boolean existsByCustomerId(Long customerId);
    boolean existsByBookingId(Long bookingId);

    @Query("SELECT COALESCE(SUM(p.amount), 0) FROM Payment p WHERE p.status = com.vehiclerental.entity.enums.PaymentStatus.PAID")
    BigDecimal sumTotalPaidRevenue();

    @Query("SELECT COALESCE(SUM(p.amount), 0) FROM Payment p WHERE p.booking.id = :bookingId AND p.status = com.vehiclerental.entity.enums.PaymentStatus.PAID")
    BigDecimal sumPaidByBookingId(@Param("bookingId") Long bookingId);

    @Query("SELECT COALESCE(SUM(p.amount), 0) FROM Payment p WHERE p.customer.id = :customerId AND p.status = com.vehiclerental.entity.enums.PaymentStatus.PAID")
    BigDecimal sumPaidByCustomerId(@Param("customerId") Long customerId);

    @Query("SELECT p FROM Payment p WHERE p.status = com.vehiclerental.entity.enums.PaymentStatus.PAID " +
           "AND COALESCE(p.paidAt, p.createdAt) >= :start AND COALESCE(p.paidAt, p.createdAt) < :end " +
           "ORDER BY COALESCE(p.paidAt, p.createdAt) ASC")
    List<Payment> findPaidBetween(@Param("start") LocalDateTime start, @Param("end") LocalDateTime end);

    @Query("SELECT p FROM Payment p WHERE " +
           "(:status IS NULL OR p.status = :status) " +
           "AND (:q IS NULL OR :q = '' OR LOWER(p.receiptNumber) LIKE LOWER(CONCAT('%', :q, '%')) " +
           "OR LOWER(p.booking.bookingCode) LIKE LOWER(CONCAT('%', :q, '%')) " +
           "OR LOWER(p.customer.fullName) LIKE LOWER(CONCAT('%', :q, '%')) " +
           "OR LOWER(COALESCE(p.transactionReference, '')) LIKE LOWER(CONCAT('%', :q, '%'))) " +
           "ORDER BY p.createdAt DESC")
    List<Payment> search(@Param("status") PaymentStatus status, @Param("q") String q);
}
