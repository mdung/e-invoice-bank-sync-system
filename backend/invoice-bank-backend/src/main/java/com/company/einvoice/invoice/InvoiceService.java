package com.company.einvoice.invoice;

import com.company.einvoice.audit.AuditLog;
import com.company.einvoice.audit.AuditLogRepository;
import com.company.einvoice.common.InvoiceStatus;
import com.company.einvoice.config.TenantContext;
import com.company.einvoice.customer.Customer;
import com.company.einvoice.customer.CustomerRepository;
import com.company.einvoice.invoice.dto.InvoiceDTO;
import com.company.einvoice.invoice.dto.InvoiceLineDTO;
import com.company.einvoice.user.User;
import com.company.einvoice.user.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class InvoiceService {
    
    private final InvoiceRepository invoiceRepository;
    private final CustomerRepository customerRepository;
    private final AuditLogRepository auditLogRepository;
    private final UserRepository userRepository;
    
    @Transactional
    public InvoiceDTO createInvoice(InvoiceDTO dto) {
        Long tenantId = TenantContext.getCurrentTenant();
        Customer customer = customerRepository.findById(dto.getCustomerId())
                .orElseThrow(() -> new RuntimeException("Customer not found"));
        
        if (!customer.getTenant().getId().equals(tenantId)) {
            throw new RuntimeException("Customer does not belong to current tenant");
        }
        
        Invoice invoice = new Invoice();
        invoice.setInvoiceNumber(dto.getInvoiceNumber());
        invoice.setSeries(dto.getSeries());
        invoice.setIssueDate(dto.getIssueDate());
        invoice.setDueDate(dto.getDueDate());
        invoice.setStatus(InvoiceStatus.DRAFT);
        invoice.setCustomer(customer);
        invoice.setTenant(customer.getTenant());
        invoice.setCurrency(dto.getCurrency() != null ? dto.getCurrency() : "USD");
        
        if (dto.getLines() != null) {
            for (InvoiceLineDTO lineDto : dto.getLines()) {
                InvoiceLine line = new InvoiceLine();
                line.setInvoice(invoice);
                line.setDescription(lineDto.getDescription());
                line.setQuantity(lineDto.getQuantity() != null ? lineDto.getQuantity() : BigDecimal.ONE);
                line.setUnitPrice(lineDto.getUnitPrice() != null ? lineDto.getUnitPrice() : BigDecimal.ZERO);
                line.setTaxRate(lineDto.getTaxRate() != null ? lineDto.getTaxRate() : BigDecimal.ZERO);
                
                // Calculate amounts
                line.setLineAmount(line.getQuantity().multiply(line.getUnitPrice()));
                line.setTaxAmount(line.getLineAmount().multiply(line.getTaxRate()).divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP));
                line.setTotalLineAmount(line.getLineAmount().add(line.getTaxAmount()));
                
                invoice.getLines().add(line);
            }
        }
        
        // Calculate totals
        BigDecimal netAmount = invoice.getLines().stream()
                .map(InvoiceLine::getLineAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal taxAmount = invoice.getLines().stream()
                .map(InvoiceLine::getTaxAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal totalAmount = netAmount.add(taxAmount);
        
        invoice.setNetAmount(netAmount);
        invoice.setTaxAmount(taxAmount);
        invoice.setTotalAmount(totalAmount);
        invoice.setPaidAmount(BigDecimal.ZERO);
        invoice.setPaymentStatus("UNPAID");
        
        invoice = invoiceRepository.save(invoice);
        auditAction("CREATE", invoice.getId(), null, toJson(invoice));
        return toDTO(invoice);
    }
    
    @Transactional
    public InvoiceDTO approveInvoice(Long id) {
        Invoice invoice = getInvoiceById(id);
        if (invoice.getStatus() != InvoiceStatus.DRAFT) {
            throw new RuntimeException("Only DRAFT invoices can be approved");
        }
        
        String oldStatus = invoice.getStatus().name();
        invoice.setStatus(InvoiceStatus.APPROVED);
        invoice = invoiceRepository.save(invoice);
        auditAction("APPROVE", invoice.getId(), oldStatus, InvoiceStatus.APPROVED.name());
        return toDTO(invoice);
    }
    
    @Transactional
    public InvoiceDTO sendInvoice(Long id) {
        Invoice invoice = getInvoiceById(id);
        if (invoice.getStatus() != InvoiceStatus.APPROVED) {
            throw new RuntimeException("Only APPROVED invoices can be sent");
        }
        
        String oldStatus = invoice.getStatus().name();
        invoice.setStatus(InvoiceStatus.SENT);
        invoice = invoiceRepository.save(invoice);
        auditAction("SEND", invoice.getId(), oldStatus, InvoiceStatus.SENT.name());
        return toDTO(invoice);
    }
    
    @Transactional
    public InvoiceDTO cancelInvoice(Long id, String reason) {
        Invoice invoice = getInvoiceById(id);
        if (invoice.getStatus() == InvoiceStatus.PAID || invoice.getStatus() == InvoiceStatus.CANCELLED) {
            throw new RuntimeException("Cannot cancel paid or already cancelled invoice");
        }
        
        String oldStatus = invoice.getStatus().name();
        invoice.setStatus(InvoiceStatus.CANCELLED);
        invoice.setCancellationReason(reason);
        invoice = invoiceRepository.save(invoice);
        auditAction("CANCEL", invoice.getId(), oldStatus, InvoiceStatus.CANCELLED.name() + " - " + reason);
        return toDTO(invoice);
    }
    
    public List<InvoiceDTO> getInvoices(InvoiceStatus status, Long customerId, java.time.LocalDate startDate, java.time.LocalDate endDate) {
        Long tenantId = TenantContext.getCurrentTenant();
        List<Invoice> invoices = invoiceRepository.findWithFilters(tenantId, status, customerId, startDate, endDate);
        return invoices.stream().map(this::toDTO).collect(Collectors.toList());
    }
    
    public InvoiceDTO getInvoice(Long id) {
        return toDTO(getInvoiceById(id));
    }
    
    private Invoice getInvoiceById(Long id) {
        Long tenantId = TenantContext.getCurrentTenant();
        Invoice invoice = invoiceRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Invoice not found"));
        if (!invoice.getTenant().getId().equals(tenantId)) {
            throw new RuntimeException("Invoice does not belong to current tenant");
        }
        return invoice;
    }
    
    private InvoiceDTO toDTO(Invoice invoice) {
        InvoiceDTO dto = new InvoiceDTO();
        dto.setId(invoice.getId());
        dto.setInvoiceNumber(invoice.getInvoiceNumber());
        dto.setSeries(invoice.getSeries());
        dto.setIssueDate(invoice.getIssueDate());
        dto.setDueDate(invoice.getDueDate());
        dto.setStatus(invoice.getStatus());
        dto.setCustomerId(invoice.getCustomer().getId());
        dto.setCustomerName(invoice.getCustomer().getName());
        dto.setCurrency(invoice.getCurrency());
        dto.setTotalAmount(invoice.getTotalAmount());
        dto.setTaxAmount(invoice.getTaxAmount());
        dto.setNetAmount(invoice.getNetAmount());
        dto.setPaidAmount(invoice.getPaidAmount());
        dto.setPaymentStatus(invoice.getPaymentStatus());
        dto.setPaymentMethod(invoice.getPaymentMethod());
        dto.setCancellationReason(invoice.getCancellationReason());
        if (invoice.getBankAccount() != null) {
            dto.setBankAccountId(invoice.getBankAccount().getId());
        }
        if (invoice.getLines() != null) {
            dto.setLines(invoice.getLines().stream().map(this::lineToDTO).collect(Collectors.toList()));
        }
        return dto;
    }
    
    private InvoiceLineDTO lineToDTO(InvoiceLine line) {
        InvoiceLineDTO dto = new InvoiceLineDTO();
        dto.setId(line.getId());
        dto.setDescription(line.getDescription());
        dto.setQuantity(line.getQuantity());
        dto.setUnitPrice(line.getUnitPrice());
        dto.setTaxRate(line.getTaxRate());
        dto.setLineAmount(line.getLineAmount());
        dto.setTaxAmount(line.getTaxAmount());
        dto.setTotalLineAmount(line.getTotalLineAmount());
        return dto;
    }
    
    private void auditAction(String action, Long entityId, String oldValue, String newValue) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null) {
            User user = userRepository.findByUsername(auth.getName()).orElse(null);
            auditLogRepository.save(AuditLog.builder()
                    .user(user)
                    .action(action)
                    .entityType("INVOICE")
                    .entityId(entityId)
                    .previousValue(oldValue)
                    .newValue(newValue)
                    .build());
        }
    }
    
    private String toJson(Object obj) {
        return obj.toString(); // Simplified - use Jackson in production
    }
}

