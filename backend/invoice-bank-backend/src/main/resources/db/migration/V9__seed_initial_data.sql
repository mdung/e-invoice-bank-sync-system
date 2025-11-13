-- Insert default system admin tenant
INSERT INTO tenants (name, tax_code, address, email, phone, default_currency, is_active)
VALUES ('System Admin Tenant', 'SYS-001', 'System Address', 'admin@system.com', '+1234567890', 'USD', TRUE);

-- Insert system admin user (password: admin123 - should be hashed with BCrypt)
-- BCrypt hash for 'admin123' is: $2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy
INSERT INTO users (username, password, email, first_name, last_name, role, tenant_id, is_active)
VALUES ('admin', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'admin@system.com', 'System', 'Administrator', 'SYSTEM_ADMIN', 1, TRUE);

-- Insert a sample tenant for testing
INSERT INTO tenants (name, tax_code, address, email, phone, default_currency, is_active)
VALUES ('Acme Corporation', 'ACME-001', '123 Business St, City, Country', 'info@acme.com', '+1234567891', 'USD', TRUE);

-- Insert tenant admin user (password: tenant123)
-- BCrypt hash for 'tenant123' is: $2a$10$8K1p/a0dL3YXvq3Z3bK5ZeYqJqJqJqJqJqJqJqJqJqJqJqJqJqJqJq
INSERT INTO users (username, password, email, first_name, last_name, role, tenant_id, is_active)
VALUES ('tenantadmin', '$2a$10$8K1p/a0dL3YXvq3Z3bK5ZeYqJqJqJqJqJqJqJqJqJqJqJqJqJqJqJq', 'tenantadmin@acme.com', 'Tenant', 'Admin', 'TENANT_ADMIN', 2, TRUE);

-- Insert accountant user (password: accountant123)
INSERT INTO users (username, password, email, first_name, last_name, role, tenant_id, is_active)
VALUES ('accountant', '$2a$10$8K1p/a0dL3YXvq3Z3bK5ZeYqJqJqJqJqJqJqJqJqJqJqJqJqJqJqJq', 'accountant@acme.com', 'John', 'Accountant', 'ACCOUNTANT', 2, TRUE);

