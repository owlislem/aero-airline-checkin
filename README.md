# ✈️ Aero - Airline Check-in Android App

[![Kotlin](https://img.shields.io/badge/Kotlin-2.0.21-purple.svg?logo=kotlin)](https://kotlinlang.org)
[![Android](https://img.shields.io/badge/Android-24%2B-green.svg?logo=android)](https://developer.android.com)
[![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-2024.11-blue.svg)](https://developer.android.com/jetpack/compose)
[![License: MIT](https://img.shields.io/badge/License-MIT-yellow.svg)](LICENSE)

A modern, production-ready Android application for airline check-in, built with Kotlin and Jetpack Compose. Features include passport OCR scanning, interactive seat selection, digital boarding passes, and full offline support.

> **Portfolio Project**: This application demonstrates professional Android development practices including Clean Architecture, multi-module design, JWT authentication, offline-first data management, and modern UI/UX patterns.

---

## 📱 Features

### ✅ User Authentication
- Email/password registration and login
- Google Sign-In integration via Credential Manager
- Biometric authentication (fingerprint/face recognition)
- JWT token management with automatic refresh
- Secure credential storage using DataStore

### ✈️ Flight Management
- Flight lookup by booking reference
- Real-time flight status updates
- Trip history and management
- Offline access to saved flights
- Background synchronization

### 🎫 Check-in Workflow
- **Passport OCR Scanning**: Automatic data extraction from passport MRZ using ML Kit
- **Interactive Seat Selection**: Visual seat map with availability status
- **Baggage Declaration**: Specify checked bags and carry-on items
- **Special Assistance**: Request wheelchairs, meals, and other services
- **Identity Verification**: Passport validation and passenger information confirmation

### 🎟️ Digital Boarding Pass
- QR code generation for gate scanning
- PDF export for offline storage and printing
- Add to calendar integration
- Real-time updates (gate changes, delays)
- Offline access after generation

### 🔄 Offline-First Architecture
- Local caching with Room database
- Background sync via WorkManager
- Graceful degradation when offline
- Automatic synchronization on reconnection

### 🔔 Push Notifications
- Firebase Cloud Messaging integration
- Flight status alerts
- Check-in reminders
- Gate change notifications

---

## 🖼️ Screenshots

> **Note**: Add screenshots to the `screenshots/` directory to showcase the app's UI.

Suggested screenshots:
- Login screen
- Flight search
- Passport OCR scanning
- Seat selection map
- Boarding pass (QR code)
- Trip history

---

## 🏗️ Architecture

### Multi-Module Clean Architecture

The app is organized into feature-based modules following Clean Architecture principles:

```
aero-airline-checkin/
├── app/              # Application module (navigation, initialization)
├── core/             # Shared utilities, networking, models
├── auth/             # Authentication (login, register, biometrics)
├── flight/           # Flight lookup and management
├── checkin/          # Check-in workflow (OCR, seats, extras)
└── boardingpass/     # Boarding pass generation and display
```

### Design Patterns

- **MVVM**: ViewModel + UI State management
- **Repository Pattern**: Data abstraction layer
- **Dependency Injection**: Hilt for DI
- **Single Activity**: Compose Navigation
- **Offline-First**: Room + WorkManager synchronization

### Key Technical Implementations

#### 🔐 JWT Authentication Flow
```
Login → Access Token + Refresh Token → DataStore
                ↓
    AuthInterceptor attaches token to requests
                ↓
    401 Error → AuthAuthenticator refreshes token → Retry
```

#### 🔄 Offline Synchronization
```
Online: API → Room Cache → UI
Offline: Room Cache → UI
Background: WorkManager syncs pending changes
```

---

## 🛠️ Tech Stack

### Core
- **Language**: Kotlin 2.0.21
- **Min SDK**: 24 (Android 7.0)
- **Target SDK**: 35 (Android 15)
- **Build**: Gradle Kotlin DSL + Version Catalog

### UI
- **Jetpack Compose** - Declarative UI framework
- **Material 3** - Modern Material Design components
- **Compose Navigation** - Type-safe navigation
- **Accompanist** - Compose extensions

### Architecture
- **Hilt** - Dependency injection
- **ViewModel** - UI state management
- **Coroutines & Flow** - Asynchronous programming
- **StateFlow** - Reactive state management

### Data
- **Room** - Local SQLite database
- **Retrofit** - REST API client
- **OkHttp** - HTTP client and interceptors
- **DataStore** - Secure preferences storage
- **WorkManager** - Background task scheduling

### Firebase
- **Authentication** - Google Sign-In
- **Cloud Messaging (FCM)** - Push notifications

### Additional Libraries
- **ML Kit Text Recognition** - Passport OCR
- **CameraX** - Camera integration
- **ZXing** - QR code generation
- **Android PDF Document** - PDF export

---

## 🚀 Getting Started

### Prerequisites

- Android Studio Ladybug (2024.2.1) or newer
- JDK 17 or higher
- Android SDK 24+
- Firebase account (for FCM and Google Sign-In)

### Installation

1. **Clone the repository**
   ```bash
   git clone https://github.com/YOUR_USERNAME/aero-airline-checkin.git
   cd aero-airline-checkin
   ```

2. **Configure Firebase**
   - Create a Firebase project at [Firebase Console](https://console.firebase.google.com/)
   - Add Android app with package: `com.example.aero`
   - Download `google-services.json` and place in `app/` directory
   - Or copy the template: `cp app/google-services.json.example app/google-services.json`

3. **Configure Backend URL**
   
   Update `core/src/main/java/com/example/aero/core/Const.kt`:
   ```kotlin
   const val URL = "YOUR_BACKEND_URL"
   const val GOOGLE_WEB_CLIENT_ID = "YOUR_GOOGLE_CLIENT_ID"
   ```

4. **Build and Run**
   ```bash
   ./gradlew build
   ./gradlew installDebug
   ```

For detailed setup instructions, see [docs/SETUP.md](docs/SETUP.md).

For configuration details, see [docs/CONFIGURATION.md](docs/CONFIGURATION.md).

---

## 📖 User Journey

```
1. Login/Register
   ├─ Email/Password
   ├─ Google Sign-In
   └─ Biometric Authentication
          ↓
2. Flight Search
   └─ Enter booking reference
          ↓
3. View Trip Details
   ├─ Flight information
   ├─ Passenger details
   └─ Check-in status
          ↓
4. Start Check-in
   └─ Identity Verification
      ├─ Passport OCR scan
      └─ Confirm details
          ↓
5. Select Seat
   └─ Interactive seat map
          ↓
6. Add Extras
   ├─ Baggage
   └─ Special assistance
          ↓
7. Complete Check-in
   └─ Generate boarding pass
          ↓
8. Boarding Pass
   ├─ QR code display
   ├─ PDF export
   ├─ Add to calendar
   └─ Offline access
```

---

## 📂 Project Structure

```
com.example.aero/
├── app/
│   ├── navigation/        # Navigation graph and destinations
│   ├── ui/theme/          # App-wide theming
│   └── MainActivity.kt    # Single activity entry point
├── auth/
│   ├── ui/                # Login, register screens
│   ├── viewmodel/         # Auth state management
│   ├── repository/        # Auth data operations
│   └── retrofit/          # Auth API endpoints
├── flight/
│   ├── ui/                # Flight search, trip list
│   ├── viewmodel/         # Flight state management
│   ├── repository/        # Flight data + Room cache
│   └── entity/            # Trip, Flight models
├── checkin/
│   ├── ui/                # OCR, seat, extras screens
│   ├── viewmodel/         # Check-in state
│   ├── util/              # OCR parsing logic
│   └── workmanager/       # Offline sync workers
├── boardingpass/
│   ├── ui/                # Boarding pass display
│   ├── util/              # QR + PDF generation
│   └── repository/        # Boarding pass data
└── core/
    ├── retrofit/          # Retrofit config, interceptors
    ├── di/                # Hilt modules
    ├── entity/            # Shared models
    ├── ui/                # Reusable components
    └── util/              # FCM service, helpers
```

---

## 🔒 Security Considerations

### ⚠️ Before Publishing to GitHub

1. **Remove sensitive files** from git history:
   ```bash
   git rm --cached app/google-services.json
   ```

2. **Never commit**:
   - `google-services.json` (use `.example` template instead)
   - API keys or secrets
   - Keystore files (`.jks`, `.keystore`)
   - `local.properties` with secrets

3. **Use environment-specific configuration**:
   - Keep production credentials separate
   - Use `BuildConfig` or `local.properties` for sensitive values
   - Consider using Android's Secrets Gradle Plugin

### Implemented Security Features

- JWT token storage in encrypted DataStore
- Automatic token refresh
- HTTPS-only network communication
- Biometric authentication support
- ProGuard/R8 code obfuscation (release builds)

---

## 🧪 Testing

```bash
# Run unit tests
./gradlew test

# Run instrumented tests
./gradlew connectedAndroidTest

# Generate test coverage report
./gradlew jacocoTestReport
```

---

## 📝 License

This project is licensed under the MIT License - see the [LICENSE](LICENSE) file for details.

---

## 🤝 Contributing

This is a portfolio project, but suggestions and feedback are welcome!

1. Fork the repository
2. Create a feature branch (`git checkout -b feature/improvement`)
3. Commit your changes (`git commit -am 'Add new feature'`)
4. Push to the branch (`git push origin feature/improvement`)
5. Open a Pull Request

---

## 📧 Contact

For questions or feedback, please open an issue or reach out via:

- GitHub: [@YOUR_USERNAME](https://github.com/YOUR_USERNAME)
- LinkedIn: [Your Name](https://linkedin.com/in/your-profile)

---

## 🙏 Acknowledgments

- Built as part of a Mobile Development university module
- Backend API provided by course instructor
- Icons and illustrations from Material Design

---

**⭐ If you found this project helpful, please consider giving it a star!**
