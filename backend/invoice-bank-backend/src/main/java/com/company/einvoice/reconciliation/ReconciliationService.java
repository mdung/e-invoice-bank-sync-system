package com.company.einvoice.reconciliation;

import com.company.einvoice.bank.BankTransaction;
import com.company.einvoice.bank.BankTransactionRepository;
import com.company.einvoice.common.TransactionStatus;
import com.company.einvoice.config.TenantContext;
import com.company.einvoice.invoice.Invoice;
import com.company.einvoice.invoice.InvoiceRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class ReconciliationService {
    
    private final BankTransactionRepository transactionRepository;
    private final InvoiceRepository invoiceRepository;
    
    @Transactional
    public List<MatchResult> autoMatch() {
        Long tenantId = TenantContext.getCurrentTenant();
        List<BankTransaction> unmatchedTransactions = transactionRepository
                .findByStatusAndBankAccountTenantId(TransactionStatus.NEW, tenantId);
        
        List<MatchResult> results = new ArrayList<>();
        
        for (BankTransaction transaction : unmatchedTransactions) {
            List<MatchCandidate> candidates = findMatchCandidates(transaction);
            
            if (!candidates.isEmpty()) {
                MatchCandidate bestMatch = candidates.get(0);
                if (bestMatch.getConfidence() >= 0.8) {
                    matchTransaction(transaction, bestMatch.getInvoice(), bestMatch.getConfidence(), bestMatch.getReason());
                    results.add(new MatchResult(transaction.getId(), bestMatch.getInvoice().getId(), true, "Auto-matched"));
                } else {
                    results.add(new MatchResult(transaction.getId(), null, false, "Low confidence match found"));
                }
            } else {
                results.add(new MatchResult(transaction.getId(), null, false, "No match found"));
            }
        }
        
        return results;
    }
    
    @Transactional
    public void manualMatch(Long transactionId, Long invoiceId) {
        BankTransaction transaction = transactionRepository.findById(transactionId)
                .orElseThrow(() -> new RuntimeException("Transaction not found"));
        
        Long tenantId = TenantContext.getCurrentTenant();
        if (!transaction.getBankAccount().getTenant().getId().equals(tenantId)) {
            throw new RuntimeException("Transaction does not belong to current tenant");
        }
        
        Invoice invoice = invoiceRepository.findById(invoiceId)
                .orElseThrow(() -> new RuntimeException("Invoice not found"));
        
        if (!invoice.getTenant().getId().equals(tenantId)) {
            throw new RuntimeException("Invoice does not belong to current tenant");
        }
        
        matchTransaction(transaction, invoice, 1.0, "Manual match");
    }
    
    @Transactional
    public void ignoreTransaction(Long transactionId) {
        BankTransaction transaction = transactionRepository.findById(transactionId)
                .orElseThrow(() -> new RuntimeException("Transaction not found"));
        
        Long tenantId = TenantContext.getCurrentTenant();
        if (!transaction.getBankAccount().getTenant().getId().equals(tenantId)) {
            throw new RuntimeException("Transaction does not belong to current tenant");
        }
        
        transaction.setStatus(TransactionStatus.IGNORED);
        transactionRepository.save(transaction);
    }
    
    public List<MatchCandidate> findMatchCandidates(BankTransaction transaction) {
        Long tenantId = TenantContext.getCurrentTenant();
        List<MatchCandidate> candidates = new ArrayList<>();
        
        // Rule 1: Exact amount match within date range
        LocalDate startDate = transaction.getTransactionDate().minusDays(7);
        LocalDate endDate = transaction.getTransactionDate().plusDays(7);
        
        List<Invoice> invoicesByAmount = invoiceRepository.findWithFilters(
                tenantId, null, null, startDate, endDate);
        
        for (Invoice invoice : invoicesByAmount) {
            if (invoice.getStatus().name().equals("PAID") || invoice.getStatus().name().equals("CANCELLED")) {
                continue;
            }
            
            BigDecimal remainingAmount = invoice.getTotalAmount().subtract(invoice.getPaidAmount());
            double confidence = 0.0;
            String reason = "";
            
            // Exact amount match
            if (remainingAmount.compareTo(transaction.getAmount().abs()) == 0) {
                confidence = 0.9;
                reason = "Exact amount match";
            }
            // Amount within 1% tolerance
            else if (remainingAmount.multiply(BigDecimal.valueOf(0.99)).compareTo(transaction.getAmount().abs()) <= 0 &&
                     remainingAmount.multiply(BigDecimal.valueOf(1.01)).compareTo(transaction.getAmount().abs()) >= 0) {
                confidence = 0.7;
                reason = "Amount match within 1% tolerance";
            }
            
            // Reference contains invoice number
            if (transaction.getReference() != null && 
                transaction.getReference().contains(invoice.getInvoiceNumber())) {
                confidence = Math.max(confidence, 0.95);
                reason = reason.isEmpty() ? "Reference match" : reason + " + Reference match";
            }
            
            // Date proximity to due date
            long daysDiff = Math.abs(java.time.temporal.ChronoUnit.DAYS.between(
                    transaction.getTransactionDate(), invoice.getDueDate()));
            if (daysDiff <= 7) {
                confidence += 0.1;
                reason = reason.isEmpty() ? "Date proximity" : reason + " + Date proximity";
            }
            
            if (confidence > 0.0) {
                candidates.add(new MatchCandidate(invoice, confidence, reason));
            }
        }
        
        // Sort by confidence descending
        candidates.sort((a, b) -> Double.compare(b.getConfidence(), a.getConfidence()));
        
        return candidates;
    }
    
    private void matchTransaction(BankTransaction transaction, Invoice invoice, double confidence, String reason) {
        transaction.setStatus(TransactionStatus.MATCHED);
        transaction.setMatchedInvoice(invoice);
        transaction.setMatchConfidence(confidence);
        transaction.setMatchReason(reason);
        transactionRepository.save(transaction);
        
        // Update invoice payment status
        BigDecimal newPaidAmount = invoice.getPaidAmount().add(transaction.getAmount().abs());
        invoice.setPaidAmount(newPaidAmount);
        
        if (newPaidAmount.compareTo(invoice.getTotalAmount()) >= 0) {
            invoice.setPaymentStatus("PAID");
            invoice.setStatus(com.company.einvoice.common.InvoiceStatus.PAID);
        } else if (newPaidAmount.compareTo(BigDecimal.ZERO) > 0) {
            invoice.setPaymentStatus("PARTIALLY_PAID");
            invoice.setStatus(com.company.einvoice.common.InvoiceStatus.PARTIALLY_PAID);
        }
        
        invoiceRepository.save(invoice);
    }
    
    public static class MatchCandidate {
        private final Invoice invoice;
        private final double confidence;
        private final String reason;
        
        public MatchCandidate(Invoice invoice, double confidence, String reason) {
            this.invoice = invoice;
            this.confidence = confidence;
            this.reason = reason;
        }
        
        public Invoice getInvoice() { return invoice; }
        public double getConfidence() { return confidence; }
        public String getReason() { return reason; }
    }
    
    public static class MatchResult {
        private final Long transactionId;
        private final Long invoiceId;
        private final boolean matched;
        private final String message;
        
        public MatchResult(Long transactionId, Long invoiceId, boolean matched, String message) {
            this.transactionId = transactionId;
            this.invoiceId = invoiceId;
            this.matched = matched;
            this.message = message;
        }
        
        public Long getTransactionId() { return transactionId; }
        public Long getInvoiceId() { return invoiceId; }
        public boolean isMatched() { return matched; }
        public String getMessage() { return message; }
    }
}

