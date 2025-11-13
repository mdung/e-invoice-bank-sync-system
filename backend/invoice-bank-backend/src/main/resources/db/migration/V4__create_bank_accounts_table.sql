CREATE TABLE bank_accounts (
    id BIGSERIAL PRIMARY KEY,
    bank_name VARCHAR(255) NOT NULL,
    account_number VARCHAR(100) NOT NULL,
    iban VARCHAR(50),
    currency VARCHAR(3) DEFAULT 'USD',
    integration_type VARCHAR(50) NOT NULL DEFAULT 'MANUAL_FILE_UPLOAD',
    api_url VARCHAR(500),
    client_id VARCHAR(255),
    client_secret VARCHAR(255),
    api_key VARCHAR(255),
    tenant_id BIGINT NOT NULL REFERENCES tenants(id) ON DELETE CASCADE,
    is_active BOOLEAN DEFAULT TRUE,
    last_sync_at TIMESTAMP,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_bank_accounts_tenant_id ON bank_accounts(tenant_id);
CREATE INDEX idx_bank_accounts_account_number ON bank_accounts(account_number);

