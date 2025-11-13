package com.company.einvoice.invoice.dto;

import com.company.einvoice.common.InvoiceStatus;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Data
public class InvoiceDTO {
    private Long id;
    private String invoiceNumber;
    private String series;
    private LocalDate issueDate;
    private LocalDate dueDate;
    private InvoiceStatus status;
    private Long customerId;
    private String customerName;
    private String currency;
    private BigDecimal totalAmount;
    private BigDecimal taxAmount;
    private BigDecimal netAmount;
    private BigDecimal paidAmount;
    private String paymentStatus;
    private String paymentMethod;
    private Long bankAccountId;
    private String cancellationReason;
    private List<InvoiceLineDTO> lines;
}

