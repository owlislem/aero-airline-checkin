# Setup Guide

## Prerequisites

- Android Studio Ladybug | 2024.2.1 or newer
- JDK 17 or higher
- Android SDK 24+ (minimum) / 35 (target)
- Firebase account (for push notifications and authentication)

## Installation Steps

### 1. Clone the Repository

```bash
git clone https://github.com/YOUR_USERNAME/aero-airline-checkin.git
cd aero-airline-checkin
```

### 2. Configure Firebase

1. Create a new project in the [Firebase Console](https://console.firebase.google.com/)
2. Add an Android app with package name: `com.example.aero`
3. Download the `google-services.json` file
4. Place it in the `app/` directory

Alternatively, copy the example template:
```bash
cp app/google-services.json.example app/google-services.json
```

Then replace the placeholder values with your Firebase configuration.

### 3. Configure Google Sign-In (Optional)

If you want to use Google Authentication:

1. In Firebase Console, enable Google Sign-In under Authentication > Sign-in method
2. Get your Web Client ID from Firebase project settings
3. Update `GOOGLE_WEB_CLIENT_ID` in `core/src/main/java/com/example/aero/core/Const.kt`

### 4. Configure Backend URL

Update the backend URL in `core/src/main/java/com/example/aero/core/Const.kt`:

```kotlin
const val URL = "YOUR_BACKEND_URL"
```

**Note**: The default backend URL points to a demo server. For production use, replace with your own backend implementation.

### 5. Build the Project

Open the project in Android Studio and let Gradle sync. Then:

```bash
./gradlew build
```

Or use Android Studio's Build > Make Project.

### 6. Run the Application

Connect an Android device or start an emulator, then:

```bash
./gradlew installDebug
```

Or click the Run button in Android Studio.

## Troubleshooting

### Build Errors

- **Gradle sync fails**: Make sure you're using JDK 17
- **Google services error**: Verify `google-services.json` is correctly placed in `app/` directory
- **Dependency resolution issues**: Clear Gradle cache: `./gradlew clean`

### Runtime Errors

- **Network errors**: Check that the backend URL is accessible
- **Authentication fails**: Verify Firebase configuration and Google Sign-In setup
- **Camera not working**: Ensure camera permissions are granted in device settings

## Project Structure

```
aero-airline-checkin/
├── app/                  # Main application module
├── auth/                 # Authentication module
├── boardingpass/         # Boarding pass generation
├── checkin/              # Check-in workflow
├── core/                 # Shared utilities and models
├── flight/               # Flight management
└── docs/                 # Documentation
```

## Development

### Running Tests

```bash
./gradlew test
```

### Code Style

This project follows standard Kotlin coding conventions. Format code using:
- Android Studio: `Ctrl+Alt+L` (Windows/Linux) or `Cmd+Option+L` (Mac)

## Additional Resources

- [Android Developer Guide](https://developer.android.com/)
- [Jetpack Compose Documentation](https://developer.android.com/jetpack/compose)
- [Firebase Android Setup](https://firebase.google.com/docs/android/setup)
