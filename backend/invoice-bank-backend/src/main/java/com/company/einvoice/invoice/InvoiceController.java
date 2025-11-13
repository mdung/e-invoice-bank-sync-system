package com.company.einvoice.invoice;

import com.company.einvoice.common.dto.ApiResponse;
import com.company.einvoice.common.InvoiceStatus;
import com.company.einvoice.invoice.dto.InvoiceDTO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/invoices")
@RequiredArgsConstructor
public class InvoiceController {
    
    private final InvoiceService invoiceService;
    
    @PostMapping
    public ResponseEntity<ApiResponse<InvoiceDTO>> createInvoice(@Valid @RequestBody InvoiceDTO dto) {
        InvoiceDTO invoice = invoiceService.createInvoice(dto);
        return ResponseEntity.ok(ApiResponse.success("Invoice created successfully", invoice));
    }
    
    @GetMapping
    public ResponseEntity<ApiResponse<List<InvoiceDTO>>> getInvoices(
            @RequestParam(required = false) InvoiceStatus status,
            @RequestParam(required = false) Long customerId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        List<InvoiceDTO> invoices = invoiceService.getInvoices(status, customerId, startDate, endDate);
        return ResponseEntity.ok(ApiResponse.success(invoices));
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<InvoiceDTO>> getInvoice(@PathVariable Long id) {
        InvoiceDTO invoice = invoiceService.getInvoice(id);
        return ResponseEntity.ok(ApiResponse.success(invoice));
    }
    
    @PostMapping("/{id}/approve")
    public ResponseEntity<ApiResponse<InvoiceDTO>> approveInvoice(@PathVariable Long id) {
        InvoiceDTO invoice = invoiceService.approveInvoice(id);
        return ResponseEntity.ok(ApiResponse.success("Invoice approved", invoice));
    }
    
    @PostMapping("/{id}/send")
    public ResponseEntity<ApiResponse<InvoiceDTO>> sendInvoice(@PathVariable Long id) {
        InvoiceDTO invoice = invoiceService.sendInvoice(id);
        return ResponseEntity.ok(ApiResponse.success("Invoice sent", invoice));
    }
    
    @PostMapping("/{id}/cancel")
    public ResponseEntity<ApiResponse<InvoiceDTO>> cancelInvoice(
            @PathVariable Long id,
            @RequestParam(required = false) String reason) {
        InvoiceDTO invoice = invoiceService.cancelInvoice(id, reason);
        return ResponseEntity.ok(ApiResponse.success("Invoice cancelled", invoice));
    }
}

