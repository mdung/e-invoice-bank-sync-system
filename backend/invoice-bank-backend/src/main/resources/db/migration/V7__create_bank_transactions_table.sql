CREATE TABLE bank_transactions (
    id BIGSERIAL PRIMARY KEY,
    bank_account_id BIGINT NOT NULL REFERENCES bank_accounts(id) ON DELETE CASCADE,
    transaction_date DATE NOT NULL,
    value_date DATE,
    description TEXT,
    reference VARCHAR(255),
    amount DECIMAL(19,2) NOT NULL,
    balance_after DECIMAL(19,2),
    currency VARCHAR(3) DEFAULT 'USD',
    status VARCHAR(50) NOT NULL DEFAULT 'NEW',
    matched_invoice_id BIGINT REFERENCES invoices(id) ON DELETE SET NULL,
    match_confidence DECIMAL(5,2),
    match_reason VARCHAR(255),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_bank_transactions_bank_account_id ON bank_transactions(bank_account_id);
CREATE INDEX idx_bank_transactions_status ON bank_transactions(status);
CREATE INDEX idx_bank_transactions_transaction_date ON bank_transactions(transaction_date);
CREATE INDEX idx_bank_transactions_matched_invoice_id ON bank_transactions(matched_invoice_id);
CREATE INDEX idx_bank_transactions_amount ON bank_transactions(amount);

