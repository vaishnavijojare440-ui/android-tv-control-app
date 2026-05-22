# ANTI-GRAVITY OS REMOTE

A production-ready Android TV Remote application with cyberpunk holographic glassmorphism aesthetics, AI-powered smart features, and real-time device communication.

## Architecture

```
┌──────────────────────────────────────────────────┐
│                    UI Layer                       │
│  Compose Screens  ←→  ViewModels (StateFlow)     │
│  Cyberpunk Theme  │  Hilt-injected deps          │
├──────────────────────────────────────────────────┤
│                 Domain Layer                      │
│  Models: TvDevice, ConnectionState, AI models    │
├──────────────────────────────────────────────────┤
│                  Data Layer                       │
│  Repositories  ←→  Room Database                 │
│  Discovery     ←→  NSD / mDNS                    │
│  WebSocket     ←→  Android TV Remote Protocol    │
│  Pairing       ←→  AES-256 encrypted handshake   │
│  Cast          ←→  Google Cast SDK               │
├──────────────────────────────────────────────────┤
│               Security Layer                      │
│  Biometric Auth  │  AES-256 Encryption            │
│  SecurePrefs     │  Network Security Config       │
└──────────────────────────────────────────────────┘
```

## Tech Stack

| Layer | Technology |
|-------|-----------|
| Language | Kotlin 1.9+ |
| UI | Jetpack Compose + Material 3 |
| Architecture | MVVM + Clean Architecture |
| DI | Hilt |
| Async | Coroutines + Flow |
| Database | Room |
| Network | OkHttp WebSocket, NSD/mDNS |
| Cast | Google Cast SDK |
| Security | AES-256, BiometricPrompt, DataStore |
| Analytics | Firebase |
| Animation | Lottie |

## Project Structure

```
app/src/main/java/com/antigravity/os/remote/
├── AntiGravityApplication.kt          # @HiltAndroidApp entry point
├── cast/
│   └── CastOptionsProvider.kt         # Google Cast configuration
├── data/
│   ├── local/
│   │   ├── AntiGravityDatabase.kt     # Room database
│   │   ├── dao/Daos.kt                # Room DAOs
│   │   └── entity/Entities.kt         # Room entities
│   ├── network/
│   │   ├── discovery/
│   │   │   └── DeviceDiscoveryManager.kt  # NSD/mDNS scanner
│   │   ├── pairing/
│   │   │   └── PairingManager.kt      # Secure pairing handshake
│   │   └── websocket/
│   │       └── WebSocketManager.kt    # Real-time TV comms
│   └── repository/
│       └── Repositories.kt            # Device & AI repos
├── di/
│   └── AppModule.kt                   # Hilt DI module
├── domain/model/
│   ├── TvDevice.kt                    # Device model + commands
│   └── ConnectionState.kt             # Connection & AI models
├── security/
│   ├── EncryptionManager.kt           # AES-256 encryption
│   ├── BiometricAuthManager.kt        # Fingerprint/face auth
│   └── SecurePreferences.kt           # Encrypted DataStore
├── service/
│   ├── TvRemoteControlService.kt      # Foreground remote service
│   ├── DeviceDiscoveryService.kt      # Background discovery
│   └── WebSocketConnectionService.kt  # Persistent connection
└── ui/
    ├── components/
    │   └── CyberpunkComponents.kt     # NeoButton, D-Pad, GlowCard
    ├── navigation/
    │   ├── NavRoutes.kt               # Type-safe route definitions
    │   └── AntiGravityNavGraph.kt     # NavHost + screen registration
    ├── screens/
    │   ├── splash/                    # Animated splash screen
    │   ├── onboarding/                # Feature carousel
    │   ├── discovery/                 # TV device scanner
    │   ├── pairing/                   # PIN/passcode pairing
    │   ├── remote/                    # Main dashboard
    │   ├── gesture/                   # Touchpad + air mouse
    │   ├── voice/                     # Voice assistant
    │   ├── settings/                  # Preferences & devices
    │   └── ai/                        # AI routines & insights
    ├── theme/
    │   ├── Color.kt                   # Cyberpunk color palette
    │   ├── Type.kt                    # Typography
    │   └── Theme.kt                   # Material 3 dark theme
    └── MainActivity.kt                # Single-activity host
```

## Key Features

### Remote Control
- **D-Pad** navigation (up/down/left/right/enter)
- **Media controls** (play, pause, stop, rewind, fast-forward)
- **Volume & mute** control
- **Power** (on, off, sleep)
- **Home & Back** buttons
- **Assistant** button integration
- **Keyboard** text input
- **App launcher** with quick app drawer

### Advanced Input
- **Touchpad** with gesture detection (swipe, tap, pinch)
- **Air mouse** mode using device gyroscope
- **Voice commands** with keyword inference

### AI Smart Features
- **Behavior learning** — tracks usage patterns
- **Smart routines** — time/event-based automation
- **Contextual suggestions** — time-of-day recommendations
- **Voice behavior analytics** — top commands, peak hours

### Discovery & Connection
- **mDNS / NSD** device discovery on local WiFi
- **IP range scanning** for non-NSD devices
- **WebSocket** real-time bidirectional communication
- **Google Cast** integration
- **Auto-reconnect** with keep-alive

### Security
- **AES-256** encryption for pairing keys and session tokens
- **Biometric lock** (fingerprint / face)
- **Encrypted DataStore** preferences
- **Network security config** with cert pinning
- **Secure pairing** with PIN exchange

## Screens

| # | Screen | Description |
|---|--------|-------------|
| 1 | Splash | Animated holographic ring loader |
| 2 | Onboarding | Feature carousel (3 pages) |
| 3 | Discovery | mDNS scanner + paired device list |
| 4 | Pairing | PIN entry + animated pairing states |
| 5 | Remote Dashboard | D-Pad, media, volume, quick apps |
| 6 | Gesture Control | Touchpad + air mouse toggle |
| 7 | Voice Assistant | Speech recognition + waveform |
| 8 | Settings | Preferences, device management |
| 9 | AI Automation | Routines, suggestions, analytics |

## Build

```bash
# Clone the repository
git clone <repo-url>
cd android-tv-controll

# Build with Gradle
./gradlew assembleDebug

# Run tests
./gradlew test

# Generate signed APK
./gradlew assembleRelease
```

## Minimum Requirements

- Android 8.0 (API 26)+
- Kotlin 1.9+
- Gradle 8.2+
- Android Gradle Plugin 8.2+

## License

Proprietary — All rights reserved.