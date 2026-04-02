# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project Overview

FluxList is an Android app built with Kotlin and Jetpack Compose (Material 3). Single-module project (`app`), package `com.garsontech.fluxlist`. Currently in early scaffold stage.

## 📱 Mobile Development Rules
- **Concurrent Development:** All operations (UI, ViewModel, Backend) must be developed in parallel [1].
- **Component Based:** Create UI screens in isolation within `features/` directory [1].
- **Build First:** Always verify changes with `./gradlew assembleDebug` before finalization [1, 15].

## Build & Development Commands

```bash
./gradlew assembleDebug          # Build debug APK
./gradlew installDebug           # Install to connected device/emulator
./gradlew test                   # Run unit tests
./gradlew connectedAndroidTest   # Run instrumented tests (requires device/emulator)
./gradlew lint                   # Run Android lint
./gradlew clean                  # Clean build
```

Run a single unit test class:
```bash
./gradlew test --tests "com.garsontech.fluxlist.ExampleUnitTest"
```

## Build Configuration

- **Gradle:** 9.3.1 with Kotlin DSL
- **AGP:** 9.1.0
- **Kotlin:** 2.2.10
- **Min SDK:** 26 (Android 8.0) / **Target SDK:** 36
- **Java compatibility:** 11
- **Dependency versions:** managed in `gradle/libs.versions.toml`

## 🏗️ Architecture & Tech Stack
- **Architecture:** MVVM or MVI (Clean Architecture).
- **UI:** Jetpack Compose, Material Design 3.
- **Language:** Kotlin.
- **Async:** Kotlin Coroutines & Flow.
- **DI:** Hilt.
- **Networking:** Retrofit + OkHttp.
- **Local DB:** Room.

## 📝 Coding Standards
- Use `data class` for models.
- Prefer Compose functions over XML.
- Use `ViewModel` for state management and UI logic.
- Use `Flow` for reactive UI updates.
- Keep components small and reusable.

## 🛠️ Project Structure
- `/app/src/main/java/com/example/app/`
    - `/ui` - Compose screens and themes
    - `/data` - Repositories and DAO
    - `/domain` - Models and use cases
    - `/di` - Hilt modules

## 🤖 Claude Instructions
- When adding dependencies, check `app/build.gradle.kts`.
- Always generate unit tests for new ViewModels [1].
- Use `androidx.compose.ui.tooling.preview` for UI previews.
