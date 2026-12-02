# Sonora Music

An Android music-distribution MVP for independent artists and listeners, built with Kotlin and Jetpack Compose.

## MVP scope

- Listener and artist entry points
- Browse and search a demo music catalog
- A simple in-app demo player interface
- Artist upload form (local prototype; no audio is uploaded yet)
- Firebase-ready Gradle dependencies and setup notes

## Requirements

- Android Studio (Koala or newer recommended)
- JDK 17
- Android SDK 35

## Build

Open this repository in Android Studio and sync Gradle. Or run:

```bash
./gradlew assembleDebug
```

A Gradle wrapper is not checked in yet; Android Studio can generate/download the matching Gradle distribution.

## Firebase setup

The project includes Firebase Authentication and Firestore dependencies but does not include credentials. Create a Firebase project, register the Android app with package `com.sonora.appsonora`, download `google-services.json` into `app/`, then enable the Google Services Gradle plugin in the root and app Gradle files before using Firebase services. Never commit private credentials.

The current screens use sample data and local UI state. Authentication, cloud storage, streaming, and persistent catalog publishing are not connected in this initial prototype.
