# GST Invoice Management

A small GST invoice web application for a shop owner. It allows the owner to create invoices, view invoice totals and balances, and record full or partial payments.

The application uses:

- React and Vite for the frontend
- Java 21 and Spring Boot for the backend
- MySQL for the database
- Maven for backend dependencies and tests

## Features

- Create invoices with:
  - Customer name
  - Customer state
  - Invoice date
  - One or more items
  - Description, quantity, unit price, and GST rate
- Automatically generate a unique invoice number
- View all invoices with:
  - Invoice number
  - Customer
  - Date
  - Total
  - Balance
  - Payment status
- Open invoice details to see:
  - Items
  - Taxable value
  - CGST, SGST, or IGST
  - Invoice total
  - Payment history
  - Remaining balance
- Record full or partial payments
- Reject zero, negative, and over-balance payments
- Calculate GST and totals on the server

## GST rules

- The shop is in Maharashtra.
- Allowed GST rates are 0%, 5%, 18%, and 40%.
- For Maharashtra customers:
  - CGST is charged at half the GST rate.
  - SGST is charged at half the GST rate.
- For customers in another state:
  - IGST is charged at the full GST rate.
- Tax is calculated separately for every item.
- Tax values are rounded to two decimal places using half-up rounding.
- Invoice total is the sum of taxable values and taxes.

## Prerequisites

Install:

- Git
- Java 21 JDK
- Node.js 20.19 or newer
- npm
- MySQL 8

Check the installation:

```powershell
git --version
java -version
node --version
npm --version
mysql --version
```

## Project structure

```text
Gst_Invoice_Management/
├── backend/       # Spring Boot application
├── frontend/      # React and Vite application
└── README.md
```

## Database setup

Start MySQL, then open the MySQL shell:

```powershell
mysql -u root -p
```

Create the database:

```sql
CREATE DATABASE gst_invoice_db
CHARACTER SET utf8mb4
COLLATE utf8mb4_unicode_ci;
```

The application uses a dedicated database name:

```text
gst_invoice_db
```

The MySQL tables are created or updated automatically through Hibernate using:

```properties
spring.jpa.hibernate.ddl-auto=update
```

## Environment configuration

The backend reads database credentials from environment variables:

```properties
DB_USERNAME
DB_PASSWORD
```

Use [backend/.env.example](/c:/Users/Abhijeet/Desktop/Gst_Invoice_Management/backend/.env.example) as a reference.

In PowerShell, set the credentials before starting the backend:

```powershell
$env:DB_USERNAME="root"
$env:DB_PASSWORD="replace-with-your-mysql-password"
```

Do not commit your real database password.

## Run the backend

Open a terminal:

```powershell
cd C:\Users\Abhijeet\Desktop\Gst_Invoice_Management\backend

$env:DB_USERNAME="root"
$env:DB_PASSWORD="replace-with-your-mysql-password"

.\mvnw.cmd spring-boot:run
```

The backend normally starts at:

```text
http://localhost:8080
```

The Vite frontend sends `/api` requests to this backend through the development proxy.

## Run the frontend

Open another terminal:

```powershell
cd C:\Users\Abhijeet\Desktop\Gst_Invoice_Management\frontend
npm install
npm run dev
```

The frontend normally starts at:

```text
http://localhost:5173
```

Open that address in a browser.

## Run tests

The backend tests require MySQL and the `gst_invoice_db` database.

Set the database variables in the same PowerShell terminal:

```powershell
cd C:\Users\Abhijeet\Desktop\Gst_Invoice_Management\backend

$env:DB_USERNAME="root"
$env:DB_PASSWORD="replace-with-your-mysql-password"

.\mvnw.cmd test
```

Run only the tax tests:

```powershell
.\mvnw.cmd "-Dtest=TaxServiceTest" test
```

Run only the payment tests:

```powershell
.\mvnw.cmd "-Dtest=PaymentTest" test
```

Run only the API integration tests:

```powershell
.\mvnw.cmd "-Dtest=InvoiceApiIntegrationTest" test
```

## Tax and payment example tests

The tests include the example from the assignment:

### Items

| Item | Quantity | Unit price | GST rate | Taxable value |
|---|---:|---:|---:|---:|
| Visiting cards | 3 | ₹249.50 | 18% | ₹748.50 |
| Paper bags | 10 | ₹42.00 | 5% | ₹420.00 |

### Maharashtra

Expected results:

- Taxable value: ₹1,168.50
- CGST: ₹77.87
- SGST: ₹77.87
- IGST: ₹0.00
- Invoice total: ₹1,324.24

### Karnataka

Expected results:

- Taxable value: ₹1,168.50
- CGST: ₹0.00
- SGST: ₹0.00
- IGST: ₹155.73
- Invoice total: ₹1,324.23

The ₹1,324.24 and ₹1,324.23 totals differ by one paisa because tax is calculated and rounded separately for each item.

The test suite also covers half-paisa rounding:

```text
67.365 rounds to 67.37
```

### Payment example

For the Maharashtra invoice:

1. Record ₹1,000.00.
   - Balance: ₹324.24
   - Status: Partially paid
2. Reject ₹324.25.
   - The payment is more than the balance.
3. Record ₹324.24.
   - Balance: ₹0.00
   - Status: Paid

Zero, negative, and over-balance payments are rejected.

## Frontend checks

From the frontend directory:

```powershell
npm run lint
npm run build
```

`npm run build` creates a production build in:

```text
frontend/dist
```

## API overview

| Method | Endpoint | Purpose |
|---|---|---|
| POST | `/api/invoices` | Create an invoice |
| GET | `/api/invoices` | Get all invoices |
| GET | `/api/invoices/{id}` | Get invoice details |
| POST | `/api/invoices/{id}/payments` | Record a payment |



## Security and configuration

- Do not commit database passwords or secret keys.
- Copy [backend/.env.example](/c:/Users/Abhijeet/Desktop/Gst_Invoice_Management/backend/.env.example) and replace example values locally.
- Keep generated folders such as `node_modules`, `dist`, and `target` out of Git.
- The repository contains no committed real database password.

## Unfinished items

- No login or sign-up is included because the assignment specifies one shop owner.
- The application uses the simplified GST rules from the assignment, not complete real-world GST law.
- No invoice PDF export is implemented; the browser print/save-as-PDF feature is available.
- API integration tests currently use the configured MySQL database and are rolled back after each test.
- No deployment configuration is included.

## Submission checklist

Before submitting:

- [ ] Backend starts successfully
- [ ] Frontend starts successfully
- [ ] MySQL database is configured
- [ ] README steps work on a new computer
- [ ] Backend tests pass
- [ ] Frontend lint and build pass
- [ ] Maharashtra and Karnataka examples are verified
- [ ] Payment example is verified
- [ ] `.env.example` is included
- [ ] No password or secret key is committed