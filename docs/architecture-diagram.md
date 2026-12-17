# System Architecture Diagram - Transport Management System (TMS)

This document describes the high-level system architecture, client-server relationships, component layers, and security infrastructure for the **Transport Management System (TMS)** at Bahauddin Zakariya University (BZU).

---

## 1. High-Level System Architecture Overview

The system architecture follows a modern 3-Tier Enterprise Architecture, supporting a local SQLite database (`TmsDbHelper`), optional sync with Firebase Realtime Database (`FirebaseSyncManager`), and reference backend SQL artifacts.

```mermaid
flowchart LR
    subgraph AndroidApp["Android Studio App (Java + XML)"]
        UI["Activities & Adapters\n(Auth, Dashboard, Fleet, Drivers, Routes,\nLogs, Sales, Requests, Inventory, Budgets, Reports)"]
        Export["PdfReportHelper & CsvExportHelper\n(Vehicle Pass, Route Sheet, Logs, Reports)"]
        SQLite["TmsDbHelper (SQLite Local DB)"]
        Sync["FirebaseSyncManager"]
    end

    subgraph Cloud["Firebase Realtime Database (Optional Sync)"]
        FB[("TMS Cloud Nodes\n(vehicles, logs, requests, budgets...)")]
    end

    subgraph ServerArtifacts["Reference SQL Artifacts"]
        SQL["backend/schema.sql & seed.sql"]
    end

    UI <--> SQLite
    UI --> Export
    SQLite <--> Sync
    Sync <--> FB
    SQL -. "Schema Reference" .-> SQLite
```

---

## 2. Comprehensive 3-Tier Architecture

```mermaid
flowchart TB
    subgraph ClientLayer ["📱 Frontend Layer (Android Client)"]
        UIComp["Android UI Components\n(Activities & Fragments)\ncom.example.tms.ui.*"]
        NetworkComp["Network / Data Access Layer\n(ApiClient, AuthInterceptor, Repositories)\ncom.example.tms.network.*"]
        UtilsComp["Utility Helpers\n(PdfReportHelper, CsvExportHelper)\ncom.example.tms.util.*"]
        UIComp --> NetworkComp
        UIComp --> UtilsComp
    end

    subgraph SecurityMiddleware ["🔒 Security & Authentication Middleware"]
        JWT["JWT Token / Firebase Auth Verification"]
        RBAC["Role-Based Access Control (RBAC)\n[ADMIN | TO | CTC | VC | DRIVER | REQUESTER]"]
        JWT --> RBAC
    end

    subgraph BackendLayer ["⚙️ Backend Layer (Independent Microservice / API Engine)"]
        Routes["API Routes & Router Engine\n(/auth, /vehicles, /drivers, /routes, /logs, /requests, /inventory, /budgets, /reports)"]
        Controllers["Controllers Layer\n(HTTP Request & Response Handlers)"]
        Services["Services Layer\n(Approval Workflow, Fuel Calc, Budget Logic)"]
        Repos["Repository Access Layer\n(Data Abstraction & Query Execution)"]
        
        Routes --> Controllers
        Controllers --> Services
        Services --> Repos
    end

    subgraph DatabaseLayer ["🗄️ Database & Cloud Storage Layer"]
        SQLDB[("Relational SQL DB / PostgreSQL / MySQL\n(schema.sql & seed.sql)")]
        Firestore[("Firebase Cloud Firestore / Realtime DB")]
        CloudStorage[("Cloud File Storage\n(Vehicle Passes, PDF Reports)")]
    end

    NetworkComp -- "HTTPS / REST API Requests" --> Routes
    NetworkComp -- "Firebase SDK Sync" --> Firestore
    Routes --> SecurityMiddleware
    SecurityMiddleware --> Controllers
    Repos --> SQLDB
    Repos --> Firestore
    Services --> CloudStorage
```

---

## 3. Frontend Android Architecture (`frontend-android`)

The Android application is organized into clear architectural layers following clean MVVM / Repository patterns:

```mermaid
graph TD
    subgraph PresentationLayer ["UI / Presentation Package (com.example.tms.ui)"]
        AuthUI["auth/\n(Login, ForgotPassword, ChangePassword)"]
        DashUI["dashboard/\n(DashboardActivity)"]
        FleetUI["fleet/\n(Vehicle, VehicleDetail, VehiclePass, VehicleSales)"]
        WorkforceUI["workforce/\n(DriverScheduleActivity, Overtime)"]
        RoutingUI["routing/\n(RouteStopsActivity, Assignment)"]
        MaintUI["maintenance/\n(VehicleLogsActivity, InventoryActivity)"]
        FinanceUI["finance/\n(BudgetExpenditureActivity)"]
        ReqUI["requests/\n(VehicleRequestsActivity - TO/CTC/VC Views)"]
        ReportUI["reports/\n(VehicleReportActivity, ReportsActivity)"]
    end

    subgraph DataAdapters ["Adapters & Models"]
        Adapters["adapter/\n(VehicleAdapter, DriverAdapter, LogAdapter, RequestAdapter)"]
        Models["model/\n(User, Vehicle, Driver, Route, VehicleLog, VehicleRequest, InventoryItem)"]
    end

    subgraph NetworkDataLayer ["Network & Data Layer (com.example.tms.network)"]
        ApiClient["ApiClient / Retrofit Client"]
        AuthInterceptor["AuthInterceptor (Header & Token Manager)"]
        Repositories["Repository Classes\n(VehicleRepository, RequestRepository, LogRepository)"]
        LocalDB["TmsDbHelper (SQLite Local DB)"]
        SyncManager["FirebaseSyncManager"]
    end

    subgraph UtilityHelpers ["Utilities (com.example.tms.util)"]
        PDF["PdfReportHelper"]
        CSV["CsvExportHelper"]
    end

    PresentationLayer --> DataAdapters
    PresentationLayer --> NetworkDataLayer
    PresentationLayer --> UtilityHelpers
    NetworkDataLayer --> ApiClient
    ApiClient --> AuthInterceptor
    NetworkDataLayer --> LocalDB
    LocalDB <--> SyncManager
```

---

## 4. Independent Backend Service Architecture (`backend`)

```mermaid
graph LR
    subgraph Routes ["API Routes (/src/routes)"]
        rAuth["auth.routes.js"]
        rVehicles["vehicles.routes.js"]
        rDrivers["drivers.routes.js"]
        rRoutes["routes.routes.js"]
        rLogs["logs.routes.js"]
        rRequests["requests.routes.js"]
        rInventory["inventory.routes.js"]
        rBudgets["budgets.routes.js"]
        rReports["reports.routes.js"]
    end

    subgraph Middleware ["Middleware (/src/middleware)"]
        mAuth["authMiddleware.js\n(Token Validation)"]
        mRole["roleMiddleware.js\n(Role Verification)"]
    end

    subgraph Controllers ["Controllers (/src/controllers)"]
        cAuth["authController.js"]
        cVehicles["vehicleController.js"]
        cRequests["requestController.js"]
        cLogs["logController.js"]
    end

    subgraph Services ["Business Services (/src/services)"]
        sWorkflow["approvalWorkflowService.js\n(TO -> CTC -> VC Rules)"]
        sBudget["budgetCalculatorService.js"]
        sFuel["fuelConsumptionService.js"]
    end

    subgraph Repositories ["Repositories (/src/repositories)"]
        repoSQL["sqlRepository.js"]
        repoFirebase["firebaseRepository.js"]
    end

    Routes --> Middleware
    Middleware --> Controllers
    Controllers --> Services
    Services --> Repositories
```

---

## 5. Role-Based Access Control (RBAC) Matrix

| User Role | Dashboard Access | Fleet Management | Workforce / Drivers | Maintenance Logs | Request Approvals | Finance & Inventory | Reports |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| **System Admin** | Full | Full CRUD | Full CRUD | Full CRUD | System Override | Full CRUD | Full Export |
| **Transport Officer (TO)** | Operational | Add/Edit/View | View / Schedule | Log Maintenance | Level-1 Approval | View / Add Logs | View / Export |
| **Chairman Transport Comm. (CTC)** | Executive | View | View | View | Level-2 Approval | Budget Review | Executive PDF |
| **Vice Chancellor (VC)** | High-Level | View | View | View | Level-3 (Outside Trips) | View | Summary |
| **Driver / Staff** | Duty View | Assigned Vehicle | Self Schedule | Log Fuel/Oil/Repair | View Assigned Requests | - | - |
| **Requester (Student/Staff)** | Request Portal | - | - | - | Create / Track Request | - | View Own Passes |
