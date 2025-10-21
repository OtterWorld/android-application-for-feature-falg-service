# Feature Flag Android Client

An Android client application for interacting with a feature flag service, built with Kotlin and Jetpack Compose.

## Overview

This project provides:
- **Android Application**: A mobile app to view and interact with feature flags
- **Feature Flag SDK**: A reusable library for integrating feature flags into any Android app

Designed specifically for **Kotlin backend developers** learning Android development.

## Project Structure

```
.
├── app/                          # Main Android application
│   ├── src/main/
│   │   ├── java/com/featureflag/client/
│   │   │   ├── MainActivity.kt              # Main UI
│   │   │   ├── FeatureFlagApplication.kt    # App initialization
│   │   │   └── ui/theme/                    # Compose theme
│   │   └── res/                             # Resources (strings, layouts)
│   └── build.gradle.kts
│
├── featureflag-sdk/              # Reusable SDK library
│   ├── src/main/java/com/featureflag/sdk/
│   │   ├── FeatureFlagClient.kt             # Main SDK API
│   │   ├── model/FeatureFlag.kt             # Data models
│   │   ├── network/FeatureFlagApi.kt        # HTTP client
│   │   └── cache/FeatureFlagCache.kt        # Local cache
│   └── build.gradle.kts
│
├── docs/                         # Comprehensive documentation
│   ├── 01-android-basics-for-backend-devs.md
│   ├── 02-setup-development-environment.md
│   ├── 03-building-and-running.md
│   ├── 04-understanding-the-sdk.md
│   └── 05-creating-your-first-feature.md
│
├── build.gradle.kts              # Root build file
├── settings.gradle.kts           # Module configuration
└── README.md                     # This file
```

## Features

- ✅ Real-time feature flag updates from backend service
- ✅ Offline support with local caching
- ✅ Automatic refresh with configurable intervals
- ✅ Reactive UI updates using Kotlin Flow/StateFlow
- ✅ Modern UI with Jetpack Compose and Material 3
- ✅ Network logging for debugging
- ✅ Type-safe HTTP client using Ktor

## Quick Start

### Prerequisites

1. **Android Studio** (latest stable version)
2. **JDK 17** (bundled with Android Studio)
3. **Android SDK** with API levels 24-34
4. **Feature flag backend service** running

### Setup

1. **Clone the repository**:
   ```bash
   cd /Users/yg/IdeaProjects/android-application-for-feature-falg-service
   ```

2. **Open in Android Studio**:
   - Launch Android Studio
   - Click "Open"
   - Select this project directory

3. **Configure backend URL**:

   Edit `app/src/main/java/com/featureflag/client/FeatureFlagApplication.kt`:
   ```kotlin
   featureFlagClient = FeatureFlagClient.Builder(this)
       .baseUrl("http://10.0.2.2:8080") // Change to your backend URL
       .refreshInterval(300_000) // 5 minutes
       .enableLogging(true)
       .build()
   ```

   **Important URLs**:
   - Android Emulator → localhost: `http://10.0.2.2:PORT`
   - Physical device → computer: Use your computer's IP (e.g., `http://192.168.1.100:PORT`)

4. **Build and run**:
   ```bash
   ./gradlew installDebug
   ```

   Or click the Run button in Android Studio.

## Using the SDK

### Initialize the Client

```kotlin
class MyApplication : Application() {
    lateinit var featureFlagClient: FeatureFlagClient

    override fun onCreate() {
        super.onCreate()

        featureFlagClient = FeatureFlagClient.Builder(this)
            .baseUrl("http://10.0.2.2:8080")
            .refreshInterval(300_000) // 5 minutes
            .enableLogging(true)
            .build()

        featureFlagClient.initialize()
    }
}
```

### Check Feature Flags

```kotlin
// Simple check
val isEnabled = client.isFeatureEnabled("new-feature", defaultValue = false)

// Get full flag details
val flag = client.getFlag("new-feature")

// Reactive observation in Compose
@Composable
fun MyFeature(client: FeatureFlagClient) {
    val isEnabled by client.observeFlag("new-feature").collectAsState(initial = false)

    if (isEnabled) {
        NewFeatureUI()
    } else {
        OldFeatureUI()
    }
}
```

### Manual Refresh

```kotlin
lifecycleScope.launch {
    client.refresh()
        .onSuccess { /* Flags updated */ }
        .onFailure { error -> /* Handle error */ }
}
```

## Building

```bash
# Build debug APK
./gradlew assembleDebug

# Install on device
./gradlew installDebug

# Run tests
./gradlew test

# Clean build
./gradlew clean
```

## Technology Stack

- **Language**: Kotlin
- **UI Framework**: Jetpack Compose with Material 3
- **HTTP Client**: Ktor Client (Android engine)
- **Serialization**: Kotlinx Serialization
- **Async**: Kotlin Coroutines + Flow
- **Build System**: Gradle (Kotlin DSL)
- **Minimum SDK**: 24 (Android 7.0)
- **Target SDK**: 34 (Android 14)

## Documentation

This project includes comprehensive documentation for backend developers new to Android:

1. **[Android Basics for Backend Developers](docs/01-android-basics-for-backend-devs.md)**
   - Key differences from backend development
   - Android project structure
   - Threading model, lifecycle, and core concepts

2. **[Setup Development Environment](docs/02-setup-development-environment.md)**
   - Installing Android Studio
   - Setting up emulators
   - Connecting to backend services

3. **[Building and Running](docs/03-building-and-running.md)**
   - Build system overview
   - Running and debugging
   - Common issues and solutions

4. **[Understanding the SDK](docs/04-understanding-the-sdk.md)**
   - SDK architecture
   - Network layer, caching, and state management
   - Usage patterns and best practices

5. **[Creating Your First Feature](docs/05-creating-your-first-feature.md)**
   - Step-by-step feature implementation
   - Testing and debugging
   - Advanced patterns

## Development Workflow

1. **Start your backend service**:
   ```bash
   # In your backend project
   ./gradlew bootRun
   ```

2. **Run the Android app**:
   ```bash
   ./gradlew installDebug
   ```

3. **View logs**:
   - Open Logcat in Android Studio
   - Filter by `com.featureflag.client`

4. **Make changes and rebuild**:
   - Edit code
   - Android Studio rebuilds automatically
   - Or run `./gradlew installDebug` again

## Debugging

### Network Issues

1. Enable logging in `FeatureFlagApplication.kt`:
   ```kotlin
   .enableLogging(true)
   ```

2. Check Logcat for network requests

3. Test backend connectivity:
   ```bash
   adb shell
   curl http://10.0.2.2:8080/api/flags
   ```

### Common Issues

- **Can't connect to backend**: Ensure you're using `10.0.2.2` for emulator or your computer's IP for physical device
- **App crashes on launch**: Check Logcat for stack traces
- **Flags not updating**: Tap the refresh button or check auto-refresh interval

## Testing

```bash
# Unit tests
./gradlew test

# Instrumentation tests (requires device/emulator)
./gradlew connectedAndroidTest
```

## Contributing

When making changes:
1. Follow existing code style (Kotlin official style)
2. Add tests for new features
3. Update documentation as needed
4. Test on both emulator and physical device

## License

[Add your license here]

## Contact

[Add your contact information here]
