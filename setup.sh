#!/bin/bash
# Weight Tracker - Environment Setup Script
# Run this script to install required tools for Android development

set -e

echo "=== Weight Tracker Environment Setup ==="

# Check for Java
check_java() {
    if command -v java &> /dev/null; then
        JAVA_VERSION=$(java -version 2>&1 | head -n 1)
        echo "✓ Java found: $JAVA_VERSION"
        return 0
    else
        echo "✗ Java not found"
        echo "  Install with: brew install openjdk@17"
        echo "  Or download from: https://adoptium.net/"
        return 1
    fi
}

# Check for Android SDK
check_android_sdk() {
    if [ -d "$HOME/Library/Android/sdk" ]; then
        echo "✓ Android SDK found at $HOME/Library/Android/sdk"
        return 0
    else
        echo "✗ Android SDK not found"
        echo "  Install Android Studio: https://developer.android.com/studio"
        echo "  Android Studio includes the SDK"
        return 1
    fi
}

# Generate Gradle wrapper if gradle is available
generate_wrapper() {
    if command -v gradle &> /dev/null; then
        echo "Generating Gradle wrapper..."
        gradle wrapper --gradle-version 8.2
        echo "✓ Gradle wrapper generated"
        return 0
    else
        echo "ℹ Gradle not installed - open project in Android Studio to generate wrapper"
        return 1
    fi
}

check_java
check_android_sdk
generate_wrapper

echo ""
echo "=== Setup Complete ==="
echo "Next steps:"
echo "1. Open this project in Android Studio (File → Open → select weightCalculator folder)"
echo "2. Wait for Gradle sync"
echo "3. Connect a device or start emulator"
echo "4. Click Run"
