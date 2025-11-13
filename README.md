# Electronic Invoice Management + Bank Synchronization System

A comprehensive full-stack web application for managing electronic invoices and synchronizing bank transactions with automatic reconciliation capabilities.

## 🏗️ Architecture

- **Backend**: Spring Boot 3.2.0 with Java 17
- **Frontend**: React 18 with Vite, Material-UI
- **Database**: PostgreSQL 15
- **Authentication**: JWT-based with role-based access control
- **Multi-tenancy**: Tenant isolation at the application level

## 📁 Project Structure

```
e-invoice-bank-sync-system/
├── backend/
│   └── invoice-bank-backend/          # Spring Boot application
│       ├── src/main/java/com/company/einvoice/
│       │   ├── config/                # Configuration classes
│       │   ├── security/              # JWT & authentication
│       │   ├── tenant/                # Tenant management
│       │   ├── user/                  # User management
│       │   ├── customer/              # Customer CRUD
│       │   ├── invoice/               # Invoice management
│       │   ├── bank/                  # Bank accounts & transactions
│       │   ├── reconciliation/        # Auto & manual matching
│       │   ├── reporting/             # Reports & analytics
│       │   └── audit/                 # Audit logging
│       └── src/main/resources/
│           ├── application.yml
│           └── db/migration/          # Flyway migrations
├── frontend/
│   └── invoice-bank-frontend/         # React application
│       └── src/
│           ├── api/                   # API client
│           ├── contexts/              # React contexts
│           ├── layouts/               # Layout components
│           └── pages/                 # Page components
└── docker/
    └── docker-compose.yml             # Docker setup
```

## 🚀 Quick Start

### Prerequisites

- Java 17 or higher
- Node.js 18 or higher
- PostgreSQL 15 (or use Docker)
- Maven 3.9+

### Option 1: Docker Compose (Recommended)

1. **Start all services:**
   ```bash
   cd docker
   docker-compose up -d
   ```

2. **Access the application:**
   - Frontend: http://localhost:3000
   - Backend API: http://localhost:8080/api
   - Swagger UI: http://localhost:8080/api/swagger-ui.html

### Option 2: Manual Setup

#### Backend Setup

1. **Create PostgreSQL database:**
   ```sql
   CREATE DATABASE invoice_bank_db;
   ```

2. **Update `application.yml`** with your database credentials if needed.

3. **Run the backend:**
   ```bash
   cd backend/invoice-bank-backend
   mvn spring-boot:run
   ```

   The backend will start on http://localhost:8080

#### Frontend Setup

1. **Install dependencies:**
   ```bash
   cd frontend/invoice-bank-frontend
   npm install
   ```

2. **Start development server:**
   ```bash
   npm run dev
   ```

   The frontend will start on http://localhost:3000

## 🔐 Default Credentials

The system comes with seeded data:

### System Admin
- **Username**: `admin`
- **Password**: `admin123`
- **Role**: SYSTEM_ADMIN
- **Tenant**: System Admin Tenant

### Tenant Admin
- **Username**: `tenantadmin`
- **Password**: `tenant123`
- **Role**: TENANT_ADMIN
- **Tenant**: Acme Corporation

### Accountant
- **Username**: `accountant`
- **Password**: `accountant123`
- **Role**: ACCOUNTANT
- **Tenant**: Acme Corporation

## 📋 Features

### 1. Multi-Tenant Management
- Each tenant (company) has isolated data
- Tenant context automatically set from JWT token
- System Admin can manage all tenants

### 2. User Management
- Role-based access control (SYSTEM_ADMIN, TENANT_ADMIN, ACCOUNTANT, AUDITOR)
- JWT authentication with refresh tokens
- User activity tracking

### 3. Invoice Management
- Create, edit, approve, send, and cancel invoices
- Invoice line items with automatic tax calculation
- Invoice status workflow: DRAFT → APPROVED → SENT → PAID
- PDF/XML generation (mock implementation)
- Payment status tracking

### 4. Customer Management
- CRUD operations for customers
- Search and filter capabilities
- Link customers to invoices

### 5. Bank Integration
- **Manual File Upload**: Import transactions from CSV/Excel files
- **API Integration**: Mock bank API connector (extensible for real implementations)
- **Scheduled Sync**: Automatic sync every 15 minutes for API-enabled accounts
- Bank account configuration with credentials

### 6. Reconciliation
- **Automatic Matching**: 
  - Exact amount match
  - Reference number matching
  - Date proximity matching
  - Confidence scoring
- **Manual Matching**: User can manually link transactions to invoices
- **Ignore Transactions**: Mark transactions as ignored
- Automatic invoice payment status updates

### 7. Reporting & Analytics
- Dashboard with key metrics
- Invoice statistics (monthly totals, unpaid invoices)
- Reconciliation rate
- Overdue invoices report
- Cashflow tracking

### 8. Audit Logging
- Track all user actions
- Entity change history
- Login attempts
- Searchable audit logs

## 🔌 API Endpoints

### Authentication
- `POST /api/auth/login` - Login and get JWT token
- `GET /api/auth/me` - Get current user info

### Customers
- `GET /api/customers` - List customers (with search)
- `POST /api/customers` - Create customer
- `GET /api/customers/{id}` - Get customer
- `PUT /api/customers/{id}` - Update customer
- `DELETE /api/customers/{id}` - Delete customer

### Invoices
- `GET /api/invoices` - List invoices (with filters)
- `POST /api/invoices` - Create invoice
- `GET /api/invoices/{id}` - Get invoice details
- `POST /api/invoices/{id}/approve` - Approve invoice
- `POST /api/invoices/{id}/send` - Send invoice
- `POST /api/invoices/{id}/cancel` - Cancel invoice

### Bank Accounts
- `GET /api/bank-accounts` - List bank accounts
- `POST /api/bank-accounts` - Create bank account
- `PUT /api/bank-accounts/{id}` - Update bank account
- `DELETE /api/bank-accounts/{id}` - Delete bank account

### Bank Transactions
- `GET /api/bank-transactions` - List transactions (with filters)
- `POST /api/bank-transactions/upload` - Upload CSV file
- `POST /api/bank-transactions/sync` - Sync from API
- `GET /api/bank-transactions/unmatched` - Get unmatched transactions

### Reconciliation
- `POST /api/reconciliation/auto-match` - Run automatic matching
- `POST /api/reconciliation/manual-match` - Manually match transaction to invoice
- `POST /api/reconciliation/ignore` - Ignore transaction

### Reports
- `GET /api/reports/dashboard` - Get dashboard statistics
- `GET /api/reports/overdue` - Get overdue invoices

### Audit
- `GET /api/audit` - Get audit logs (with filters)

## 🧪 Example Reconciliation Scenario

1. **Create an Invoice:**
   - Create a customer
   - Create an invoice for $1,000 with due date in 7 days
   - Approve and send the invoice

2. **Import Bank Transaction:**
   - Configure a bank account
   - Upload a CSV file with a transaction:
     ```
     2024-01-15,2024-01-15,Payment for invoice,INV-001,1000.00,5000.00
     ```
   - Or trigger API sync (mock will generate random transactions)

3. **Reconcile:**
   - Go to Reconciliation page
   - Click "Auto Match" - system will match transaction to invoice
   - Invoice payment status updates to PAID automatically

## 🏦 Bank Sync Simulation

The system includes a `DemoBankConnector` that simulates bank API calls:

- Generates 1-5 mock transactions per sync
- Random amounts and dates
- Can be extended to connect to real bank APIs by implementing the `BankConnector` interface

To add a real bank integration:
1. Create a new class implementing `BankConnector`
2. Implement `fetchTransactions(BankAccount account)` method
3. Register it as a Spring bean

## 🛠️ Development

### Running Tests
```bash
cd backend/invoice-bank-backend
mvn test
```

### Database Migrations
Flyway automatically runs migrations on startup. To add a new migration:
1. Create a file `V{version}__{description}.sql` in `src/main/resources/db/migration/`
2. Follow Flyway naming convention

### Building for Production

**Backend:**
```bash
cd backend/invoice-bank-backend
mvn clean package
java -jar target/invoice-bank-backend-1.0.0.jar
```

**Frontend:**
```bash
cd frontend/invoice-bank-frontend
npm run build
# Serve the dist/ folder with a web server
```

## 📝 Configuration

### Backend Configuration (`application.yml`)

Key settings:
- Database connection
- JWT secret (change in production!)
- JWT expiration times
- File upload limits

### Frontend Configuration

API base URL is configured in `vite.config.js` proxy settings.

## 🔒 Security Notes

- **JWT Secret**: Change the default JWT secret in production
- **Password Hashing**: Uses BCrypt (default cost factor 10)
- **CORS**: Configured for localhost:3000 and localhost:5173
- **HTTPS**: Use HTTPS in production
- **Database Credentials**: Never commit real credentials

## 📊 Database Schema

Key tables:
- `tenants` - Company/tenant information
- `users` - User accounts with roles
- `customers` - Customer information
- `invoices` - Invoice headers
- `invoice_lines` - Invoice line items
- `bank_accounts` - Bank account configurations
- `bank_transactions` - Imported bank transactions
- `audit_logs` - Audit trail

See Flyway migrations in `backend/invoice-bank-backend/src/main/resources/db/migration/` for full schema.

## 🐛 Troubleshooting

### Backend won't start
- Check PostgreSQL is running
- Verify database credentials in `application.yml`
- Check port 8080 is not in use

### Frontend can't connect to backend
- Verify backend is running on port 8080
- Check CORS configuration
- Verify proxy settings in `vite.config.js`

### Database connection errors
- Ensure PostgreSQL is running
- Check database exists: `invoice_bank_db`
- Verify user has proper permissions

## 📚 Additional Documentation

- API Documentation: http://localhost:8080/api/swagger-ui.html (when backend is running)
- Spring Boot Docs: https://spring.io/projects/spring-boot
- React Docs: https://react.dev
- Material-UI Docs: https://mui.com

## 🤝 Contributing

This is a complete solution. To extend:

1. **Add new bank connectors**: Implement `BankConnector` interface
2. **Add new reports**: Extend `ReportingService` and add endpoints
3. **Customize UI**: Modify React components in `frontend/invoice-bank-frontend/src/pages/`
4. **Add features**: Follow existing patterns in service and controller layers

## 📄 License

This is a demonstration project. Use as needed for learning and development purposes.

## 🎯 Next Steps

1. **Production Deployment**:
   - Set up proper environment variables
   - Configure HTTPS
   - Set up production database
   - Configure proper logging

2. **Enhancements**:
   - Real bank API integrations
   - Email notifications
   - PDF template customization
   - Advanced reporting with charts
   - Export to Excel
   - Multi-currency support
   - Invoice numbering rules

3. **Testing**:
   - Add unit tests for services
   - Add integration tests
   - Add frontend component tests

---

**Built with ❤️ using Spring Boot and React**

