# 🎯 Mermaid Code Collection - NammaRasteReporter

## 📍 Where to Find Mermaid Code

### 1. In the HTML File (`NammaRasteReporter_Flowchart.html`)
The Mermaid code is located inside `<div class="mermaid">` tags throughout the HTML file.

### 2. In the Markdown File (`NammaRasteReporter_Flowchart.md`)
The Mermaid code is inside ```mermaid code blocks.

---

## 🔄 Complete Mermaid Code Collection

### 📱 Main Application Flow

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
    D --> I[📊 Recent Reports Display]
    
    G --> J[🎯 Select Issue Type]
    J --> K[🕳️ Pothole/💡 Streetlight]
    K --> L[⚠️ Select Severity]
    L --> M[🔴 Low/🟡 Medium/🟠 High]
    M --> N[📸 Capture Photo]
    N --> O[🔐 Camera Permission Check]
    O -->|❌ Denied| P[⚠️ Show Permission Error]
    O -->|✅ Granted| Q[📷 Open Camera]
    Q --> R[📸 Take Photo]
    R --> S[💾 Save Image to Device]
    S --> T[📍 Get GPS Location]
    T --> U[🔐 Location Permission Check]
    U -->|❌ Denied| V[⚠️ Show Location Error]
    U -->|✅ Granted| W[🛰️ Fetch GPS Coordinates]
    W --> X[✅ Validate All Fields]
    X -->|❌ Missing Data| Y[⚠️ Show Error Message]
    X -->|✅ All Valid| Z[📤 Submit Report]
    
    Z --> AA[🎫 Generate Unique Ticket ID]
    AA --> AB[📋 Create Report Object]
    AB --> AC[💾 Save to Room Database]
    AC --> AD[✅ Show Confirmation Screen]
    AD --> AE[👁️ View Ticket Details]
    AE --> AF[🔍 Track Status / 📝 New Report]
    
    H --> AG[🔍 Enter Ticket ID]
    AG --> AH[🗄️ Search in Database]
    AH --> AI[📊 Display Report Status]
    AI --> AJ[📤 Submitted/🔍 Under Review/👷 Assigned/✅ Resolved]
    
    style A fill:#e1f5fe,stroke:#01579b,stroke-width:3px
    style D fill:#e8f5e8,stroke:#2e7d32,stroke-width:3px
    style Z fill:#fff3e0,stroke:#ef6c00,stroke-width:3px
    style AC fill:#f3e5f5,stroke:#7b1fa2,stroke-width:3px
    style AD fill:#e0f2f1,stroke:#00695c,stroke-width:3px
```

### 🏗️ Technical Architecture

```mermaid
graph TB
    subgraph "🎨 Presentation Layer"
        UI[MainActivity/Jetpack Compose]
        VM[MainViewModel]
    end
    
    subgraph "⚙️ Business Layer"
        REPO[ReportRepository]
        TGen[TicketIdGenerator]
    end
    
    subgraph "💾 Data Layer"
        DAO[ReportDao]
        DB[Room Database]
    end
    
    subgraph "🌐 External Services"
        CAM[Camera API]
        GPS[Location Services]
        FS[File System]
    end
    
    UI --> VM
    VM --> REPO
    REPO --> DAO
    DAO --> DB
    REPO --> TGen
    UI --> CAM
    UI --> GPS
    UI --> FS
    
    style UI fill:#e3f2fd,stroke:#1976d2
    style VM fill:#e3f2fd,stroke:#1976d2
    style REPO fill:#f1f8e9,stroke:#689f38
    style DAO fill:#f1f8e9,stroke:#689f38
    style DB fill:#f1f8e9,stroke:#689f38
```

### 📊 Data Flow Diagram

```mermaid
graph LR
    subgraph "👤 User Input"
        UI1[User Profile Data]
        UI2[Report Details]
        UI3[Camera Capture]
        UI4[GPS Location]
    end
    
    subgraph "⚙️ Processing"
        VAL[Validation]
        GEN[Ticket ID Generation]
        PROC[Report Processing]
    end
    
    subgraph "💾 Storage"
        ROOM[Room Database]
        FILES[Image Files]
    end
    
    subgraph "📤 Output"
        CONF[Confirmation]
        TRACK[Tracking Info]
        LIST[Report List]
    end
    
    UI1 --> VAL
    UI2 --> VAL
    UI3 --> FILES
    UI4 --> VAL
    VAL --> GEN
    GEN --> PROC
    PROC --> ROOM
    ROOM --> CONF
    ROOM --> TRACK
    ROOM --> LIST
    
    style VAL fill:#fff3e0
    style GEN fill:#fff3e0
    style PROC fill:#fff3e0
    style ROOM fill:#e8f5e8
```

### 🗄️ Database Schema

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
        double latitude "📍 Latitude"
        double longitude "📍 Longitude"
        long timestampMillis "⏰ Timestamp"
        string imageUri "📸 Image Path"
        string status "📊 Status"
        string reporterName "👤 Reporter"
        string reporterPhone "📞 Contact"
    }
    
    USER_PROFILES ||--o{ INFRASTRUCTURE_REPORTS : "📝 creates"
    
    style USER_PROFILES fill:#e3f2fd,stroke:#1976d2
    style INFRASTRUCTURE_REPORTS fill:#f1f8e9,stroke:#689f38
```

### 🔄 Component Interaction (Sequence Diagram)

```mermaid
sequenceDiagram
    participant User as 👤 User
    participant UI as 🎨 UI
    participant ViewModel as ⚙️ ViewModel
    participant Repository as 📊 Repository
    participant Database as 💾 Database
    participant Camera as 📸 Camera
    participant GPS as 📍 GPS
    
    User->>UI: Launch App
    UI->>ViewModel: Check Profile
    ViewModel->>Repository: Get User Profile
    Repository->>Database: Query User
    Database-->>Repository: Return Profile
    Repository-->>ViewModel: Profile Data
    ViewModel-->>UI: Profile State
    UI-->>User: Show Dashboard
    
    User->>UI: Create Report
    UI->>Camera: Request Photo
    Camera-->>UI: Return Image URI
    UI->>GPS: Get Location
    GPS-->>UI: Return Coordinates
    UI->>ViewModel: Submit Report
    ViewModel->>Repository: Create Report
    Repository->>Database: Insert Report
    Database-->>Repository: Success
    Repository-->>ViewModel: Report Object
    ViewModel-->>UI: Update State
    UI-->>User: Show Confirmation
```

### 📱 Screen Navigation Flow

```mermaid
graph TD
    Start[🚀 App Start] --> Login{👤 Profile Exists?}
    Login -->|❌ No| LoginScreen[📝 Login Screen]
    Login -->|✅ Yes| Dashboard[🏠 Dashboard Screen]
    
    LoginScreen --> Dashboard
    
    Dashboard --> Camera[📸 Camera Screen]
    Dashboard --> Tracker[🔍 Tracker Screen]
    Dashboard --> Confirmation[✅ Confirmation Screen]
    
    Camera --> Dashboard
    Tracker --> Dashboard
    Confirmation --> Dashboard
    Confirmation --> Tracker
    
    style Start fill:#e1f5fe,stroke:#01579b,stroke-width:3px
    style Dashboard fill:#e8f5e8,stroke:#2e7d32,stroke-width:3px
    style LoginScreen fill:#fff3e0,stroke:#ef6c00,stroke-width:3px
    style Camera fill:#f3e5f5,stroke:#7b1fa2,stroke-width:3px
    style Tracker fill:#e0f2f1,stroke:#00695c,stroke-width:3px
    style Confirmation fill:#fce4ec,stroke:#c2185b,stroke-width:3px
```

### 🔄 State Management Flow

```mermaid
stateDiagram-v2
    [*] --> Initializing
    Initializing --> Login: No Profile
    Initializing --> Dashboard: Profile Exists
    
    Login --> Dashboard: Profile Saved
    
    Dashboard --> Camera: Open Camera
    Dashboard --> Tracker: Track Ticket
    Dashboard --> Submitting: Submit Report
    
    Camera --> Dashboard: Photo Captured
    Camera --> Dashboard: Cancel
    
    Tracker --> Dashboard: Back
    
    Submitting --> Confirmation: Success
    Submitting --> Dashboard: Error
    
    Confirmation --> Dashboard: New Report
    Confirmation --> Tracker: Track Status
    
    Dashboard --> [*]: App Closed
    
    style Initializing fill:#fff3e0
    style Dashboard fill:#e8f5e8
    style Camera fill:#f3e5f5
    style Tracker fill:#e0f2f1
    style Confirmation fill:#fce4ec
```

### 🔐 Permission Flow

```mermaid
graph TD
    A[🎯 Feature Request] --> B{✅ Permission Granted?}
    B -->|Yes| C[🚀 Execute Feature]
    B -->|No| D[🔐 Request Permission]
    D --> E{👤 User Response}
    E -->|✅ Granted| C
    E -->|❌ Denied| F[⚠️ Show Error Message]
    E -->|🚫 Permanently Denied| G[⚙️ Show Settings Guide]
    
    style A fill:#e1f5fe
    style C fill:#e8f5e8
    style F fill:#ffebee
    style G fill:#fff3e0
```

### 📊 Error Handling Flow

```mermaid
graph TD
    A[⚡ Operation] --> B{✅ Success?}
    B -->|Yes| C[➡️ Continue Flow]
    B -->|No| D[❌ Error Occurred]
    D --> E{🔍 Error Type}
    E -->|🔐 Permission| F[⚠️ Show Permission Error]
    E -->|🌐 Network| G[⚠️ Show Network Error]
    E -->|✅ Validation| H[⚠️ Show Validation Error]
    E -->|💾 Database| I[⚠️ Show Storage Error]
    F --> J[🔄 Retry/Cancel Options]
    G --> J
    H --> J
    I --> J
    J --> K{👤 User Choice}
    K -->|🔄 Retry| A
    K -->|❌ Cancel| L[🔙 Return to Previous Screen]
    
    style C fill:#e8f5e8
    style D fill:#ffebee
    style J fill:#fff3e0
```

---

## 🎯 How to Use These Mermaid Codes

### 1. **Online Editors**
- **Mermaid Live**: https://mermaid.live/
- **Mermaid Editor**: https://mermaid-editor.github.io/

### 2. **Copy & Paste**
1. Copy any code block above
2. Paste into Mermaid Live
3. Click "Actions" → "Export as PNG"

### 3. **In Your Own Projects**
- Add to any Markdown file with ```mermaid
- Use in HTML with `<div class="mermaid">` tags
- Include in documentation systems

---

## 📍 File Locations Summary

- **HTML File**: `NammaRasteReporter_Flowchart.html` (lines with `<div class="mermaid">`)
- **Markdown File**: `NammaRasteReporter_Flowchart.md` (lines with ```mermaid)
- **This Collection**: `Mermaid_Code_Collection.md` (all codes organized here)

All Mermaid codes are now extracted and ready to use in any Mermaid-compatible tool!
