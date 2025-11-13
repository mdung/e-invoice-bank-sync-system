CREATE TABLE invoices (
    id BIGSERIAL PRIMARY KEY,
    invoice_number VARCHAR(100) NOT NULL,
    series VARCHAR(50),
    issue_date DATE NOT NULL,
    due_date DATE NOT NULL,
    status VARCHAR(50) NOT NULL DEFAULT 'DRAFT',
    customer_id BIGINT NOT NULL REFERENCES customers(id) ON DELETE RESTRICT,
    tenant_id BIGINT NOT NULL REFERENCES tenants(id) ON DELETE CASCADE,
    currency VARCHAR(3) DEFAULT 'USD',
    total_amount DECIMAL(19,2) DEFAULT 0,
    tax_amount DECIMAL(19,2) DEFAULT 0,
    net_amount DECIMAL(19,2) DEFAULT 0,
    paid_amount DECIMAL(19,2) DEFAULT 0,
    payment_status VARCHAR(50) DEFAULT 'UNPAID',
    payment_method VARCHAR(50),
    bank_account_id BIGINT REFERENCES bank_accounts(id) ON DELETE SET NULL,
    cancellation_reason TEXT,
    pdf_path VARCHAR(500),
    xml_path VARCHAR(500),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_invoices_invoice_number ON invoices(invoice_number);
CREATE INDEX idx_invoices_customer_id ON invoices(customer_id);
CREATE INDEX idx_invoices_tenant_id ON invoices(tenant_id);
CREATE INDEX idx_invoices_status ON invoices(status);
CREATE INDEX idx_invoices_issue_date ON invoices(issue_date);
CREATE INDEX idx_invoices_due_date ON invoices(due_date);

