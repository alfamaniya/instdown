# InstDown

An educational Android application for learning modern Android development through a modular media-downloader project.

## Goals
- Build a polished Android interface with Kotlin and Jetpack Compose.
- Learn navigation, state management, permissions, networking, background work, and local file management.
- Support Persian and English from the first UI implementation, with RTL/LTR behavior handled correctly.
- Download media directly on the device; no InstDown-operated proxy or download backend.
- Begin with openly accessible, explicitly permitted test media. Instagram-specific support will remain an isolated experimental integration and must respect access controls, platform terms, copyright, and privacy.
- Keep features modular and decisions documented in this repository.

## Current foundation
The repository contains a single-module Android application skeleton using Kotlin and Jetpack Compose. The initial home screen is a placeholder; download functionality has not been implemented.

## Build
Open the project in Android Studio or run:

```bash
./gradlew assembleDebug
```

On Windows PowerShell:

```powershell
.\gradlew.bat assembleDebug
```

The debug APK is generated at `app/build/outputs/apk/debug/app-debug.apk`.

## Documentation
- [Project plan](docs/PROJECT_PLAN.md)
- [Architecture](docs/ARCHITECTURE.md)
- [Build toolchain](docs/TOOLCHAIN.md)
- [AI and contributor instructions](AI_INSTRUCTIONS.md)

## Initial technical direction
Kotlin, Android, Jetpack Compose, Gradle, local-first storage, direct device networking, and Android localization resources for Persian and English. Pinned versions are listed in [Build toolchain](docs/TOOLCHAIN.md).
