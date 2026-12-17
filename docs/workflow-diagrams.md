# Workflow Diagrams - Transport Management System (TMS)

This document specifies key operational workflows, sequence diagrams, and state transitions for the **Transport Management System (TMS)**.

---

## 1. Multi-Tier Vehicle Request & Approval Workflow

This workflow details the end-to-end request lifecycle for transport requisitions by Students or Staff, including 3-level approval rules based on destination location (Inside vs. Outside Multan).

```mermaid
sequenceDiagram
    autonumber
    actor Requester as Requester (Student / Staff)
    participant System as TMS Mobile / Web System
    actor TO as Transport Officer (TO)
    actor CTC as Chairman Transport Comm. (CTC)
    actor VC as Vice Chancellor (VC)
    actor Driver as Allocated Driver

    Requester->>System: Submit Transport Request\n(Destination, Purpose, Dates, Outside Multan Flag)
    System-->>System: Create Request Record\nStatus = PENDING_TO
    System-->>TO: Send Notification (New Pending Request)

    alt TO Rejection
        TO->>System: Reject Request (Add Remarks)
        System-->>System: Update Status = REJECTED
        System-->>Requester: Notify Rejection
    else TO Approval
        TO->>System: Approve Request & Attach Remarks
        System-->>System: Update Status = PENDING_CTC
        System-->>CTC: Send Notification (Pending Level-2 Approval)
    end

    alt CTC Rejection
        CTC->>System: Reject Request (Add Remarks)
        System-->>System: Update Status = REJECTED
        System-->>Requester: Notify Rejection
    else CTC Approval (Trip is Inside Multan)
        CTC->>System: Approve Request (Assign Vehicle & Driver)
        alt Destination is Inside Multan
            System-->>System: Update Status = APPROVED
            System-->>Driver: Notify Duty Assignment
            System-->>Requester: Notify Approval & Issue Transport Pass
        else Destination is Outside Multan
            System-->>System: Update Status = PENDING_VC
            System-->>VC: Forward to Vice Chancellor
        end
    end

    opt Destination is Outside Multan (VC Approval Required)
        alt VC Rejection
            VC->>System: Reject Request (Add Remarks)
            System-->>System: Update Status = REJECTED
            System-->>Requester: Notify Rejection
        else VC Approval
            VC->>System: Final Approval
            System-->>System: Update Status = APPROVED
            System-->>Driver: Notify Duty Assignment
            System-->>Requester: Notify Approval & Issue Transport Pass
        end
    end
```

---

## 2. Vehicle Request State Machine

```mermaid
stateDiagram-v2
    [*] --> PENDING_TO : Requester Submits Request
    
    PENDING_TO --> REJECTED : TO Rejects (with Remarks)
    PENDING_TO --> PENDING_CTC : TO Approves

    PENDING_CTC --> REJECTED : CTC Rejects (with Remarks)
    PENDING_CTC --> APPROVED : CTC Approves (Inside Multan)
    PENDING_CTC --> PENDING_VC : CTC Approves (Outside Multan)

    PENDING_VC --> REJECTED : VC Rejects (with Remarks)
    PENDING_VC --> APPROVED : VC Approves (Outside Multan)

    APPROVED --> COMPLETED : Trip Execution Finished
    REJECTED --> [*]
    COMPLETED --> [*]
```

---

## 3. Vehicle Maintenance & Flagging Log Workflow

```mermaid
flowchart TD
    Start([Driver / Staff inspects Vehicle]) --> SelectVehicle[Select Vehicle from Fleet List]
    SelectVehicle --> LogType{Select Log Category}
    
    LogType -- Fuel Log --> InputFuel[Enter Gallons/Liters, Cost per Liter, Odometer]
    LogType -- Repair Log --> InputRepair[Enter Repair Details, Workshop Name, Total Cost]
    LogType -- Oil Log --> InputOil[Enter Oil Grade, Quantity, Change Interval]
    LogType -- Tyres Log --> InputTyres[Enter Position Front/Rear, Tyre Serial, Cost]
    LogType -- Battery Log --> InputBattery[Enter Voltage, Serial Number, Installation Date]

    InputFuel --> FlagCheck{Issue Detected / Flagged?}
    InputRepair --> FlagCheck
    InputOil --> FlagCheck
    InputTyres --> FlagCheck
    InputBattery --> FlagCheck

    FlagCheck -- Yes --> SetFlag[Set is_flagged = True & Add Urgent Remarks]
    FlagCheck -- No --> SaveLog[Save Log Record]
    
    SetFlag --> SaveLog
    SaveLog --> UpdateExpenditure[Update Vehicle Maintenance Expenditure]
    UpdateExpenditure --> NotifyTO[Send Maintenance Alert to Transport Officer]
    NotifyTO --> End([End Workflow])
```

---

## 4. Driver Scheduling & Overtime Tracking Workflow

```mermaid
flowchart LR
    subgraph SchedulePhase ["1. Schedule Creation"]
        A[Transport Officer] --> B[Select Driver & Vehicle]
        B --> C[Assign Route & Shift\nMorning / Evening]
        C --> D[Save Driver Schedule]
    end

    subgraph DutyExecution ["2. Duty Execution"]
        D --> E[Driver Receives Shift Alert]
        E --> F[Driver Completes Shift]
    end

    subgraph OvertimeTracking ["3. Overtime Recording"]
        F --> G{Worked Extra Hours?}
        G -- Yes --> H[Submit Overtime Claim\nHours, Rate, Reason]
        G -- No --> I[Mark Duty Completed]
        H --> J[TO Verification & Approval]
        J --> K[Log to Driver Payroll / Finance]
    end
```

---

## 5. Vehicle Pass Generation & Export Workflow

```mermaid
sequenceDiagram
    autonumber
    actor Admin as Transport Officer / Admin
    participant System as TMS Mobile / Web System
    participant PDFEngine as PdfReportHelper / CsvExportHelper
    participant Printer as Print / Storage Manager

    Admin->>System: Request Vehicle Pass (Select Vehicle ID)
    System->>System: Fetch Vehicle Specs, Registration & QR Code Data
    System->>PDFEngine: Generate PDF Vehicle Pass Layout
    PDFEngine-->>System: Return Compiled Pass Document

    alt Preview Mode
        System-->>Admin: Render Pass Preview on Screen
    else Print / Export Mode
        Admin->>System: Tap Print / Export Button
        alt Export Excel / CSV
            System->>PDFEngine: Format CSV Data Payload
            PDFEngine-->>Printer: Save to Device Downloads / Share
        else Export PDF
            System->>PDFEngine: Compile Vector PDF File
            PDFEngine-->>Printer: Trigger Android Print Document Adapter
        end
    end
```
