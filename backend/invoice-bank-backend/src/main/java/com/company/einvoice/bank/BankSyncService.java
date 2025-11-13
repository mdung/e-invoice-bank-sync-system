package com.company.einvoice.bank;

import com.company.einvoice.common.IntegrationType;
import com.company.einvoice.common.TransactionStatus;
import com.company.einvoice.config.TenantContext;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class BankSyncService {
    
    private final BankAccountRepository bankAccountRepository;
    private final BankTransactionRepository bankTransactionRepository;
    private final BankConnector bankConnector;
    
    @Transactional
    public List<BankTransaction> importFromFile(MultipartFile file, Long bankAccountId) {
        Long tenantId = TenantContext.getCurrentTenant();
        BankAccount account = bankAccountRepository.findById(bankAccountId)
                .orElseThrow(() -> new RuntimeException("Bank account not found"));
        
        if (!account.getTenant().getId().equals(tenantId)) {
            throw new RuntimeException("Bank account does not belong to current tenant");
        }
        
        List<BankTransaction> transactions = new ArrayList<>();
        
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(file.getInputStream()))) {
            String line;
            boolean firstLine = true;
            DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
            
            while ((line = reader.readLine()) != null) {
                if (firstLine) {
                    firstLine = false;
                    continue; // Skip header
                }
                
                String[] parts = line.split(",");
                if (parts.length >= 4) {
                    BankTransaction transaction = new BankTransaction();
                    transaction.setBankAccount(account);
                    transaction.setTransactionDate(LocalDate.parse(parts[0].trim(), dateFormatter));
                    transaction.setValueDate(parts.length > 1 ? LocalDate.parse(parts[1].trim(), dateFormatter) : transaction.getTransactionDate());
                    transaction.setDescription(parts.length > 2 ? parts[2].trim() : "");
                    transaction.setReference(parts.length > 3 ? parts[3].trim() : "");
                    transaction.setAmount(new BigDecimal(parts.length > 4 ? parts[4].trim() : "0"));
                    transaction.setBalanceAfter(parts.length > 5 ? new BigDecimal(parts[5].trim()) : null);
                    transaction.setCurrency(account.getCurrency());
                    transaction.setStatus(TransactionStatus.NEW);
                    
                    transactions.add(bankTransactionRepository.save(transaction));
                }
            }
            
            account.setLastSyncAt(java.time.LocalDateTime.now());
            bankAccountRepository.save(account);
            
            log.info("Imported {} transactions from file for account {}", transactions.size(), bankAccountId);
            return transactions;
        } catch (Exception e) {
            log.error("Error importing transactions from file", e);
            throw new RuntimeException("Failed to import transactions: " + e.getMessage());
        }
    }
    
    @Transactional
    public List<BankTransaction> syncFromApi(Long bankAccountId) {
        Long tenantId = TenantContext.getCurrentTenant();
        BankAccount account = bankAccountRepository.findById(bankAccountId)
                .orElseThrow(() -> new RuntimeException("Bank account not found"));
        
        if (!account.getTenant().getId().equals(tenantId)) {
            throw new RuntimeException("Bank account does not belong to current tenant");
        }
        
        if (account.getIntegrationType() != IntegrationType.API && account.getIntegrationType() != IntegrationType.BOTH) {
            throw new RuntimeException("Bank account does not support API integration");
        }
        
        List<BankTransaction> transactions = bankConnector.fetchTransactions(account);
        
        for (BankTransaction transaction : transactions) {
            transaction.setBankAccount(account);
            transaction.setStatus(TransactionStatus.NEW);
            bankTransactionRepository.save(transaction);
        }
        
        account.setLastSyncAt(java.time.LocalDateTime.now());
        bankAccountRepository.save(account);
        
        log.info("Synced {} transactions from API for account {}", transactions.size(), bankAccountId);
        return transactions;
    }
    
    @Scheduled(fixedRate = 900000) // Every 15 minutes
    public void scheduledSync() {
        log.info("Running scheduled bank sync");
        List<BankAccount> accounts = bankAccountRepository.findAll().stream()
                .filter(acc -> acc.getIsActive() && 
                        (acc.getIntegrationType() == IntegrationType.API || acc.getIntegrationType() == IntegrationType.BOTH))
                .toList();
        
        for (BankAccount account : accounts) {
            try {
                TenantContext.setCurrentTenant(account.getTenant().getId());
                syncFromApi(account.getId());
            } catch (Exception e) {
                log.error("Error syncing account {}: {}", account.getId(), e.getMessage());
            } finally {
                TenantContext.clear();
            }
        }
    }
}

