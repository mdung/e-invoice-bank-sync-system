package com.company.einvoice.invoice;

import com.company.einvoice.bank.BankAccount;
import com.company.einvoice.common.BaseEntity;
import com.company.einvoice.common.InvoiceStatus;
import com.company.einvoice.customer.Customer;
import com.company.einvoice.tenant.Tenant;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "invoices")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Invoice extends BaseEntity {
    
    @Column(name = "invoice_number", nullable = false)
    private String invoiceNumber;
    
    private String series;
    
    @Column(name = "issue_date", nullable = false)
    private LocalDate issueDate;
    
    @Column(name = "due_date", nullable = false)
    private LocalDate dueDate;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private InvoiceStatus status = InvoiceStatus.DRAFT;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id", nullable = false)
    private Customer customer;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "tenant_id", nullable = false)
    private Tenant tenant;
    
    @Column(length = 3)
    private String currency = "USD";
    
    @Column(name = "total_amount", precision = 19, scale = 2)
    private BigDecimal totalAmount = BigDecimal.ZERO;
    
    @Column(name = "tax_amount", precision = 19, scale = 2)
    private BigDecimal taxAmount = BigDecimal.ZERO;
    
    @Column(name = "net_amount", precision = 19, scale = 2)
    private BigDecimal netAmount = BigDecimal.ZERO;
    
    @Column(name = "paid_amount", precision = 19, scale = 2)
    private BigDecimal paidAmount = BigDecimal.ZERO;
    
    @Column(name = "payment_status")
    private String paymentStatus = "UNPAID";
    
    @Column(name = "payment_method")
    private String paymentMethod;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "bank_account_id")
    private BankAccount bankAccount;
    
    @Column(name = "cancellation_reason")
    private String cancellationReason;
    
    @OneToMany(mappedBy = "invoice", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<InvoiceLine> lines = new ArrayList<>();
    
    @Column(name = "pdf_path")
    private String pdfPath;
    
    @Column(name = "xml_path")
    private String xmlPath;
}

