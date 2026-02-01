# Weight Tracker

A modern Android weight tracking app built with Kotlin and Jetpack Compose. Track your weight, view history with change indicators, and set personal goals.

## Features

- **Dashboard** – View current weight and quick access to add entries, view history, and settings
- **Weight Entry** – Add new weight entries with date picker, custom keypad, and unit selection (lbs/kg)
- **History** – Scrollable list of all entries with date, weight, and change from previous entry
- **Settings** – Personal goals (goal weight, target date, gender, height) and app preferences (units, notifications)

## Environment Setup

### 1. Install Java Development Kit (JDK 17)

**Required:** Android Gradle Plugin 8.2 works best with JDK 17. JDK 25+ may cause build issues.

**macOS (using Homebrew):**
```bash
brew install openjdk@17
```

Add to your shell profile (`~/.zshrc` or `~/.bash_profile`):
```bash
export JAVA_HOME="/opt/homebrew/opt/openjdk@17/libexec/openjdk.jdk/Contents/Home"
export PATH="$JAVA_HOME/bin:$PATH"
```

**Or download from:** https://adoptium.net/ (choose Temurin 17 LTS)

### 2. Install Android Studio

1. Download [Android Studio](https://developer.android.com/studio) (includes Android SDK and emulator)
2. During setup, ensure you install:
   - Android SDK
   - Android SDK Platform
   - Android Virtual Device (AVD)

### 3. Set Environment Variables

Add to `~/.zshrc`:
```bash
export ANDROID_HOME=$HOME/Library/Android/sdk
export PATH=$PATH:$ANDROID_HOME/emulator
export PATH=$PATH:$ANDROID_HOME/platform-tools
```

### 4. Open in Android Studio

**Recommended:** Open this project in Android Studio. It will:
- Download the Gradle wrapper if missing
- Sync dependencies
- Set up the build environment

## Building & Running

### Option A: Using Android Studio (Recommended)

1. Open the project in Android Studio: **File → Open** → select the `weightCalculator` folder
2. Wait for Gradle sync to complete
3. Connect an Android device or start an emulator
4. Click **Run** (green play button)

### Option B: Command Line

```bash
# Build debug APK
./gradlew assembleDebug

# Install and run on connected device
./gradlew installDebug

# Run tests
./gradlew test
```

The APK will be at: `app/build/outputs/apk/debug/app-debug.apk`

## Data Storage

This app uses **SharedPreferences** for persistence (no SQLite):
- Weight entries are stored as JSON
- User preferences (goals, units, notifications) are saved in the same store

## Requirements

- **minSdk:** 24 (Android 7.0)
- **targetSdk:** 34 (Android 14)
- **Kotlin:** 1.9.20
- **Jetpack Compose** with Material 3

## Project Structure

```
app/src/main/java/com/weighttracker/app/
├── data/           # Models, repository, SharedPreferences
├── ui/
│   ├── components/ # Reusable UI (TopBar, BottomNav, buttons)
│   ├── navigation/ # NavHost, routes
│   ├── screens/    # Dashboard, WeightEntry, History, Settings
│   └── theme/      # Colors, Material theme
├── MainActivity.kt
└── WeightTrackerApp.kt
```

## Excluded Features (per requirements)

- **Camera support** – Progress photos are not implemented
- **SQLite** – Data is persisted with SharedPreferences + JSON instead
