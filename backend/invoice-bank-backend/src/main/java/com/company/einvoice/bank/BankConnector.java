package com.company.einvoice.bank;

import java.util.List;

public interface BankConnector {
    List<BankTransaction> fetchTransactions(BankAccount account);
}

