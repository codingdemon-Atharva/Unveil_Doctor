# Unveil Doctor - Android Clinical Companion

## 1. Project Overview

### Application Name
**Unveil Doctor** (Unveil Doctor App)

### Application Purpose
Unveil Doctor is an advanced clinical companion and medical data-sharing application designed for physicians and healthcare practitioners. It facilitates secure Bluetooth Low Energy (BLE) discovery, authenticated handshakes, granular patient consent requests, real-time vitals telemetry, encrypted patient record transfers, and clinical consultation management.

### Problem It Solves
Traditional clinical workflows often suffer from fragmented patient records, insecure ad-hoc data sharing, and lack of real-time telemetry integration during patient consultations. Unveil Doctor bridges this gap by establishing secure, encrypted, consent-driven, offline-capable BLE communication between patient devices and the doctor's clinical terminal.

### Target Users
- Licensed Physicians and Medical Practitioners
- Clinical Researchers and Specialists
- Healthcare Personnel Managing Patient Consultations and Vitals

### Main Objectives
- Provide robust patient discovery and secure BLE GATT connection management.
- Enforce strict patient consent protocols before transferring sensitive clinical records.
- Support real-time telemetry streaming (Heart Rate, Blood Pressure, SpO2, Temperature).
- Maintain encrypted, serialized clinical data transfer with chunk reassembly and integrity validation.
- Store doctor consultations and local doctor profiles securely using Room database and Android Keystore cryptography.

### Core Features
- **Secure BLE Patient Discovery & Connection**: Scan for nearby Unveil Patient nodes, inspect RSSI, connect via GATT transport.
- **ECDH Authentication & Session Handshake**: Establish secure ephemeral key pairs and authenticated cryptographic sessions.
- **Granular Consent Requests**: Request specific data categories (Basic Info, Medical Conditions, History, Medications, Allergies, Health Reports, Journal Entries, Consultations).
- **Encrypted Chunked Data Transfer**: Send structured requests (`PatientDataRequestMessage`), receive encrypted chunks (`PatientDataChunkDto`), reassemble payloads, and validate integrity.
- **Real-Time Vitals Telemetry**: Monitor simulated or incoming patient vitals (HR, BP, SpO2, Temp).
- **Consultation Management**: Record consultation notes, diagnoses, and prescriptions linked to patient records.
- **Local Database Persistence**: Room database integration for doctor profiles and consultation records.

### Application Scope
Unveil Doctor acts as the central master (client) in the BLE clinical exchange protocol, communicating securely with patient peripheral nodes to request, decrypt, validate, and display patient medical histories and vitals during active consultations.

---

## 2. Application Details

- **Package Name**: `com.example.unveildoctor`
- **Application ID**: `com.example.unveildoctor`
- **Minimum SDK**: 24 (Android 7.0 Nougat)
- **Target SDK**: 37 (Android 14+)
- **Compile SDK**: 37
- **Kotlin Version**: 2.2.10
- **Gradle Version**: Gradle 8.x / Wrapper
- **Android Gradle Plugin (AGP)**: 9.3.3
- **Java Compatibility**: JavaVersion.VERSION_17 (Source & Target)
- **Build Configuration**: Jetpack Compose enabled, ViewBinding/DataBinding omitted (pure Compose architecture), KSP (Kotlin Symbol Processing) enabled for Room and Hilt.

---

## 3. Technology Stack

- **Kotlin**: Primary programming language utilizing coroutines and flows.
- **Jetpack Compose**: Modern declarative UI framework.
- **Material Design 3 (M3)**: Design system for styling, components, and color palettes (`UnveilCyan`, `UnveilNavyBackground`, `UnveilSurface`, etc.).
- **Android Architecture Components**: ViewModel, Lifecycle, StateFlow, SharedFlow.
- **MVVM Architecture**: Clean separation between UI screens, ViewModels, and Repositories.
- **Hilt (Dagger)**: Dependency Injection framework for scoping repositories, databases, and use cases.
- **Room Database**: Local SQLite persistence library for doctor data (`DoctorDatabase`, `DoctorDao`).
- **Kotlin Coroutines & Flow**: Asynchronous programming and reactive state streams.
- **Jetpack Navigation Compose**: Type-safe screen navigation and routing.
- **Bluetooth Low Energy (BLE)**: `BluetoothAdapter`, `BluetoothLeScanner`, `BluetoothGatt`, `BluetoothGattCallback` for peripheral communication.
- **Android Keystore & Crypto**: `SecurityManager` for ECDH key pairs (`KeyPairGenerator`), AES/GCM/NoPadding encryption, and nonce generation.
- **Kotlinx Serialization**: JSON serialization/deserialization for BLE protocol messages (`AuthChallengeRequest`, `ConsentRequestMessage`, `PatientDataRequestMessage`, `PatientDataChunkDto`, `PatientTransferPayloadDto`).

---

## 4. System Architecture

Unveil Doctor adheres to a layered Clean Architecture pattern combining MVVM in the presentation tier with repository abstractions in the data and domain tiers.

### Architecture Layers
1. **UI Layer (`ui/`, `feature/`)**: Jetpack Compose screens observing ViewModel `StateFlow`s, rendering state transitions and user inputs.
2. **ViewModel Layer**: Manages UI state, handles business logic events, and delegates operations to repositories.
3. **Domain Layer (`domain/`)**: Domain models (`Patient`, `ConsultationRecord`, `VitalSigns`, `ConsentCategory`, `PatientTransferData`) and use cases (`GetPatientsUseCase`, `ObserveVitalSignsUseCase`, `SaveConsultationUseCase`).
4. **Data Layer (`data/`, `bluetooth/`)**: Repositories (`BluetoothRepositoryImpl`, `PatientRepositoryImpl`, `DoctorRepositoryImpl`), Room Database DAO, and `SecurityManager`.

### Dependency Injection
Managed via Hilt (`@HiltAndroidApp`, `@AndroidEntryPoint`, `@Inject`, `@Module`, `@InstallIn`).

### Data Flow
```
UI Component (Compose Screen) 
  ↕ collectAsState() / event invocation
ViewModel 
  ↕ coroutines / suspend functions
Repository / BluetoothRepositoryImpl / SecurityManager
  ↕ BLE GATT / Room DAO / Keystore
Hardware / Database / Patient App
```

### Architecture Mermaid Diagram
```mermaid
graph TD
    UI[Compose UI / Screens] -->|Events / State| VM[ViewModels]
    VM -->|Use Cases / Repositories| Repo[Repositories & BluetoothRepositoryImpl]
    Repo -->|BLE GATT / Serialization| BLE[BLE Service / Characteristics]
    Repo -->|Room DAO| DB[(Room Database)]
    Repo -->|Crypto / ECDH| Sec[SecurityManager / Keystore]
    BLE -->|GATT Notifications / Control| PatientApp[(Patient App / Node)]
```

---

## 5. Project Directory Structure

```
C:/Users/Atharva/AndroidStudioProjects/UnveilDoctor/app/src/main/java/com/example/unveildoctor/
│
├── UnveilDoctorApp.kt                      # Application class annotated with @HiltAndroidApp
├── MainActivity.kt                         # Main entry point activity hosting navigation graph
│
├── bluetooth/
│   ├── protocol/
│   │   ├── MedicalProtocolParser.kt        # Telemetry byte parser for vital signs
│   │   └── UnveilProtocol.kt               # Protocol UUIDs, DTOs & serialization messages
│   └── session/
│       └── BluetoothRepositoryImpl.kt      # Core BLE central implementation, GATT callbacks, chunk reassembly
│
├── data/
│   ├── local/
│   │   ├── dao/DoctorDao.kt                # Room Data Access Object for doctors
│   │   ├── database/DoctorDatabase.kt      # Room database definition
│   │   └── entity/DoctorEntity.kt          # Room entity for doctor accounts
│   ├── repository/
│   │   ├── ConsultationRepositoryImpl.kt   # Consultation data repository
│   │   ├── DoctorRepositoryImpl.kt         # Doctor profile repository
│   │   └── PatientRepositoryImpl.kt        # Patient list and detail repository
│   └── security/
│       └── SecurityManager.kt              # ECDH key generation, AES-GCM encryption/decryption
│
├── di/
│   ├── DatabaseModule.kt                   # Hilt module for Room database and DAO provision
│   └── RepositoryModule.kt                 # Hilt module binding repository interfaces
│
├── domain/
│   ├── model/
│   │   ├── ConsentCategory.enum            # Categories of medical data request
│   │   ├── ConsultationRecord.kt           # Consultation data model
│   │   ├── DiscoveredDevice.kt             # BLE scan result wrapper model
│   │   ├── Doctor.kt                       # Doctor domain model
│   │   ├── Patient.kt                      # Patient domain model
│   │   ├── PatientTransferData.kt          # Reassembled patient clinical records
│   │   └── VitalSigns.kt                   # Vitals telemetry data model
│   ├── repository/
│   │   ├── BluetoothRepository.kt          # Bluetooth repository interface & connection states
│   │   ├── ConsultationRepository.kt       # Consultation repository interface
│   │   ├── DoctorRepository.kt             # Doctor repository interface
│   │   └── PatientRepository.kt            # Patient repository interface
│   └── usecase/
│       ├── GetPatientsUseCase.kt           # Retrieve patients use case
│       ├── ObserveVitalSignsUseCase.kt     # Observe vitals stream use case
│       └── SaveConsultationUseCase.kt      # Save consultation use case
│
├── feature/
│   ├── authentication/
│   │   ├── ui/                             # AuthChoiceScreen, LoginScreen, RegistrationScreen
│   │   └── viewmodel/                      # AuthViewModel, RegistrationViewModel
│   └── profile/
│       └── viewmodel/                      # ProfileViewModel
│
└── ui/
    ├── consultation/
    │   └── ConsultationScreen.kt           # Active consultation screen & vitals monitor
    ├── dashboard/
    │   ├── DashboardScreen.kt              # Main doctor dashboard overview
    │   └── DashboardViewModel.kt           # Dashboard state management
    ├── navigation/
    │   └── Screen.kt                       # Navigation route definitions
    ├── onboarding/
    │   └── OnboardingScreen.kt             # Welcome and introduction screen
    ├── patients/
    │   ├── PatientConsentScreen.kt         # Data category selection & consent request screen
    │   ├── PatientConsentViewModel.kt      # Consent request ViewModel
    │   ├── PatientDiscoveryScreen.kt       # BLE scanning & discovered patient list
    │   ├── PatientDiscoveryViewModel.kt    # Discovery ViewModel
    │   ├── PatientTransferScreen.kt        # Live progress metrics & received records viewer
    │   ├── PatientTransferViewModel.kt     # Transfer ViewModel
    │   └── PatientsScreen.kt               # Saved patients management screen
    ├── profile/
    │   └── ProfileScreen.kt                # Doctor profile and settings screen
    └── theme/
        ├── Color.kt                        # Color palette (UnveilCyan, UnveilNavyBackground, etc.)
        ├── Theme.kt                        # Material 3 theme configuration
        └── Type.kt                         # Typography definitions
```

---

## 6. Features and Functionalities

1. **Onboarding & Authentication**:
   - **Purpose**: Welcomes new doctors and manages authentication/registration.
   - **Workflows**: Onboarding introduction → Login / Register → Dashboard.
   - **Files**: `OnboardingScreen.kt`, `LoginScreen.kt`, `RegistrationScreen.kt`, `AuthViewModel.kt`.

2. **Dashboard & Navigation**:
   - **Purpose**: Central hub showing clinical stats, quick access to patient connection, consultation, and profile.
   - **Files**: `DashboardScreen.kt`, `DashboardViewModel.kt`.

3. **BLE Patient Discovery**:
   - **Purpose**: Scans for nearby Unveil Patient BLE peripherals broadcasting `UNVEIL_SERVICE_UUID`.
   - **Workflows**: Start scan → Filter devices by UUID/name → Display RSSI & address → Connect.
   - **Files**: `PatientDiscoveryScreen.kt`, `PatientDiscoveryViewModel.kt`, `BluetoothRepositoryImpl.kt`.

4. **Consent & Data Request**:
   - **Purpose**: Allows doctor to select required consent categories (Basic Info, Conditions, History, Medications, Allergies, Health Reports, Journal Entries, Consultations) and send a secure `PatientDataRequestMessage`.
   - **Workflows**: Select categories → Request Data → Wait for Patient Consent Response (`ConsentResponseMessage`) → Receive approved categories.
   - **Files**: `PatientConsentScreen.kt`, `PatientConsentViewModel.kt`, `BluetoothRepositoryImpl.kt`.

5. **Encrypted Data Transfer & Reassembly**:
   - **Purpose**: Receives serialized encrypted chunks (`PatientDataChunkDto`), verifies checksums/lengths, sends ACKs, decrypts via AES-GCM session key, and reassembles `PatientTransferData`.
   - **Files**: `PatientTransferScreen.kt`, `PatientTransferViewModel.kt`, `BluetoothRepositoryImpl.kt`, `SecurityManager.kt`.

6. **Consultation & Real-Time Vitals**:
   - **Purpose**: Monitors live patient telemetry (Heart Rate, Blood Pressure, SpO2, Temperature) and records clinical consultation notes and prescriptions.
   - **Files**: `ConsultationScreen.kt`, `MedicalProtocolParser.kt`.

---

## 7. User Interface and Navigation

### Screens & Navigation Routes
- `"onboarding"`: Welcome introduction (`OnboardingScreen`)
- `"auth_choice"`: Login/Register choice (`AuthChoiceScreen`)
- `"login"`: Doctor login (`LoginScreen`)
- `"register"`: Doctor registration (`RegistrationScreen`)
- `"dashboard"`: Main dashboard (`DashboardScreen`)
- `"patients"`: Saved patients list (`PatientsScreen`)
- `"patient_connection"`: BLE scanning & patient discovery (`PatientDiscoveryScreen`)
- `"patient_consent"`: Consent category selector (`PatientConsentScreen`)
- `"patient_transfer"`: Live transfer metrics & clinical records viewer (`PatientTransferScreen`)
- `"consultation"`: Active consultation & vitals monitor (`ConsultationScreen`)
- `"profile"`: Doctor profile & logout (`ProfileScreen`)

### Navigation Mermaid Diagram
```mermaid
graph LR
    Onboarding --> AuthChoice
    AuthChoice --> Login
    AuthChoice --> Register
    Login --> Dashboard
    Register --> Dashboard
    Dashboard --> Patients
    Dashboard --> PatientConnection[Patient Discovery]
    Dashboard --> Consultation
    Dashboard --> Profile
    PatientConnection --> PatientConsent
    PatientConsent --> PatientTransfer
    PatientTransfer --> Dashboard
```

---

## 8. Database Architecture

- **Technology**: Room SQLite Database (`androidx.room`)
- **Database Name**: `unveil_doctor_database` (`DoctorDatabase.kt`)
- **Entities**: `DoctorEntity.kt` (stores doctor id, name, email, credentials).
- **DAOs**: `DoctorDao.kt` (queries, inserts, updates for doctor data).
- **Repositories**: `DoctorRepositoryImpl.kt`, `ConsultationRepositoryImpl.kt`, `PatientRepositoryImpl.kt`.

### ER Diagram
```mermaid
erDiagram
    DoctorEntity {
        string id PK
        string name
        string email
        string specialization
    }
    ConsultationRecord {
        string id PK
        string patientId FK
        string notes
        string diagnosis
        string prescription
        long timestamp
    }
    Patient {
        string id PK
        string name
        int age
        string gender
        string medicalHistory
        string contactNumber
    }
    Patient ||--o{ ConsultationRecord : has
```

---

## 9. Data Models

- **`Doctor` / `DoctorEntity`**: Represents logged-in physician credentials and metadata.
- **`Patient`**: Core patient demographic record.
- **`ConsultationRecord`**: Clinical notes, diagnosis, prescription, and vital signs linked to a patient.
- **`VitalSigns`**: Real-time telemetry (`heartRate`, `bloodPressureSystolic`, `bloodPressureDiastolic`, `bloodOxygenSpO2`, `temperatureCelsius`).
- **`ConsentCategory`**: Enum representing granular clinical data categories (`BASIC_INFO`, `CONDITIONS`, `MEDICAL_HISTORY`, `MEDICATIONS`, `ALLERGIES`, `HEALTH_RECORDS`, `JOURNAL_ENTRIES`, `PREVIOUS_CONSULTATIONS`).
- **`PatientTransferData`**: Reassembled payload containing patient profile maps, medical conditions lists, histories, medications, allergies, health reports, journal entries, and AI-generated observations.
- **Protocol DTOs (`UnveilProtocol.kt`)**: `AuthChallengeRequest`, `AuthChallengeResponse`, `ConsentRequestMessage`, `ConsentResponseMessage`, `PatientDataRequestMessage`, `PatientDataChunkDto`, `PatientDataAckMessage`, `PatientTransferPayloadDto`.

---

## 10. Bluetooth Communication

Unveil Doctor acts as the **BLE Central / Client** role, connecting to Patient **BLE Peripheral / Server** nodes.

- **Service UUID**: `8f7a1000-7d6b-4c3a-9e21-6b8f2a1c0001` (`UNVEIL_SERVICE_UUID`)
- **Control Characteristic UUID**: `8f7a1001-7d6b-4c3a-9e21-6b8f2a1c0001` (`CONTROL_CHAR_UUID`)
- **Data Characteristic UUID**: `8f7a1002-7d6b-4c3a-9e21-6b8f2a1c0001` (`DATA_CHAR_UUID`)

### Workflow
1. **Scanning**: `BluetoothLeScanner` scans for devices advertising `UNVEIL_SERVICE_UUID`.
2. **Connection**: Connects via `device.connectGatt(...)`, requests MTU 512, discovers services.
3. **Notification Setup**: Enables notifications on both `CONTROL_CHAR_UUID` and `DATA_CHAR_UUID` by writing `ENABLE_NOTIFICATION_VALUE` descriptors.
4. **Request Data**: Sends structured `PatientDataRequestMessage` over `CONTROL_CHAR_UUID`.
5. **Consent Response**: Waits for Patient App's `ConsentResponseMessage` notification on `CONTROL_CHAR_UUID`.
6. **Data Transfer & Chunking**: Receives `PatientDataChunkDto` packets on `DATA_CHAR_UUID`, sends ACKs (`PatientDataAckMessage`), reassembles payload, decrypts via AES-GCM session key, and validates integrity.

---

## 11. Security and Privacy

- **ECDH Key Exchange**: Generates ephemeral EC key pairs (`SecurityManager`) to derive secure AES session keys.
- **AES-GCM Encryption**: Encrypts and decrypts sensitive patient transfer payloads with authentication tags and IVs.
- **Session Ref Verification**: Ensures all request/response messages validate against the active session reference nonce.
- **Granular Patient Consent**: Requires explicit patient approval before any clinical record category is transmitted.
- **Runtime Permissions**: Requests `BLUETOOTH_SCAN`, `BLUETOOTH_CONNECT`, `BLUETOOTH_ADVERTISE`, and location permissions as required by Android versions.

---

## 12. AI Functionality

- **AI-Generated Observations**: The `PatientTransferData` model and UI support an explicitly designated section for AI-generated assistive clinical observations (`aiGeneratedObservations`).
- **Safety Limitation**: Clearly distinguished in the UI (`PatientTransferScreen.kt`) with warning indicators noting that AI observations are assistive insights and **do not** represent confirmed medical facts.

---

## 13. Application Workflow

```mermaid
graph TD
    A[App Launch] --> B[Onboarding]
    B --> C{Authenticated?}
    C -->|No| D[Auth Choice: Login / Register]
    C -->|Yes| E[Dashboard]
    D --> E
    E --> F[Patient Discovery & BLE Scan]
    F --> G[Select Patient & Connect GATT]
    G --> H[Select Consent Categories]
    H --> I[Request Data / Send BLE Request]
    I --> J[Wait for Patient Consent Approval]
    J -->|Approved| K[Receive & Reassemble Encrypted Chunks]
    K --> L[Validate & Display Patient Records]
    L --> M[Active Consultation & Vitals]
```

---

## 14. Permissions

- `android.permission.BLUETOOTH` (maxSdkVersion 30)
- `android.permission.BLUETOOTH_ADMIN` (maxSdkVersion 30)
- `android.permission.BLUETOOTH_SCAN` (`neverForLocation`)
- `android.permission.BLUETOOTH_CONNECT`
- `android.permission.BLUETOOTH_ADVERTISE`
- `android.permission.ACCESS_FINE_LOCATION` (maxSdkVersion 30)
- `android.permission.ACCESS_COARSE_LOCATION` (maxSdkVersion 30)

---

## 15. Gradle and Dependencies

- **Version Catalog**: `gradle/libs.versions.toml` defines all dependency versions (`room = "2.8.5"`, `hilt = "2.61"`, `composeBom = "2026.02.01"`, `navigationCompose = "2.8.3"`, etc.).
- **Plugins**: Android Application, Kotlin Compose compiler, Kotlin Serialization, KSP, Dagger Hilt.

---

## 16. Installation and Setup

1. **Requirements**: Android Studio (Koala or newer), JDK 17, Android SDK Platform 37.
2. **Clone & Open**: Open project root folder in Android Studio.
3. **Gradle Sync**: Allow Gradle to synchronize dependencies.
4. **Device Setup**: Connect two physical Android devices (or Emulator + Device) supporting Bluetooth LE.
5. **Build & Run**: Run `app:assembleDebug` or click "Run 'app'" in Android Studio.

---

## 17. Build and Execution

- **Debug Build**: `./gradlew assembleDebug`
- **Release Build**: `./gradlew assembleRelease`
- **Unit Tests**: `./gradlew test`
- **Instrumented Tests**: `./gradlew connectedAndroidTest`

---

## 18. Testing

- **Unit Tests**: `ExampleUnitTest.kt`
- **Instrumented Tests**: `ExampleInstrumentedTest.kt`
- **Manual Verification**: BLE connection, consent request, chunk reassembly, and display verified across physical Android devices.

---

## 19. Error Handling and Troubleshooting

- **Bluetooth Disabled**: Handled with fallback simulation mode or error state propagation (`BluetoothConnectionState.Error`).
- **GATT Connection Drop**: Automatically updates connection state to `Disconnected`, closing GATT client cleanly.
- **Chunk Integrity Mismatch**: Sends NACK (`PatientDataAckMessage`) and handles transfer failure gracefully.

---

## 20. Current Development Status

| Module | Functionality | Status | Remaining Work |
|---|---|---|---|
| Onboarding & Auth | Login, registration, session state | Completed | None |
| Dashboard & Navigation | Main clinical overview and routing | Completed | None |
| BLE Discovery & GATT | Scanning, connecting, service discovery | Completed | Field testing across diverse chipsets |
| Consent Workflow | Category selection, BLE request transmission | Completed | None |
| Encrypted Data Transfer | Chunking, ACK/NACK, AES-GCM reassembly | Completed | None |
| Clinical Records UI | Displaying verified patient records & empty states | Completed | None |
| Vitals Telemetry | Real-time telemetry monitoring | Completed | None |

---

## 21. Known Limitations

- BLE performance depends on Android hardware stack and BLE advertising intervals.
- Cryptographic session establishment requires both devices to support ECDH curves.

---

## 22. Future Roadmap

- Integration with hospital EHR (Electronic Health Record) web APIs.
- Advanced biometric login security (BiometricPrompt).
- Multi-doctor credential synchronization.

---

## 23. Developer Guidelines

- **Architecture**: Adhere to MVVM + Clean Architecture separation.
- **DI**: Use Hilt for injecting viewmodels and repositories.
- **Ble**: Maintain thread safety (`Dispatchers.IO` / `Dispatchers.Default`) for GATT operations.

---

## 24. Important Files Reference

| File Path | Responsibility |
|---|---|
| `app/src/main/java/com/example/unveildoctor/MainActivity.kt` | Host activity & navigation router |
| `app/src/main/java/com/example/unveildoctor/bluetooth/session/BluetoothRepositoryImpl.kt` | BLE central communication, GATT callbacks, chunk reassembly |
| `app/src/main/java/com/example/unveildoctor/bluetooth/protocol/UnveilProtocol.kt` | BLE protocol UUIDs and serialization DTOs |
| `app/src/main/java/com/example/unveildoctor/data/security/SecurityManager.kt` | ECDH key derivation and AES-GCM encryption |
| `app/src/main/java/com/example/unveildoctor/ui/patients/PatientConsentScreen.kt` | Patient consent request UI |
| `app/src/main/java/com/example/unveildoctor/ui/patients/PatientTransferScreen.kt` | Live transfer progress & record viewer UI |
| `app/src/main/java/com/example/unveildoctor/data/local/database/DoctorDatabase.kt` | Room database configuration |

---

## 25. Glossary

- **BLE (Bluetooth Low Energy)**: Low-power wireless technology for short-range communication.
- **GATT (Generic Attribute Profile)**: Protocol for communicating over BLE using services and characteristics.
- **ECDH**: Elliptic-curve Diffie-Hellman key exchange protocol.
- **AES-GCM**: Advanced Encryption Standard with Galois/Counter Mode authenticated encryption.
- **DTO (Data Transfer Object)**: Serializable data class used for network/BLE transmission.
- **Room**: Jetpack abstraction library over SQLite.
- **Hilt**: Dagger-based dependency injection library for Android.
