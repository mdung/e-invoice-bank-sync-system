package com.company.einvoice.reporting;

import com.company.einvoice.common.dto.ApiResponse;
import com.company.einvoice.invoice.Invoice;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/reports")
@RequiredArgsConstructor
public class ReportingController {
    
    private final ReportingService reportingService;
    
    @GetMapping("/dashboard")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getDashboardStats() {
        Map<String, Object> stats = reportingService.getDashboardStats();
        return ResponseEntity.ok(ApiResponse.success(stats));
    }
    
    @GetMapping("/overdue")
    public ResponseEntity<ApiResponse<List<Invoice>>> getOverdueInvoices() {
        List<Invoice> invoices = reportingService.getOverdueInvoices();
        return ResponseEntity.ok(ApiResponse.success(invoices));
    }
}

