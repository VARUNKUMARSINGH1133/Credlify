#  Credlify – Smart Ledger & Finance Manager

Credlify is a **Spring Boot + ReactJS** application that empowers **small business owners** and **shopkeepers** to manage customer ledgers, track credits/debits, monitor cash flow, send payment reminders, and generate financial analytics.

It’s designed to **replace traditional paper-based ledger books** with a **secure, multi-user, and easy-to-use** digital system.

---

##  Features

### User, Staff & Authentication Management

* Secure user registration/login with **hashed passwords**.
* Email/phone verification flows.
* Multiple roles: **Owner**, **Staff**, **Admin**.
* Staff invitations, role assignments, access revocation.
* Profile management with business details.

### Customer & Ledger Management

* CRUD for customer accounts (contact info, notes, relationship type).
* Add, edit, delete credit/debit entries.
* Upload bill images for ledger entries.
* Business rules enforced:

  * No negative balances
  * Validate transaction amounts
  * Maintain audit logs for financial transparency

### Transactions, Payments & Reminders

* Record full/partial payments.
* Track balances: **Pending, Paid, Overdue, Disputed**.
* Automated scheduled reminders (SMS/Email – test mode).
* Export transaction history as **PDF/CSV**.

###  Analytics & Dashboards

* Cash flow overview
* Outstanding balances summary
* Overdue reminders & dispute alerts
* Staff activity logs

---

## 🛠 Tech Stack

**Backend:** Spring Boot (Java 17+)
**Frontend:** ReactJS (Vite or CRA)
**Database:** PostgreSQL / MySQL
**Authentication:** JWT + Role-Based Access Control (RBAC)
**UI Framework:** Tailwind CSS / Material UI
**Others:**

* Logging middleware
* PDF/CSV export utilities
* Git for version control

---

##  Project Structure

```
credlify/
│── backend/                # Spring Boot backend
│   ├── src/main/java/...   # API, services, entities
│   ├── src/test/java/...   # Unit tests
│   ├── resources/          # Application configs
│   └── pom.xml             # Maven dependencies
│
│── frontend/               # ReactJS frontend
│   ├── src/                # Components, pages, utils
│   ├── public/             # Static files
│   ├── package.json        # Dependencies
│   └── vite.config.js      # Build config
│
│── docs/                   # Documentation
│   └── system-design.md
│
└── README.md
```

---

##  Installation & Setup

###  Backend (Spring Boot)

```bash
cd back-end

spring.datasource.url=jdbc:postgresql://localhost:5432/credlify
spring.datasource.username=your_user
spring.datasource.password=your_password

mvn spring-boot:run
```

###  Frontend (ReactJS)

```bash
# Navigate to frontend folder
cd frontend

# Install dependencies
npm install

# Run frontend
npm run dev
```

---

##  Milestones

### 🔹 Backend

*  Project setup with Spring Boot + DB migrations
*  Authentication & Role-based access control
*  Customer & Ledger CRUD operations
*  Transactions & reminder scheduling
*  Exporting PDF/CSV reports

### 🔹 Frontend

* Login/Registration UI with verification
* Dashboard with metrics & notifications
* Customer & ledger management UI
* Payment recording & reminder setup
* Notification center + secure role-based views

---

##  Unit Testing

* **Backend**:

  * User registration, login, and role assignment
  * Customer CRUD, ledger operations, and validation rules
  * Payment recording & reminder scheduling

* **Frontend**:

  * UI form validation
  * API integration testing
  * Role-based navigation & access

---

##  Target Users

*  Small business owners
*  Shopkeepers
*  Staff members with delegated roles

---

## Security

* Password hashing & JWT authentication
* Role-based access control (RBAC)
* Audit logs for every ledger change
* Masked sensitive information (e.g., phone numbers)

---

## License

This project is developed for educational purposes. You may adapt and extend it for your own use.

---
Proudly built with **Spring Boot + ReactJS** for modern small business management.
---
