package com.company.einvoice.bank;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

@Component
@Slf4j
public class DemoBankConnector implements BankConnector {
    
    @Override
    public List<BankTransaction> fetchTransactions(BankAccount account) {
        log.info("Fetching transactions from demo bank API for account: {}", account.getAccountNumber());
        
        // Mock API call - simulate fetching transactions
        // In real implementation, this would call the actual bank API
        List<BankTransaction> transactions = new ArrayList<>();
        
        // Generate some mock transactions
        Random random = new Random();
        int count = random.nextInt(5) + 1; // 1-5 transactions
        
        for (int i = 0; i < count; i++) {
            BankTransaction transaction = new BankTransaction();
            transaction.setTransactionDate(LocalDate.now().minusDays(random.nextInt(7)));
            transaction.setValueDate(transaction.getTransactionDate());
            transaction.setDescription("Mock transaction " + (i + 1));
            transaction.setReference("REF" + System.currentTimeMillis() + i);
            transaction.setAmount(BigDecimal.valueOf(random.nextDouble() * 1000).setScale(2, java.math.RoundingMode.HALF_UP));
            transaction.setCurrency(account.getCurrency());
            transactions.add(transaction);
        }
        
        log.info("Fetched {} mock transactions", transactions.size());
        return transactions;
    }
}

