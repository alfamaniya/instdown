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
- Keep the application ID unchanged after publishing/installing signed builds. Android uses it to identify app updates.

## Release signing and updates

Release APKs are signed with one persistent InstDown keystore. Never commit the keystore, passwords, signing properties, or encoded keystore data to the repository.

Create these **repository Actions secrets** at GitHub → repository **Settings → Secrets and variables → Actions**:

| Secret name | Value |
|---|---|
| `ANDROID_KEYSTORE_BASE64` | Base64-encoded contents of the persistent `.jks` keystore |
| `ANDROID_KEYSTORE_PASSWORD` | Keystore password |
| `ANDROID_KEY_ALIAS` | Key alias inside the keystore |
| `ANDROID_KEY_PASSWORD` | Password for that key |

The same keystore and values must be retained securely for every future release. Losing or replacing the key prevents Android from accepting updates over an installation signed with the old key. Do not regenerate it for routine releases.

The workflow restores the keystore into the temporary GitHub-hosted runner, signs the release APK, and removes it when the runner is discarded. The private keystore is not uploaded as an artifact.

The workflow uses its monotonically increasing GitHub Actions run number as `versionCode`; `versionName` is generated as `0.1.<versionCode>`. Do not rename or replace the workflow if preserving this sequence is important.

**Migration note:** the currently installed prototype was built as a Debug APK and is not signed with this persistent release key. The first release-signed APK may therefore require uninstalling that prototype once. After installing the first release-signed build, subsequent APKs signed with the same keystore can update it without uninstalling and should preserve app data.

## Build locally

Run `./gradlew clean assembleDebug` (Windows PowerShell: ` .\\gradlew.bat clean assembleDebug`).

## CI

GitHub Actions is manual-only (`workflow_dispatch`) and builds from `main`. Run it from Actions → Android CI → Run workflow. After the four signing secrets are configured, the workflow publishes one signed APK artifact named `InstDown`, containing `InstDown.apk`.
