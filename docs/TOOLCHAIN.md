# InstDown — Build Toolchain

Initial pinned toolchain. Versions are explicit so builds are reproducible; upgrades should be made as a separate verified change.

| Component | Version |
|---|---:|
| JDK | 17 |
| Gradle Wrapper | 8.13 |
| Android Gradle Plugin | 8.13.2 |
| Kotlin | 2.2.21 |
| Compose Compiler Gradle plugin | 2.2.21 |
| Android compile SDK | 36 |
| Android target SDK | 36 |
| Android minimum SDK | 26 (provisional) |
| Compose BOM | 2025.05.00 |
| AndroidX Core KTX | 1.16.0 |
| AndroidX Activity Compose | 1.10.1 |

## Application identity
- Namespace: `com.alfamaniya.instdown`
- Application ID: `com.alfamaniya.instdown`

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

The debug APK is written to `app/build/outputs/apk/debug/app-debug.apk`.

## CI
GitHub Actions uses Temurin JDK 17 and the checked-in Gradle Wrapper. Every push to `main` builds the debug APK and publishes it as the `instdown-debug-apk` workflow artifact.
