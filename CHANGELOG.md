# Changelog

All notable changes to this project will be documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.0.0/),
and this project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## [1.0.0] - 2026-07-23

### 🎉 Initial Release

First public release of Aero - Airline Check-in Android App.

#### ✨ Features

**Authentication**
- Email/password registration and login
- Google Sign-In integration using Credential Manager
- Biometric authentication (fingerprint/face recognition)
- JWT token management with automatic refresh
- Secure credential storage using DataStore

**Flight Management**
- Flight lookup by booking reference
- Trip list and details view
- Real-time flight status display
- Local caching with Room database
- Background synchronization via WorkManager

**Check-in Workflow**
- Passport OCR scanning using ML Kit Text Recognition
- Machine Readable Zone (MRZ) parsing
- Identity verification interface
- Interactive seat selection with availability visualization
- Baggage declaration (checked and carry-on)
- Special assistance requests (wheelchair, meals, etc.)
- Multi-step check-in flow with progress tracking

**Boarding Pass**
- Digital boarding pass generation
- QR code generation using ZXing
- PDF export functionality
- Add to calendar integration
- Offline access to boarding passes
- Real-time updates (gate changes, delays)

**Offline Support**
- Offline-first architecture
- Local data caching
- Background synchronization when online
- Graceful degradation when offline
- Pending check-in queue for offline submissions

**Push Notifications**
- Firebase Cloud Messaging integration
- Flight status alerts
- Check-in reminders
- Gate change notifications
- Real-time updates

#### 🏗️ Architecture

- Multi-module Clean Architecture
- MVVM pattern with StateFlow
- Hilt dependency injection
- Jetpack Compose for UI
- Single Activity navigation pattern
- Repository pattern for data access
- WorkManager for background tasks

#### 🛠️ Technical Stack

- Kotlin 2.0.21
- Android SDK 24-35
- Jetpack Compose (Material 3)
- Hilt 2.52
- Room 2.6.1
- Retrofit 2.11.0
- OkHttp interceptors and authenticators
- Coroutines and Flow
- CameraX for camera integration
- ML Kit Text Recognition
- ZXing for QR codes
- Firebase Cloud Messaging

#### 📦 Modules

- `:app` - Application entry point and navigation
- `:core` - Shared utilities, networking, models
- `:auth` - Authentication and user management
- `:flight` - Flight lookup and trip management
- `:checkin` - Multi-step check-in workflow
- `:boardingpass` - Boarding pass generation

#### 📚 Documentation

- Comprehensive README with setup instructions
- Architecture documentation
- Configuration guide
- Security policy
- Contributing guidelines
- MIT License

---

## Template for Future Releases

```markdown
## [X.Y.Z] - YYYY-MM-DD

### Added
- New features

### Changed
- Changes to existing functionality

### Deprecated
- Soon-to-be removed features

### Removed
- Now removed features

### Fixed
- Bug fixes

### Security
- Security improvements
```

---

[1.0.0]: https://github.com/YOUR_USERNAME/aero-airline-checkin/releases/tag/v1.0.0
