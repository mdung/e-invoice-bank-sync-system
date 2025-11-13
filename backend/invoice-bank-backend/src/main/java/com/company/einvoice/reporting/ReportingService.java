package com.company.einvoice.reporting;

import com.company.einvoice.config.TenantContext;
import com.company.einvoice.invoice.Invoice;
import com.company.einvoice.invoice.InvoiceRepository;
import com.company.einvoice.bank.BankTransaction;
import com.company.einvoice.bank.BankTransactionRepository;
import com.company.einvoice.common.TransactionStatus;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class ReportingService {
    
    private final InvoiceRepository invoiceRepository;
    private final BankTransactionRepository transactionRepository;
    
    public Map<String, Object> getDashboardStats() {
        Long tenantId = TenantContext.getCurrentTenant();
        LocalDate now = LocalDate.now();
        LocalDate startOfMonth = now.withDayOfMonth(1);
        
        List<Invoice> allInvoices = invoiceRepository.findByTenantId(tenantId);
        List<Invoice> monthInvoices = invoiceRepository.findWithFilters(tenantId, null, null, startOfMonth, now);
        
        long totalInvoicesThisMonth = monthInvoices.size();
        long unpaidInvoices = allInvoices.stream()
                .filter(i -> !i.getPaymentStatus().equals("PAID") && !i.getStatus().name().equals("CANCELLED"))
                .count();
        
        BigDecimal totalAmountThisMonth = monthInvoices.stream()
                .map(Invoice::getTotalAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        List<BankTransaction> matchedTransactions = transactionRepository
                .findByStatusAndBankAccountTenantId(TransactionStatus.MATCHED, tenantId);
        List<BankTransaction> allTransactions = transactionRepository
                .findWithFilters(tenantId, null, null, null, null);
        
        double reconciliationRate = allTransactions.isEmpty() ? 0.0 :
                (double) matchedTransactions.size() / allTransactions.size() * 100;
        
        Map<String, Object> stats = new HashMap<>();
        stats.put("totalInvoicesThisMonth", totalInvoicesThisMonth);
        stats.put("unpaidInvoices", unpaidInvoices);
        stats.put("totalAmountThisMonth", totalAmountThisMonth);
        stats.put("reconciliationRate", Math.round(reconciliationRate * 100.0) / 100.0);
        stats.put("matchedTransactions", matchedTransactions.size());
        stats.put("totalTransactions", allTransactions.size());
        
        return stats;
    }
    
    public List<Invoice> getOverdueInvoices() {
        Long tenantId = TenantContext.getCurrentTenant();
        return invoiceRepository.findOverdueInvoices(tenantId, LocalDate.now());
    }
}

