# Architecture Documentation

## Overview

Aero follows **Clean Architecture** principles with a **multi-module** structure. Each module represents a distinct feature or layer, promoting separation of concerns, testability, and scalability.

## Module Structure

### `:app` - Application Module
**Purpose**: Application entry point and global navigation

**Responsibilities**:
- Application initialization
- Hilt setup
- Single Activity host
- Global navigation graph
- Dependency coordination between modules

**Key Components**:
- `MainActivity.kt` - Single activity host
- `MyApplication.kt` - Application class with Hilt
- `AeroNavGraph.kt` - Compose navigation setup
- `AeroDestination.kt` - Type-safe navigation routes

**Dependencies**: All feature modules (auth, flight, checkin, boardingpass)

---

### `:core` - Foundation Module
**Purpose**: Shared utilities, networking, and base models

**Responsibilities**:
- Retrofit configuration
- OkHttp interceptors and authenticators
- JWT token management
- DataStore for secure storage
- Shared UI components
- Common models and entities
- Firebase Cloud Messaging

**Key Components**:
```
core/
├── di/
│   ├── NetworkModule.kt       # Retrofit, OkHttp DI
│   └── DataStoreModule.kt     # DataStore DI
├── retrofit/
│   ├── AuthInterceptor.kt     # JWT token attachment
│   └── AuthAuthenticator.kt   # Token refresh on 401
├── entity/
│   ├── Trip.kt                # Core trip model
│   └── AuthResponse.kt        # Common auth response
├── ui/
│   ├── AeroTopBar.kt          # Reusable top bar
│   ├── StatusPill.kt          # Status indicator component
│   └── CommonComponents.kt    # Shared UI elements
├── util/
│   ├── TokenManager.kt        # Token CRUD operations
│   ├── FcmService.kt          # FCM message handling
│   └── NetworkUtils.kt        # Network helpers
└── Const.kt                   # Application constants
```

**Dependencies**: None (foundation module)

---

### `:auth` - Authentication Module
**Purpose**: User authentication and identity management

**Responsibilities**:
- Email/password authentication
- Google Sign-In integration
- Biometric authentication
- Token management (login/register/logout)
- User profile data

**Architecture Layers**:
```
auth/
├── ui/
│   ├── LoginScreen.kt         # Login UI
│   ├── RegisterScreen.kt      # Registration UI
│   └── BiometricPrompt.kt     # Biometric UI
├── viewmodel/
│   └── AuthViewModel.kt       # UI state management
├── repository/
│   └── AuthRepository.kt      # Data operations
├── retrofit/
│   └── AuthApi.kt             # API endpoints
├── entity/
│   ├── LoginRequest.kt        # Login payload
│   ├── RegistrationRequest.kt # Register payload
│   └── AuthResponse.kt        # Auth response
├── util/
│   ├── BiometricManager.kt    # Biometric helpers
│   └── GoogleAuthHelper.kt    # Google Sign-In helpers
└── di/
    └── AuthModule.kt          # Auth DI setup
```

**Flow**:
```
UI → ViewModel → Repository → API
                              ↓
                         TokenManager (core)
                              ↓
                         DataStore (core)
```

**Dependencies**: `:core`

---

### `:flight` - Flight Management Module
**Purpose**: Flight search, trip management, and caching

**Responsibilities**:
- Flight lookup by booking reference
- Trip list and details
- Local caching (Room)
- Background synchronization
- Trip status monitoring

**Architecture Layers**:
```
flight/
├── ui/
│   ├── FlightSearchScreen.kt  # Search interface
│   ├── TripListScreen.kt      # User trips
│   └── TripDetailScreen.kt    # Trip info
├── viewmodel/
│   ├── FlightViewModel.kt     # Search state
│   └── TripViewModel.kt       # Trip state
├── repository/
│   └── FlightRepository.kt    # API + Room
├── retrofit/
│   └── FlightApi.kt           # Flight endpoints
├── entity/
│   ├── Flight.kt              # Flight model
│   └── BookingRequest.kt      # Search request
├── database/
│   ├── TripDao.kt             # Room DAO
│   └── FlightDatabase.kt      # Room database
├── workmanager/
│   └── FlightSyncWorker.kt    # Background sync
└── di/
    └── FlightModule.kt        # Flight DI
```

**Data Flow**:
```
Online:  API → Repository → Room → ViewModel → UI
Offline: Room → Repository → ViewModel → UI
Background: WorkManager → API → Room
```

**Dependencies**: `:core`

---

### `:checkin` - Check-in Workflow Module
**Purpose**: Multi-step check-in process

**Responsibilities**:
- Passport OCR scanning
- Identity verification
- Interactive seat selection
- Baggage declaration
- Special assistance requests
- Check-in submission
- Offline check-in queuing

**Architecture Layers**:
```
checkin/
├── ui/
│   ├── PassportScanScreen.kt    # OCR camera
│   ├── PassengerInfoScreen.kt   # Verification
│   ├── SeatSelectionScreen.kt   # Seat map
│   ├── ExtrasScreen.kt          # Baggage/assistance
│   └── components/
│       └── SeatMapView.kt       # Interactive seat grid
├── viewmodel/
│   ├── CheckinViewModel.kt      # Check-in flow state
│   └── SeatViewModel.kt         # Seat selection state
├── repository/
│   └── CheckinRepository.kt     # Check-in operations
├── retrofit/
│   └── CheckinApi.kt            # Check-in endpoints
├── entity/
│   ├── CheckinRequest.kt        # Check-in payload
│   ├── Seat.kt                  # Seat model
│   └── PassportData.kt          # OCR result
├── util/
│   ├── MrzParser.kt             # Passport MRZ parsing
│   └── CameraManager.kt         # CameraX helpers
├── workmanager/
│   └── AeroSyncWorker.kt        # Offline sync
└── di/
    └── CheckinModule.kt         # Checkin DI
```

**Check-in Flow**:
```
1. Scan Passport (ML Kit OCR)
   ↓
2. Verify Passenger Info
   ↓
3. Select Seat (Interactive Map)
   ↓
4. Add Extras (Bags, Assistance)
   ↓
5. Submit Check-in
   ↓
6. Generate Boarding Pass
```

**Dependencies**: `:core`, `:flight`

---

### `:boardingpass` - Boarding Pass Module
**Purpose**: Digital boarding pass generation and display

**Responsibilities**:
- Boarding pass data retrieval
- QR code generation
- PDF export
- Offline storage
- Calendar integration
- Pass updates (gate changes)

**Architecture Layers**:
```
boardingpass/
├── ui/
│   ├── BoardingPassScreen.kt    # Pass display
│   └── components/
│       ├── QrCodeView.kt        # QR code component
│       └── PassInfoCard.kt      # Info display
├── viewmodel/
│   └── BoardingPassViewModel.kt # Pass state
├── repository/
│   └── BoardingPassRepository.kt# Pass operations
├── retrofit/
│   └── BoardingPassApi.kt       # Pass endpoints
├── entity/
│   └── BoardingPass.kt          # Pass model
├── util/
│   ├── QrCodeGenerator.kt       # ZXing QR generation
│   ├── PdfGenerator.kt          # PDF creation
│   └── CalendarHelper.kt        # Calendar events
└── di/
    └── BoardingPassModule.kt    # Pass DI
```

**Data Flow**:
```
API → Repository → ViewModel → UI
        ↓
    QR Generator → Display
        ↓
    PDF Generator → Export/Share
```

**Dependencies**: `:core`, `:flight`

---

## Cross-Cutting Concerns

### Dependency Injection (Hilt)

Each module has its own `di/` package with Hilt modules:

```kotlin
@Module
@InstallIn(SingletonComponent::class)
object AuthModule {
    @Provides
    @Singleton
    fun provideAuthApi(retrofit: Retrofit): AuthApi {
        return retrofit.create(AuthApi::class.java)
    }
    
    @Provides
    @Singleton
    fun provideAuthRepository(
        api: AuthApi,
        tokenManager: TokenManager
    ): AuthRepository {
        return AuthRepository(api, tokenManager)
    }
}
```

### Navigation

Type-safe navigation using sealed class:

```kotlin
sealed class AeroDestination(val route: String) {
    object Login : AeroDestination("login")
    object FlightSearch : AeroDestination("flight_search")
    data class TripDetail(val tripId: String) : 
        AeroDestination("trip/{tripId}") {
        fun createRoute(tripId: String) = "trip/$tripId"
    }
}
```

### State Management

Consistent UiState pattern across modules:

```kotlin
sealed interface UiState<out T> {
    object Idle : UiState<Nothing>
    object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}
```

### Error Handling

Centralized error handling in repositories:

```kotlin
suspend fun <T> safeApiCall(
    apiCall: suspend () -> T
): Result<T> = try {
    Result.success(apiCall())
} catch (e: HttpException) {
    Result.failure(ApiException(e.code(), e.message()))
} catch (e: IOException) {
    Result.failure(NetworkException("Network error"))
}
```

---

## Data Flow

### Online Request
```
UI → ViewModel → Repository → API
                     ↓
                   Cache (Room)
                     ↓
                 DataStore
```

### Offline Request
```
UI → ViewModel → Repository → Cache (Room)
```

### Background Sync
```
WorkManager → Repository → API
                  ↓
              Update Cache
                  ↓
            Notify UI (if active)
```

---

## Authentication Flow

### Login
```
1. User enters credentials
2. ViewModel calls repository.login()
3. Repository calls API
4. API returns access + refresh tokens
5. TokenManager saves to DataStore
6. UI navigates to home
```

### Authenticated Request
```
1. Repository makes API call
2. AuthInterceptor attaches Bearer token
3. API processes request
4. Response returned
```

### Token Refresh (on 401)
```
1. Request fails with 401
2. AuthAuthenticator intercepts
3. Calls refresh endpoint with refresh token
4. Gets new access token
5. Updates DataStore
6. Retries original request
7. Returns response
```

---

## Testing Strategy

### Unit Tests
- ViewModels: State transitions, business logic
- Repositories: Data operations, error handling
- Utilities: Parsers, generators, helpers

### Integration Tests
- Repository + API: Network layer
- Repository + Room: Database operations

### UI Tests
- Compose tests: Screen rendering, user interactions
- Navigation tests: Route handling

---

## Performance Optimizations

### Memory
- LazyColumn for lists
- Coil for image loading with caching
- Flow for reactive streams

### Network
- Response caching with OkHttp
- Request debouncing in search
- Compression enabled

### Database
- Indexes on frequently queried columns
- Transactions for batch operations
- Background queries with coroutines

---

## Future Architecture Improvements

- [ ] Use case layer between ViewModel and Repository
- [ ] Domain models separate from data models
- [ ] Paging 3 for large lists
- [ ] More comprehensive error types
- [ ] Feature flags for A/B testing
- [ ] Analytics integration
- [ ] Modularize by layer (data, domain, presentation)

---

This architecture supports:
- ✅ Separation of concerns
- ✅ Independent module testing
- ✅ Feature isolation
- ✅ Scalability
- ✅ Maintainability
- ✅ Offline-first design
- ✅ Modern Android best practices
