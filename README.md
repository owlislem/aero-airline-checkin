# Aero Airline - Android Mobile App

A high-performance, modern Android application for airline check-in, built with Kotlin, Jetpack Compose, and Hilt.

## 🏗 Architecture & Code Structure

The application is built using **Clean Architecture** principles and a **Multi-module** modularity strategy.

### 📦 Modular Design
-   **`:app`**: Main entry point. Handles application-level initialization and global navigation graph.
-   **`:core`**: The foundational module. Contains the base `Trip` entity, shared UI components (`AeroTopBar`, `StatusPill`), and networking logic (Retrofit, JWT handling).
-   **`:auth`**: Dedicated to user identity. Implements Email/Password login, Google Authentication via Credential Manager, and Biometric verification.
-   **`:flight`**: Manages flight lookup, trip persistence, and the main flight hub UI.
-   **`:checkin`**: Handles the complex multi-step check-in process (Passport OCR, Seat selection, Extras).
-   **`:boardingpass`**: Responsible for generating and displaying the digital boarding pass, including QR codes and PDF export.

## 🧭 Navigation System

The app follows the **Single Activity** pattern using **Compose Navigation**.
-   **`AeroDestination`**: A centralized sealed class defining all routes and type-safe argument builders.
-   **`AeroNavGraph`**: Monitors the global authentication state. It automatically redirects users to the Login screen if they are logged out, or to the Flight Lookup screen once authenticated.

## 🔐 Security & Token Management (TP_ROOM Pattern)

Aero implements a production-grade authentication system:
-   **JWT Dual Tokens**: Uses an **Access Token** for short-term authorization and a **Refresh Token** for automated session renewal.
-   **`AuthInterceptor`**: An OkHttp interceptor that automatically attaches the `Bearer` token to every request, except for public endpoints (`auth`, `refresh`).
-   **`AuthAuthenticator`**: A robust authenticator that detects `401 Unauthorized` errors. It automatically calls the refresh endpoint to get a new Access Token and retries the original request seamlessly.
-   **Secure Storage**: Tokens and user data are stored in **Jetpack DataStore**, providing a fast, transactional, and modern alternative to SharedPreferences.

## 🔄 Offline Mode & Synchronization

The app is built with an **Offline-First** mindset:
-   **Local Caching (Room)**: Every trip or booking retrieved from the server is saved in a local SQLite database.
-   **WorkManager Integration**:
    -   **`FlightSyncWorker`**: Periodically synchronizes flight updates (gate changes, boarding times) in the background.
    -   **`AeroSyncWorker`**: Gathers all "pending" check-ins completed while the device was offline and pushes them to the server as soon as internet connectivity is restored.
-   **PDF Generation**: Boarding passes are generated locally using the `PdfDocument` API, ensuring they are always accessible, even without data coverage.

## 🎫 Key Features

-   **Passport OCR**: Uses **Google ML Kit** to scan the Machine Readable Zone (MRZ) of passports, ensuring data accuracy and speed.
-   **Interactive Seat Map**: Dynamic visualization of available, occupied, and premium seats.
-   **Biometrics**: Native integration of Fingerprint/Face authentication for secure access.
-   **Notifications**: Integrated with **Firebase Cloud Messaging (FCM)** for real-time check-in confirmation and flight alerts.

## 🛠 Tech Stack
-   **Language**: Kotlin
-   **UI**: Jetpack Compose
-   **DI**: Hilt (`hiltViewModel()`)
-   **Database**: Room
-   **Networking**: Retrofit & OkHttp
-   **Threading**: Coroutines & Flow
-   **Build System**: Gradle Kotlin DSL with Version Catalog (`libs.versions.toml`)
