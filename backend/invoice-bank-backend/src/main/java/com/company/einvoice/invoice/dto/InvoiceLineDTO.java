package com.company.einvoice.invoice.dto;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class InvoiceLineDTO {
    private Long id;
    private String description;
    private BigDecimal quantity;
    private BigDecimal unitPrice;
    private BigDecimal taxRate;
    private BigDecimal lineAmount;
    private BigDecimal taxAmount;
    private BigDecimal totalLineAmount;
}

