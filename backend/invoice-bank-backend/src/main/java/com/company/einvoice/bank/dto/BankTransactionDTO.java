package com.company.einvoice.bank.dto;

import com.company.einvoice.common.TransactionStatus;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class BankTransactionDTO {
    private Long id;
    private Long bankAccountId;
    private LocalDate transactionDate;
    private LocalDate valueDate;
    private String description;
    private String reference;
    private BigDecimal amount;
    private BigDecimal balanceAfter;
    private String currency;
    private TransactionStatus status;
    private Long matchedInvoiceId;
    private Double matchConfidence;
    private String matchReason;
}

