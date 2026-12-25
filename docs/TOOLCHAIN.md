# InstDown — Build Toolchain

Pinned, stable toolchain. Versions are verified against official release information and must be upgraded as a coordinated set followed by a clean build.

| Component | Version |
|---|---:|
| JDK | 17 |
| Gradle Wrapper | 9.9.4 |
| Android Gradle Plugin | 9.5.0 |
| Kotlin Gradle Plugin | 2.5.0 (stable; built-in Kotlin opted out to pin this version explicitly) |
| Compose Compiler Gradle plugin | 2.5.0 |
| Android compile SDK | 37 |
| Android target SDK | 36 |
| Android minimum SDK | 26 (provisional) |
| Compose BOM | 2026.12.00 (stable) |
| Compose Material 3 | BOM-managed 1.5.0 |
| AndroidX Core KTX | 1.19.1 |
| AndroidX Activity Compose | 1.13.1 |
| Material Icons | BOM-managed |

## Compatibility decisions

- AGP 9.5.0 supports Android API 37 and requires Gradle 9.6.0 or newer. This project uses stable Gradle 9.9.4.
- JDK 17 is the required/default JDK for this AGP line.
- Kotlin 2.5.0 is the latest stable Kotlin release at this baseline. Built-in Kotlin is opted out so the project can pin Kotlin and Compose compiler plugins together at 2.5.0.
- Compose libraries are aligned through the stable Compose BOM. Do not assign independent versions to BOM-managed Compose artifacts.
- compileSdk is 37 to satisfy current stable Compose and AndroidX dependency metadata. targetSdk remains 36 as a deliberate runtime-behavior decision; raising targetSdk is separate.

## Dependency management

All plugin and library versions are centralized in gradle/libs.versions.toml. Use the version catalog for new dependencies. Avoid dynamic versions and pre-release artifacts unless explicitly approved.

## Application identity

- Namespace: com.alfamaniya.instdown
- Application ID: com.alfamaniya.instdown

Minimum SDK 26 is an initial engineering choice, not a permanent product constraint.

## Build locally

Run ./gradlew clean assembleDebug (Windows PowerShell: .\gradlew.bat clean assembleDebug). The debug APK is written to app/build/outputs/apk/debug/app-debug.apk.

## CI

GitHub Actions is manual-only (workflow_dispatch) and builds from main. Run it from Actions → Android CI → Run workflow. The artifact name is instdown-debug-apk.
