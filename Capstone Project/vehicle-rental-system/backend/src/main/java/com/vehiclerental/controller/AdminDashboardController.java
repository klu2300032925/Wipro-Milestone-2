package com.vehiclerental.controller;

import com.vehiclerental.service.ReportService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.nio.charset.StandardCharsets;
import java.util.Map;

@RestController
@RequestMapping("/api/admin")
public class AdminDashboardController {

    private final ReportService reportService;

    public AdminDashboardController(ReportService reportService) {
        this.reportService = reportService;
    }

    @GetMapping("/dashboard")
    public ResponseEntity<Map<String, Object>> dashboard() {
        return ResponseEntity.ok(reportService.getSummary());
    }

    @GetMapping("/reports/summary")
    public ResponseEntity<Map<String, Object>> summary() {
        return ResponseEntity.ok(reportService.getSummary());
    }

    @GetMapping("/reports/revenue")
    public ResponseEntity<Map<String, Object>> revenue(@RequestParam(defaultValue = "monthly") String period) {
        return ResponseEntity.ok(reportService.getRevenueReport(period));
    }

    @GetMapping("/reports/export/csv")
    public ResponseEntity<byte[]> exportCsv(
            @RequestParam(defaultValue = "revenue") String type,
            @RequestParam(defaultValue = "monthly") String period
    ) {
        String csv;
        String filename;
        if ("bookings".equalsIgnoreCase(type)) {
            csv = reportService.exportBookingsCsv();
            filename = "bookings-report.csv";
        } else {
            csv = reportService.exportRevenueCsv(period);
            filename = "revenue-report-" + period.toLowerCase() + ".csv";
        }
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + filename + "\"")
                .contentType(new MediaType("text", "csv", StandardCharsets.UTF_8))
                .body(csv.getBytes(StandardCharsets.UTF_8));
    }
}
