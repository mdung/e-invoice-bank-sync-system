CREATE TABLE invoice_lines (
    id BIGSERIAL PRIMARY KEY,
    invoice_id BIGINT NOT NULL REFERENCES invoices(id) ON DELETE CASCADE,
    description TEXT NOT NULL,
    quantity DECIMAL(19,2) DEFAULT 1,
    unit_price DECIMAL(19,2) DEFAULT 0,
    tax_rate DECIMAL(5,2) DEFAULT 0,
    line_amount DECIMAL(19,2) DEFAULT 0,
    tax_amount DECIMAL(19,2) DEFAULT 0,
    total_line_amount DECIMAL(19,2) DEFAULT 0,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_invoice_lines_invoice_id ON invoice_lines(invoice_id);

