package com.vehiclerental.service;

import com.vehiclerental.entity.Payment;
import com.vehiclerental.entity.enums.BookingStatus;
import com.vehiclerental.entity.enums.VehicleStatus;
import com.vehiclerental.repository.*;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.*;

@Service
public class ReportService {

    private final VehicleRepository vehicleRepo;
    private final CustomerRepository customerRepo;
    private final BookingRepository bookingRepo;
    private final PaymentRepository paymentRepo;
    private final MaintenanceRepository maintenanceRepo;

    public ReportService(VehicleRepository vehicleRepo,
                         CustomerRepository customerRepo,
                         BookingRepository bookingRepo,
                         PaymentRepository paymentRepo,
                         MaintenanceRepository maintenanceRepo) {
        this.vehicleRepo = vehicleRepo;
        this.customerRepo = customerRepo;
        this.bookingRepo = bookingRepo;
        this.paymentRepo = paymentRepo;
        this.maintenanceRepo = maintenanceRepo;
    }

    public Map<String, Object> getPublicStats() {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("totalVehicles", vehicleRepo.count());
        m.put("availableVehicles", vehicleRepo.countByStatus(VehicleStatus.AVAILABLE));
        m.put("totalCustomers", customerRepo.count());
        m.put("completedBookings", bookingRepo.countByStatus(BookingStatus.COMPLETED));
        return m;
    }

    public Map<String, Object> getSummary() {
        Map<String, Object> m = new LinkedHashMap<>();
        long totalVehicles = vehicleRepo.count();
        long availableVehicles = vehicleRepo.countByStatus(VehicleStatus.AVAILABLE);
        long bookedVehicles = vehicleRepo.countByStatus(VehicleStatus.BOOKED);
        long maintenanceVehicles = vehicleRepo.countByStatus(VehicleStatus.MAINTENANCE);

        long totalBookings = bookingRepo.count();
        long pendingBookings = bookingRepo.countByStatus(BookingStatus.PENDING);
        long confirmedBookings = bookingRepo.countByStatus(BookingStatus.CONFIRMED);
        long activeBookings = bookingRepo.countByStatus(BookingStatus.ACTIVE);
        long completedBookings = bookingRepo.countByStatus(BookingStatus.COMPLETED);
        long cancelledBookings = bookingRepo.countByStatus(BookingStatus.CANCELLED);

        BigDecimal totalRevenue = nullSafe(paymentRepo.sumTotalPaidRevenue());
        BigDecimal totalMaintenanceCost = nullSafe(maintenanceRepo.sumTotalMaintenanceCost());
        BigDecimal netRevenue = totalRevenue.subtract(totalMaintenanceCost).setScale(2, RoundingMode.HALF_UP);

        m.put("totalVehicles", totalVehicles);
        m.put("availableVehicles", availableVehicles);
        m.put("bookedVehicles", bookedVehicles);
        m.put("maintenanceVehicles", maintenanceVehicles);
        m.put("totalCustomers", customerRepo.count());
        m.put("totalBookings", totalBookings);
        m.put("pendingBookings", pendingBookings);
        m.put("confirmedBookings", confirmedBookings);
        m.put("activeBookings", activeBookings);
        m.put("completedBookings", completedBookings);
        m.put("cancelledBookings", cancelledBookings);
        m.put("totalRevenue", totalRevenue);
        m.put("totalMaintenanceCost", totalMaintenanceCost);
        m.put("netRevenue", netRevenue);
        return m;
    }

    public Map<String, Object> getCustomerSummary(Long customerId) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("totalBookings", bookingRepo.countByCustomerId(customerId));
        m.put("pendingBookings", bookingRepo.countByCustomerIdAndStatus(customerId, BookingStatus.PENDING));
        m.put("activeBookings", bookingRepo.countByCustomerIdAndStatus(customerId, BookingStatus.ACTIVE)
                + bookingRepo.countByCustomerIdAndStatus(customerId, BookingStatus.CONFIRMED));
        m.put("completedBookings", bookingRepo.countByCustomerIdAndStatus(customerId, BookingStatus.COMPLETED));
        m.put("totalSpent", nullSafe(paymentRepo.sumPaidByCustomerId(customerId)));
        return m;
    }

    public Map<String, Object> getRevenueReport(String period) {
        String normalized = period == null ? "monthly" : period.trim().toLowerCase();
        LocalDate today = LocalDate.now();
        LocalDateTime start;
        LocalDateTime end = today.plusDays(1).atStartOfDay();

        Map<String, BigDecimal> bucketTotals = new LinkedHashMap<>();
        Map<String, Long> bucketCounts = new LinkedHashMap<>();

        if ("daily".equals(normalized)) {
            start = today.minusDays(29).atStartOfDay();
            for (int i = 29; i >= 0; i--) {
                String label = today.minusDays(i).format(DateTimeFormatter.ISO_LOCAL_DATE);
                bucketTotals.put(label, BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP));
                bucketCounts.put(label, 0L);
            }
            for (Payment p : paymentRepo.findPaidBetween(start, end)) {
                LocalDate d = (p.getPaidAt() != null ? p.getPaidAt() : p.getCreatedAt()).toLocalDate();
                String key = d.format(DateTimeFormatter.ISO_LOCAL_DATE);
                bucketTotals.computeIfPresent(key, (k, v) -> v.add(p.getAmount()));
                bucketCounts.computeIfPresent(key, (k, v) -> v + 1);
            }
        } else if ("yearly".equals(normalized)) {
            int startYear = today.getYear() - 4;
            start = LocalDate.of(startYear, 1, 1).atStartOfDay();
            for (int y = startYear; y <= today.getYear(); y++) {
                String label = String.valueOf(y);
                bucketTotals.put(label, BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP));
                bucketCounts.put(label, 0L);
            }
            for (Payment p : paymentRepo.findPaidBetween(start, end)) {
                int y = (p.getPaidAt() != null ? p.getPaidAt() : p.getCreatedAt()).getYear();
                String key = String.valueOf(y);
                bucketTotals.computeIfPresent(key, (k, v) -> v.add(p.getAmount()));
                bucketCounts.computeIfPresent(key, (k, v) -> v + 1);
            }
        } else {
            normalized = "monthly";
            YearMonth currentYm = YearMonth.from(today);
            YearMonth startYm = currentYm.minusMonths(11);
            start = startYm.atDay(1).atStartOfDay();
            for (int i = 11; i >= 0; i--) {
                String label = currentYm.minusMonths(i).toString();
                bucketTotals.put(label, BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP));
                bucketCounts.put(label, 0L);
            }
            for (Payment p : paymentRepo.findPaidBetween(start, end)) {
                YearMonth ym = YearMonth.from(p.getPaidAt() != null ? p.getPaidAt() : p.getCreatedAt());
                String key = ym.toString();
                bucketTotals.computeIfPresent(key, (k, v) -> v.add(p.getAmount()));
                bucketCounts.computeIfPresent(key, (k, v) -> v + 1);
            }
        }

        List<Map<String, Object>> rows = new ArrayList<>();
        BigDecimal total = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        long totalTx = 0;
        for (String key : bucketTotals.keySet()) {
            BigDecimal amt = bucketTotals.get(key).setScale(2, RoundingMode.HALF_UP);
            long cnt = bucketCounts.get(key);
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("label", key);
            row.put("revenue", amt);
            row.put("transactions", cnt);
            rows.add(row);
            total = total.add(amt);
            totalTx += cnt;
        }

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("period", normalized);
        result.put("totalRevenue", total);
        result.put("totalTransactions", totalTx);
        result.put("rows", rows);
        return result;
    }

    @SuppressWarnings("unchecked")
    public String exportRevenueCsv(String period) {
        Map<String, Object> report = getRevenueReport(period);
        StringBuilder sb = new StringBuilder();
        sb.append("Period,Label,Transactions,Revenue (INR)\n");
        List<Map<String, Object>> rows = (List<Map<String, Object>>) report.get("rows");
        for (Map<String, Object> row : rows) {
            sb.append(report.get("period")).append(',')
              .append(row.get("label")).append(',')
              .append(row.get("transactions")).append(',')
              .append(row.get("revenue")).append('\n');
        }
        sb.append("TOTAL,ALL,")
          .append(report.get("totalTransactions")).append(',')
          .append(report.get("totalRevenue")).append('\n');
        return sb.toString();
    }

    public String exportBookingsCsv() {
        StringBuilder sb = new StringBuilder();
        sb.append("Booking Code,Customer,Email,Vehicle,Reg No,Pickup,Return,Mode,Status,Total Amount\n");
        bookingRepo.findAllByOrderByCreatedAtDesc().forEach(b -> {
            BigDecimal total = b.getRentalCharge() != null ? b.getRentalCharge().getTotalAmount() : BigDecimal.ZERO;
            sb.append(csv(b.getBookingCode())).append(',')
              .append(csv(b.getCustomer().getFullName())).append(',')
              .append(csv(b.getCustomer().getEmail())).append(',')
              .append(csv(b.getVehicle().getName())).append(',')
              .append(csv(b.getVehicle().getRegistrationNumber())).append(',')
              .append(csv(String.valueOf(b.getPickupDatetime()))).append(',')
              .append(csv(String.valueOf(b.getReturnDatetime()))).append(',')
              .append(csv(b.getRentalMode().name())).append(',')
              .append(csv(b.getStatus().name())).append(',')
              .append(total).append('\n');
        });
        return sb.toString();
    }

    private BigDecimal nullSafe(BigDecimal v) {
        return v == null ? BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP) : v.setScale(2, RoundingMode.HALF_UP);
    }

    private String csv(String s) {
        if (s == null) return "";
        return "\"" + s.replace("\"", "\"\"") + "\"";
    }
}
