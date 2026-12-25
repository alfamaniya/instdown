# InstDown — Build Toolchain

Pinned toolchain. Keep versions explicit and upgrade the build toolchain as a coordinated change followed by a verified clean build.

| Component | Version |
|---|---:|
| JDK | 17 |
| Gradle Wrapper | 8.14.3 |
| Android Gradle Plugin | 8.13.2 |
| Kotlin | 2.5.0 (stable) |
| Compose Compiler Gradle plugin | 2.5.0 |
| Android compile SDK | 36 |
| Android target SDK | 36 |
| Android minimum SDK | 26 (provisional) |
| Compose BOM | 2026.12.00 (stable) |
| Material 3 | BOM-managed (stable 1.5.0) |
| AndroidX Core | 1.20.0 |
| AndroidX Activity Compose | 1.13.1 |
| Material Icons | BOM-managed |

## Compatibility
The Gradle wrapper, Android Gradle Plugin, Kotlin Gradle plugin, and Compose compiler plugin form a coordinated build toolchain. Do not upgrade one in isolation without checking the official compatibility matrix and running a clean build. Kotlin 2.5.0 is the selected stable release; newer beta versions are intentionally excluded.

Compose libraries are managed through the stable Compose BOM so their versions remain aligned. Do not add independent Compose artifact versions unless a documented compatibility reason requires an override.

## Application identity
- Namespace: com.alfamaniya.instdown
- Application ID: com.alfamaniya.instdown

Minimum SDK 26 is an initial engineering choice, not a permanent product constraint. Revisit it before relying on APIs that require a newer Android release.

## Build locally
Open the repository in Android Studio, allow Gradle sync, then run:

```bash
./gradlew assembleDebug
```

On Windows PowerShell:

```powershell
.\gradlew.bat assembleDebug
```

The debug APK is written to app/build/outputs/apk/debug/app-debug.apk.

## CI
GitHub Actions is manual-only (workflow_dispatch) and builds from main. Run it from Actions → Android CI → Run workflow. The artifact name is instdown-debug-apk.
