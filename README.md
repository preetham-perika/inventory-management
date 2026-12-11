# Multi-Vertical Inventory Management Platform

Full-stack inventory platform supporting **SIM & Telecom**, **School Stock**, **Banking**, **Construction**, and **General Retail** workspaces with JWT role-based authentication (`CUSTOMER` & `ADMIN`), PostgreSQL persistence, and a React + Vite frontend.

## Quick Start

| Part | Directory | Command | URL |
| --- | --- | --- | --- |
| **Backend** | `backend/inventory-service` | `mvn spring-boot:run` | `http://localhost:8790` |
| **Backend Tests** | `backend/inventory-service` | `mvn test` | H2 (`test` profile) |
| **Frontend** | `frontend` | `npm install && npm run dev` | `http://localhost:8791` |
| **Frontend Checks** | `frontend` | `npm run lint && npm test && npm run build` | ESLint/SonarJS + Vitest |

### Demo Accounts (Seeded on First Boot)
- **Admin Monitor**: `admin@inventory.local` / `Admin@123`
- **SIM Customer**: `sim@telecomhub.local` / `Customer@123`
- **School Customer**: `school@oakridge.local` / `Customer@123`
- **Banking Customer**: `bank@metrobank.local` / `Customer@123`
- **Construction Customer**: `build@apexbuild.local` / `Customer@123`

### Live Registration Email (SMTP)
Set `MAIL_ENABLED=true`, `MAIL_USERNAME`, and `MAIL_PASSWORD` (e.g. Gmail App Password or Mailtrap SMTP) before starting the backend to deliver real registration confirmation emails via `EmailNotificationService`.

> See **[PROJECT_GUIDE.md](PROJECT_GUIDE.md)** for the full folder-by-folder architecture flow, design rationale, and React-to-Spring-Boot full-stack interview guide.
