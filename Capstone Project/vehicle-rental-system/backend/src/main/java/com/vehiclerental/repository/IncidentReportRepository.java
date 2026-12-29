package com.vehiclerental.repository;

import com.vehiclerental.entity.IncidentReport;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface IncidentReportRepository extends JpaRepository<IncidentReport, Long> {
    List<IncidentReport> findAllByOrderByCreatedAtDesc();
    List<IncidentReport> findByCustomerIdOrderByCreatedAtDesc(Long customerId);
    List<IncidentReport> findByBookingIdOrderByCreatedAtDesc(Long bookingId);
}
