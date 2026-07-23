# Quick Start Guide

Get the Aero app running in 5 minutes.

## 🚀 Fast Setup (Demo Mode)

Want to quickly explore the codebase? Follow these minimal steps:

### 1. Clone & Open
```bash
git clone https://github.com/YOUR_USERNAME/aero-airline-checkin.git
cd aero-airline-checkin
```

Open in Android Studio (Ladybug 2024.2.1+)

### 2. Configure Firebase (Minimal)
```bash
# Copy the example template
copy app\google-services.json.example app\google-services.json
```

**Note**: This uses placeholder values. Some features (Google Sign-In, FCM) won't work, but you can explore the UI and code structure.

### 3. Build & Run
```bash
# Sync Gradle
./gradlew build

# Run on device/emulator
./gradlew installDebug
```

Or press the **Run** button in Android Studio.

---

## 📱 Exploring the App (Demo Mode)

### Without Backend Configuration

The app will show network errors when trying to:
- Login/Register
- Search flights
- Complete check-in

But you can still:
- ✅ View the UI layouts
- ✅ Explore the codebase
- ✅ Understand the architecture
- ✅ See Compose components
- ✅ Review navigation flow

### Test Login Screen
Navigate to `auth/src/main/java/com/example/aero/auth/ui/LoginScreen.kt` to see:
- Email/password input
- Google Sign-In button
- Biometric prompt integration
- Form validation

### Test OCR Screen
Navigate to `checkin/src/main/java/com/example/aero/checkin/ui/PassportScanScreen.kt` to see:
- CameraX integration
- ML Kit text recognition
- MRZ parsing logic

---

## 🔧 Full Setup (Production Mode)

For a fully functional app, follow the complete setup:

### 1. Firebase Configuration

Create a Firebase project:
1. Go to [Firebase Console](https://console.firebase.google.com/)
2. Create new project: "Aero" (or your preferred name)
3. Add Android app:
   - Package name: `com.example.aero`
   - SHA-1: Get from `./gradlew signingReport`
4. Download `google-services.json`
5. Place in `app/` directory

### 2. Enable Firebase Services

In Firebase Console:
- **Authentication** → Enable Email/Password
- **Authentication** → Enable Google Sign-In
- **Cloud Messaging** → Already enabled by default

### 3. Configure Constants

Edit `core/src/main/java/com/example/aero/core/Const.kt`:

```kotlin
// Replace with your backend URL (or use demo server)
const val URL = "https://your-backend-api.com/"

// Replace with your Web Client ID from Firebase
const val GOOGLE_WEB_CLIENT_ID = "YOUR_CLIENT_ID.apps.googleusercontent.com"
```

**Getting Google Web Client ID**:
- Firebase Console → Project Settings → General
- Scroll to "Your apps"
- Find "Web client" under OAuth 2.0 Client IDs
- Copy the Client ID

### 4. Backend Setup (Optional)

The app expects a REST API. If you don't have a backend:

**Option A**: Use the demo backend (if still available)
```kotlin
const val URL = "https://aero-backend-7asz.onrender.com/"
```

**Option B**: Build your own backend (see API documentation)

**Option C**: Mock the API responses for testing

### 5. Build & Run
```bash
./gradlew clean build
./gradlew installDebug
```

---

## 🎯 Key Entry Points

### App Module (`:app`)
- `MainActivity.kt` - Single activity host
- `AeroNavGraph.kt` - Navigation configuration
- `AeroDestination.kt` - Route definitions

### Auth Module (`:auth`)
- `LoginScreen.kt` - Login UI
- `AuthViewModel.kt` - Authentication logic
- `AuthRepository.kt` - API calls

### Flight Module (`:flight`)
- `FlightSearchScreen.kt` - Search interface
- `TripListScreen.kt` - User trips
- `FlightRepository.kt` - Data management

### Check-in Module (`:checkin`)
- `PassportScanScreen.kt` - OCR scanning
- `SeatSelectionScreen.kt` - Seat picker
- `CheckinViewModel.kt` - Check-in flow

### Boarding Pass Module (`:boardingpass`)
- `BoardingPassScreen.kt` - Pass display
- `QrCodeGenerator.kt` - QR code creation
- `PdfGenerator.kt` - PDF export

### Core Module (`:core`)
- `AuthInterceptor.kt` - JWT token handling
- `AuthAuthenticator.kt` - Token refresh
- `TokenManager.kt` - Token storage

---

## 📚 Common Tasks

### Add a New Feature Module

```bash
# Create module directory
mkdir new-feature
cd new-feature

# Create build.gradle.kts
# Add module to settings.gradle.kts:
include(":new-feature")
```

### Run Tests

```bash
# Unit tests
./gradlew test

# Instrumented tests
./gradlew connectedAndroidTest

# Specific module
./gradlew :auth:test
```

### Generate Signing Report

```bash
./gradlew signingReport
```

Output includes SHA-1 and SHA-256 needed for Firebase.

### Check Dependencies

```bash
# List dependencies
./gradlew dependencies

# Check for updates
./gradlew dependencyUpdates
```

### Clean Build

```bash
# Clean and rebuild
./gradlew clean build

# Or in Android Studio:
# Build → Clean Project
# Build → Rebuild Project
```

---

## 🐛 Troubleshooting

### "Failed to resolve: com.google.android.gms"
**Fix**: Add Google repository to `build.gradle.kts` (already done)

### "Manifest merger failed"
**Fix**: Ensure package name is `com.example.aero` everywhere

### "Room schema export error"
**Fix**: Update Room configuration in module's `build.gradle.kts`

### "Hilt component not found"
**Fix**: 
1. Clean project: `./gradlew clean`
2. Rebuild: `./gradlew build`
3. Sync Gradle files

### "google-services.json missing"
**Fix**: 
- Copy `app/google-services.json.example` to `app/google-services.json`
- Or download from Firebase Console

### Network calls failing
**Check**:
1. Backend URL in `Const.kt` is correct
2. Internet permission in AndroidManifest (already added)
3. Backend is running and accessible
4. Emulator/device has internet connection

---

## 💡 Tips for Recruiters/Reviewers

### Exploring the Codebase

**Start here**:
1. `README.md` - Project overview
2. `docs/ARCHITECTURE.md` - Architecture details
3. `app/src/main/java/.../navigation/` - Navigation structure
4. Module-specific READMEs (if any)

**Key Files to Review**:
- `core/retrofit/AuthInterceptor.kt` - JWT implementation
- `checkin/util/MrzParser.kt` - OCR parsing logic
- `boardingpass/util/QrCodeGenerator.kt` - QR generation
- `auth/viewmodel/AuthViewModel.kt` - State management
- Any `*ViewModel.kt` - MVVM pattern
- Any `*Repository.kt` - Repository pattern

### Understanding the Flow

```
User opens app
    ↓
MainActivity (Single Activity)
    ↓
AeroNavGraph (Checks auth state)
    ↓
If logged out → LoginScreen
If logged in → FlightSearchScreen
    ↓
Enter booking ref → TripDetailScreen
    ↓
Start check-in → PassportScanScreen
    ↓
Verify info → SeatSelectionScreen
    ↓
Complete → BoardingPassScreen
```

---

## 📖 Further Reading

- [Full Setup Guide](SETUP.md) - Detailed installation
- [Configuration Guide](CONFIGURATION.md) - Environment setup
- [Architecture Documentation](ARCHITECTURE.md) - Technical details
- [Contributing Guidelines](../CONTRIBUTING.md) - Code standards
- [Security Policy](../SECURITY.md) - Security practices

---

**Need help?** Open an issue on GitHub or check the documentation.
