# 🏛️ NammaRasteReporter - Authority Integration Flowchart

## 🎯 Enhanced App Overview
**NammaRasteReporter** now bridges the gap between citizens and local maintenance authorities, creating a complete ecosystem for infrastructure reporting and resolution.

## 🔄 Complete Authority Integration Flow

```mermaid
graph TD
    A[🚀 App Launch] --> B{👤 User Profile Exists?}
    B -->|❌ No| C[📝 Login Screen]
    B -->|✅ Yes| D[🏠 Dashboard Screen]
    
    C --> E[⌨️ Enter Name & Phone]
    E --> F[💾 Save Profile to Room DB]
    F --> D
    
    D --> G[📋 Report Creation Flow]
    D --> H[🔍 Ticket Tracking Flow]
    D --> I[🏛️ Authority Dashboard]
    D --> J[📊 Recent Reports Display]
    
    G --> K[🎯 Select Issue Type]
    K --> L[⚠️ Set Severity & Priority]
    L --> M[📸 Capture Photo]
    M --> N[📍 Get GPS Location]
    N --> O[✅ Submit Report]
    
    O --> P[🎫 Generate Unique Ticket ID]
    P --> Q[💾 Save to Database]
    Q --> R[📧 Notify Authorities]
    R --> S[✅ Show Confirmation]
    
    I --> T[🏛️ Authority Login]
    T --> U[📊 Pending Reports Dashboard]
    U --> V[📋 Review Report Details]
    V --> W[🎯 Assign to Department]
    W --> X[📧 Notify Assigned Authority]
    X --> Y[⚡ Update Status]
    
    Y --> Z[🔧 Work In Progress]
    Z --> AA[📸 Upload Progress Photos]
    AA --> BB[✅ Mark Resolved]
    BB --> CC[📧 Notify Citizen]
    
    V --> DD[🚨 Escalate if Needed]
    DD --> EE[📈 Increase Priority]
    EE --> FF[📧 Notify Higher Authority]
    
    S --> GG[📱 Citizen Notifications]
    GG --> HH[🔍 Track Status]
    HH --> II[📝 Provide Feedback]
    II --> JJ[📧 Send to Authority]
    JJ --> KK[🔄 Update Report Status]
    
    style A fill:#e1f5fe,stroke:#01579b,stroke-width:3px
    style D fill:#e8f5e8,stroke:#2e7d32,stroke-width:3px
    style I fill:#fff3e0,stroke:#ef6c00,stroke-width:3px
    style O fill:#f3e5f5,stroke:#7b1fa2,stroke-width:3px
    style Q fill:#e8f5e8,stroke:#2e7d32,stroke-width:3px
    style BB fill:#e0f2f1,stroke:#00695c,stroke-width:3px
```

## 🏗️ Enhanced Architecture with Authority Integration

```mermaid
graph TB
    subgraph "🎨 Presentation Layer"
        UI[MainActivity/Jetpack Compose]
        VM[MainViewModel]
        AVM[AuthorityViewModel]
    end
    
    subgraph "⚙️ Business Layer"
        REPO[ReportRepository]
        AUTH_REPO[AuthorityRepository]
        SHARE[ReportSharingService]
        NOTIFY[NotificationService]
    end
    
    subgraph "💾 Data Layer"
        DAO[ReportDao]
        DB[Room Database]
    end
    
    subgraph "🌐 External Services"
        CAM[Camera API]
        GPS[Location Services]
        EMAIL[Email Service]
        SMS[SMS Service]
        PUSH[Push Notifications]
    end
    
    subgraph "🏛️ Authority Systems"
        AUTH[Authority Contacts]
        NOTIFY_AUTH[Authority Notifications]
        ESCALATE[Escalation System]
    end
    
    UI --> VM
    UI --> AVM
    VM --> REPO
    AVM --> AUTH_REPO
    REPO --> DAO
    AUTH_REPO --> DAO
    DAO --> DB
    
    REPO --> SHARE
    AUTH_REPO --> NOTIFY
    SHARE --> EMAIL
    SHARE --> SMS
    NOTIFY --> PUSH
    
    AUTH_REPO --> AUTH
    AUTH_REPO --> NOTIFY_AUTH
    AUTH_REPO --> ESCALATE
    
    UI --> CAM
    UI --> GPS
    
    style UI fill:#e3f2fd,stroke:#1976d2
    style VM fill:#e3f2fd,stroke:#1976d2
    style AVM fill:#fff3e0,stroke:#ef6c00
    style REPO fill:#f1f8e9,stroke:#689f38
    style AUTH_REPO fill:#fff3e0,stroke:#ef6c00
    style DAO fill:#f1f8e9,stroke:#689f38
    style DB fill:#f1f8e9,stroke:#689f38
```

## 📊 Authority Workflow Sequence

```mermaid
sequenceDiagram
    participant Citizen as 👤 Citizen
    participant App as 📱 App
    participant System as 🖥️ System
    participant Authority as 🏛️ Authority
    participant Manager as 👷 Manager
    
    Citizen->>App: Submit Report
    App->>System: Create Report
    System->>System: Generate Ticket ID
    System->>System: Save to Database
    System->>Authority: Notify New Report
    Authority->>Manager: Assign Report
    Manager->>Manager: Review Report
    Manager->>System: Update Status
    System->>App: Status Update
    App->>Citizen: Notification
    
    Manager->>Manager: Start Work
    Manager->>System: Status: In Progress
    System->>App: Status Update
    App->>Citizen: Work Started Notification
    
    Manager->>Manager: Complete Work
    Manager->>System: Status: Resolved
    System->>App: Status Update
    App->>Citizen: Resolution Notification
    
    Citizen->>App: Provide Feedback
    App->>System: Add Feedback
    System->>Authority: Notify Feedback
    Authority->>Manager: Review Feedback
    
    Note over System: If not resolved within SLA
    System->>Authority: Auto-escalate
    Authority->>Manager: Escalate Report
```

## 🗄️ Enhanced Database Schema

```mermaid
erDiagram
    USER_PROFILES {
        int id PK "🔑"
        string name "👤 User Name"
        string phone "📞 Phone Number"
    }
    
    INFRASTRUCTURE_REPORTS {
        string ticketId PK "🎫"
        string issueType "🎯 Issue Type"
        string severity "⚠️ Severity"
        string priority "📊 Priority"
        double latitude "📍 Latitude"
        double longitude "📍 Longitude"
        long timestampMillis "⏰ Timestamp"
        string imageUri "📸 Image Path"
        string status "📊 Status"
        string reporterName "👤 Reporter"
        string reporterPhone "📞 Contact"
        string assignedAuthority "🏛️ Authority"
        long authorityAssignedAt "📅 Assigned Date"
        long estimatedResolutionDate "📅 Est. Resolution"
        long actualResolutionDate "📅 Actual Resolution"
        string authorityNotes "📝 Authority Notes"
        string citizenFeedback "💬 Citizen Feedback"
        int escalationLevel "📈 Escalation Level"
    }
    
    AUTHORITY_CONTACTS {
        int id PK "🔑"
        string authorityType "🏛️ Authority Type"
        string departmentName "🏢 Department"
        string contactEmail "📧 Email"
        string contactPhone "📞 Phone"
        string jurisdictionArea "📍 Jurisdiction"
        boolean isActive "✅ Active"
    }
    
    REPORT_ACTIONS {
        string id PK "🔑"
        string ticketId FK "🎫"
        string actionType "⚡ Action Type"
        string performedBy "👤 Performed By"
        long timestampMillis "⏰ Timestamp"
        string description "📝 Description"
        string imageUri "📸 Image"
    }
    
    USER_PROFILES ||--o{ INFRASTRUCTURE_REPORTS : "📝 creates"
    INFRASTRUCTURE_REPORTS ||--o{ REPORT_ACTIONS : "📋 tracks"
    AUTHORITY_CONTACTS ||--o{ INFRASTRUCTURE_REPORTS : "🏛️ handles"
```

## 📱 Enhanced Screen Navigation

```mermaid
graph TD
    Start[🚀 App Start] --> Login{👤 Profile Exists?}
    Login -->|❌ No| LoginScreen[📝 Login Screen]
    Login -->|✅ Yes| Dashboard[🏠 Dashboard Screen]
    
    LoginScreen --> Dashboard
    
    Dashboard --> Camera[📸 Camera Screen]
    Dashboard --> Tracker[🔍 Tracker Screen]
    Dashboard --> Authority[🏛️ Authority Dashboard]
    Dashboard --> Confirmation[✅ Confirmation Screen]
    
    Authority --> Pending[📋 Pending Reports]
    Authority --> Escalated[🚨 Escalated Reports]
    Authority --> Reports[📊 My Reports]
    
    Pending --> ReportDetails[📋 Report Details]
    Escalated --> ReportDetails
    Reports --> ReportDetails
    
    ReportDetails --> Assign[🎯 Assign Authority]
    ReportDetails --> Status[📊 Update Status]
    ReportDetails --> Escalate[🚨 Escalate]
    ReportDetails --> Notes[📝 Add Notes]
    
    Camera --> Dashboard
    Tracker --> Dashboard
    Confirmation --> Dashboard
    Confirmation --> Tracker
    Assign --> Authority
    Status --> Authority
    Escalate --> Authority
    Notes --> Authority
    
    style Start fill:#e1f5fe,stroke:#01579b,stroke-width:3px
    style Dashboard fill:#e8f5e8,stroke:#2e7d32,stroke-width:3px
    style Authority fill:#fff3e0,stroke:#ef6c00,stroke-width:3px
    style ReportDetails fill:#f3e5f5,stroke:#7b1fa2,stroke-width:3px
```

## 🔔 Notification Flow System

```mermaid
graph TD
    A[📱 Report Submitted] --> B[🔔 Notify Authority]
    B --> C[📧 Send Email]
    B --> D[📱 Send SMS]
    B --> E[🔔 Push Notification]
    
    F[🏛️ Authority Action] --> G[🔔 Notify Citizen]
    G --> H[📱 Push Notification]
    G --> I[📧 Email Update]
    
    J[⏰ SLA Deadline] --> K[🚨 Auto-escalate]
    K --> L[📧 Notify Higher Authority]
    K --> M[📱 Notify Citizen]
    
    N[✅ Issue Resolved] --> O[🔔 Notify All]
    O --> P[👤 Citizen]
    O --> Q[🏛️ Authority]
    O --> R[👷 Manager]
    
    S[💬 Citizen Feedback] --> T[🔔 Notify Authority]
    T --> U[📧 Email Feedback]
    T --> V[📱 SMS Alert]
    
    style A fill:#e8f5e8,stroke:#2e7d32
    style F fill:#fff3e0,stroke:#ef6c00
    style J fill:#e0f2f1,stroke:#00695c
    style N fill:#e0f2f1,stroke:#00695c
    style S fill:#f3e5f5,stroke:#7b1fa2
```

## 🚨 Escalation Matrix

```mermaid
graph TD
    A[📊 Report Priority] --> B{Priority Level}
    
    B -->|🔴 Critical| C[⚡ Immediate: 1 Hour]
    B -->|🟠 High| D[🔥 Urgent: 4 Hours]
    B -->|🟡 Medium| E[⏰ Standard: 24 Hours]
    B -->|🟢 Low| F[📅 Normal: 72 Hours]
    
    C --> G[🚨 Auto-escalate if not resolved]
    D --> G
    E --> H[⏱️ Review before escalation]
    F --> I[📋 Monitor progress]
    
    G --> J[📈 Increase Priority Level]
    H --> K[👤 Manual review required]
    I --> L[✅ Continue monitoring]
    
    J --> M[🏛️ Notify Higher Authority]
    K --> N[📧 Escalate with reason]
    
    M --> O[📊 Track escalation metrics]
    N --> O
    
    style A fill:#fff3e0,stroke:#ef6c00
    style C fill:#ffebee,stroke:#c62828
    style D fill:#fff3e0,stroke:#ef6c00
    style E fill:#fff8e1,stroke:#f9a825
    style F fill:#e8f5e8,stroke:#2e7d32
```

## 📊 Authority Dashboard Features

```mermaid
mindmap
  root((🏛️ Authority Dashboard))
    📊 Reports Management
      📋 Pending Reports
        🎯 Assign to Department
        📈 Set Priority
        📍 View Location
      🚨 Escalated Reports
        📈 High Priority
        ⏰ Overdue Items
        📊 Escalation History
      ✅ Resolved Reports
        📊 Resolution Time
        💬 Citizen Feedback
        📈 Performance Metrics
    📈 Analytics & Insights
      📊 Daily Summary
        📝 New Reports
        ✅ Resolved Today
        🚨 Escalated Items
      📈 Trend Analysis
        📍 Geographic Hotspots
        🎯 Issue Types
        ⏰ Resolution Times
      📊 Performance Metrics
        ⚡ Response Time
        🎯 Resolution Rate
        🚨 Escalation Rate
    ⚙️ Authority Management
      👥 Department Contacts
        📧 Email Addresses
        📞 Phone Numbers
        📍 Jurisdiction Areas
      🔔 Notification Settings
        📧 Email Alerts
        📱 SMS Notifications
        🔔 Push Notifications
      📋 SLA Configuration
        ⏰ Response Times
        🚨 Escalation Rules
        📊 Priority Matrix
```

## 🎯 Key Authority Features

### 📋 Report Management
- **Pending Reports**: View and assign unassigned reports
- **Escalated Reports**: Handle high-priority escalated issues
- **My Reports**: Track reports assigned to your department
- **Bulk Actions**: Assign multiple reports simultaneously

### 📊 Analytics Dashboard
- **Real-time Statistics**: Live count of pending, in-progress, resolved reports
- **Geographic Analysis**: Heat map of reported issues by location
- **Performance Metrics**: Response time, resolution rate, escalation frequency
- **Trend Analysis**: Identify patterns in infrastructure issues

### 🔔 Notification System
- **Instant Alerts**: Real-time notifications for new reports
- **Status Updates**: Automatic notifications for status changes
- **Escalation Alerts**: Immediate alerts for escalated reports
- **Daily Summaries**: End-of-day reports and statistics

### 🚨 Escalation Management
- **Automatic Escalation**: Based on SLA deadlines
- **Manual Escalation**: Authority-initiated escalation
- **Priority Matrix**: Configurable escalation rules
- **Escalation Tracking**: Complete escalation history

### 📱 Citizen Communication
- **Status Updates**: Keep citizens informed of progress
- **Feedback Collection**: Gather citizen feedback on resolutions
- **Two-way Communication**: Allow citizens to provide additional information
- **Transparency**: Complete audit trail of all actions

---

## 🎯 Authority Integration Benefits

### For Citizens 👤
- **Transparency**: Real-time tracking of report status
- **Accountability**: Clear visibility of authority actions
- **Feedback Loop**: Ability to provide feedback on resolutions
- **Faster Resolution**: Escalation ensures timely attention

### For Authorities 🏛️
- **Centralized Management**: Single platform for all reports
- **Data-driven Decisions**: Analytics for resource allocation
- **Performance Tracking**: Monitor response times and resolution rates
- **Inter-department Coordination**: Seamless handoffs between departments

### For City Management 🏙️
- **Infrastructure Insights**: Identify problem areas and patterns
- **Resource Optimization**: Allocate resources based on data
- **Citizen Satisfaction**: Improve service delivery
- **Smart City Integration**: Foundation for smart city initiatives

This enhanced flowchart demonstrates how NammaRasteReporter creates a complete ecosystem connecting citizens, authorities, and city management for efficient infrastructure reporting and resolution.
