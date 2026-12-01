# RetailOS AI

**Design and Development of an AI-Powered Smart Point of Sale and Intelligent Retail Management System**

RetailOS AI is an Android-first Point of Sale (POS) and retail management application designed for retail stores and small-to-medium businesses (initially tailored for Pakistan using **PKR**). Built with **Java**, **XML**, **Material Design 3**, **MVVM**, **Room**, and **Google ML Kit**, it streamlines checkout, inventory control, purchases, expenses, reporting, offline resilience, and intelligent retail workflows.

---

## Core Features

### 1. Point of Sale (POS) & Checkout
- Fast product search by name, SKU, or barcode
- Live camera barcode & QR scanning via **Google ML Kit**
- Interactive cart with quantity adjustments, authorized discounts, tax calculation, and **PKR** totals
- Payment recording for **Cash**, **JazzCash** (manual reference & verification workflow), **Bank Transfer**, and configurable methods
- Atomic sale completion with automatic inventory deduction, invoice generation, sales history, and controlled refunds

### 2. Inventory & Product Management
- Complete product catalogue with categories, purchase/selling prices, reorder levels, and multi-barcode support
- Audited stock adjustments and complete stock movement history
- Low-stock alerts and inventory valuation tracking

### 3. Store & Business Operations
- **Home Dashboard:** Store summary, daily sales, order count, gross profit, low-stock alerts, recent transactions, and quick actions (`New Sale`, `Add Product`, `New Purchase`, `Reports`)
- **Purchases & Suppliers:** Supplier directory, purchase order creation, item receiving, and stock updates
- **Customers & Employees:** Customer purchase history, walk-in/guest checkout support, and role-based access (`Admin`, `Manager`, `Cashier`, `Inventory Staff`)
- **Expenses & Reports:** Expense tracking by category and date-range reports (`Today`, `Yesterday`, `Last 7 Days`, `Last 30 Days`, `Custom`) separating revenue, gross profit, and net profit

### 4. Offline-First Resilience
- Local persistence and caching with **Room**
- Queued offline operations with unique operation IDs for idempotent synchronization and duplicate prevention

### 5. Intelligent Retail & AI Capabilities
- **Barcode & Text Recognition (OCR):** Google ML Kit barcode scanning and supplier invoice text extraction with human review before stock updates
- **Smart Retail Insights:** Demand forecasting, restocking suggestions, dead-stock detection, anomaly alerts, and checkout product recommendations grounded in real store transaction history

---

## Tech Stack

| Layer | Technology |
| :--- | :--- |
| **Language** | Java (Java 11 compatibility) |
| **UI & Design** | XML Layouts, ViewBinding, Material Design 3 (Light Theme) |
| **Architecture** | MVVM, AndroidX Navigation (Single-Main-Shell + Feature Fragments) |
| **Local Storage** | Room Database |
| **Networking** | Retrofit 2, OkHttp 4, Gson |
| **On-Device ML** | Google ML Kit (Barcode Scanning & Text Recognition) |
| **Security** | Android Keystore / EncryptedSharedPreferences |
| **Build System** | Gradle Groovy DSL (AGP 9.4.1, Gradle 9.6.0, Min SDK 24, Target SDK 37) |

---

## Project Structure

```text
RetailOS-AI/
├── android/                         # Main Android application (Java + XML)
│   ├── app/
│   │   ├── src/main/
│   │   │   ├── java/com/example/retailosai/
│   │   │   │   ├── core/            # Network, security, permissions, utilities
│   │   │   │   ├── data/            # Room database, DAOs, entities, API DTOs, repositories
│   │   │   │   ├── domain/          # Domain models & use cases
│   │   │   │   └── features/        # Auth, Home, POS, Stock, Purchases, Reports, AI, Settings
│   │   │   ├── res/                 # XML layouts, Material 3 themes, colors, menus, navigation
│   │   │   └── AndroidManifest.xml
│   │   └── build.gradle
│   └── gradle/libs.versions.toml
├── database/                        # MySQL schema & migration scripts (retailos_ai)
├── backend/                         # Spring Boot REST API scaffolding
├── ai-service/                      # Python FastAPI AI service scaffolding
└── docs/                            # Project audit, architecture, security & task docs