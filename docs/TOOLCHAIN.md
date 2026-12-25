# InstDown — Build Toolchain

Pinned stable toolchain. Versions are selected from official release information and must be upgraded as a coordinated set followed by a clean build.

| Component | Version |
|---|---:|
| JDK | 17 |
| Gradle Wrapper | 9.9.4 |
| Android Gradle Plugin | 9.5.3 |
| Built-in Kotlin / Kotlin Gradle Plugin | 2.2.10 |
| Compose Compiler Gradle plugin | 2.2.10 |
| Android compile SDK | 37.1 (minor API level 1) |
| Android target SDK | 36 |
| Android minimum SDK | 26 (provisional) |
| Compose BOM | 2026.12.00 |
| Compose Material 3 | BOM-managed |
| AndroidX Core KTX | 1.19.1 |
| AndroidX Activity Compose | 1.13.1 |
| Material Icons | BOM-managed |

## Compatibility decisions

- AGP 9.5.3 is the stable AGP release selected for this build. AGP 9.6.0 was not selected because it is not yet a stable release; using it as a stable pinned dependency caused plugin resolution to fail.
- AGP 9.5 requires Gradle 9.6.0 or newer. The project uses Gradle 9.9.4.
- JDK 17 is the required/default JDK for this AGP line.
- AGP 9.0 and newer provide built-in Kotlin support. For AGP 9.5, the built-in Kotlin Gradle Plugin baseline is 2.2.10; the Compose compiler plugin is explicitly aligned to Kotlin 2.2.10.
- The legacy `org.jetbrains.kotlin.android` plugin is intentionally not applied. Kotlin compilation is provided by AGP built-in Kotlin.
- Do not set `android.builtInKotlin=false`; that opts out of the supported AGP 9 migration path.
- Compose libraries are aligned through the Compose BOM. Do not assign independent versions to BOM-managed Compose artifacts.
- `compileSdk` uses Android API 37 minor API level 1 because the selected stable Compose 1.13.1 artifacts declare that minimum. The Android Gradle plugin installs the required SDK platform automatically in CI.
- `targetSdk` remains 36 as a deliberate runtime-behavior decision; raising targetSdk is separate.

## Dependency management

All plugin and library versions are centralized in `gradle/libs.versions.toml`. Use the version catalog for new dependencies. Avoid dynamic versions and pre-release artifacts unless explicitly approved.

## Application identity

- Namespace: `com.alfamaniya.instdown`
- Application ID: `com.alfamaniya.instdown`

Minimum SDK 26 is an initial engineering choice, not a permanent product constraint.

## Build locally

Run `./gradlew clean assembleDebug` (Windows PowerShell: `.\\gradlew.bat clean assembleDebug`). The debug APK is written to `app/build/outputs/apk/debug/app-debug.apk`.

## CI

GitHub Actions is manual-only (`workflow_dispatch`) and builds from `main`. Run it from Actions → Android CI → Run workflow. The artifact name is `instdown-debug-apk`.
