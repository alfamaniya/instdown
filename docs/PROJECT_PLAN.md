# InstDown — Project Plan

## Purpose
InstDown is a standalone educational Android project for learning modern Android development by building a media-downloader-style app. It is separate from GhestYar.

## Scope
- Kotlin Android application with Jetpack Compose.
- Modular UI, domain logic, data, networking, and provider integrations.
- Persian and English UI localization from the first implementation.
- Respect the device's supported system language by default; use English as fallback for other languages.
- Correct RTL layout for Persian and LTR layout for English.
- Accept media URLs through paste and Android Sharesheet.
- Validate URLs and resolve media through provider adapters.
- Transfer permitted media directly from the Android device to the source.
- Download progress, cancellation, retry, and error states.
- Publish completed media to Android shared storage using MediaStore, with an in-app open action.
- Persistent downloaded-media history with thumbnails, settings for choosing/resetting the download folder, themes, and accessibility.
- Automated build and basic tests.

## Explicit exclusions
- No InstDown-operated backend, proxy, relay, or cloud download service.
- No collection or storage of Instagram passwords, session cookies, or private credentials.
- No bypassing private-account restrictions, authentication barriers, DRM, or other access controls.
- Instagram support is not guaranteed; platform changes may break unsupported extraction methods.

## Principles
1. Local-first processing and download management.
2. Privacy; no account or credential collection is required.
3. Download only content the user is authorized to save.
4. Keep features modular and testable.
5. Document decisions for educational value.
6. A feature is complete only after build and acceptance checks pass.

## Stages
### Stage 0 — Repository foundation
Create project instructions, plan, architecture notes, Android skeleton, and CI. Record toolchain versions.
Acceptance: clean checkout builds a debug APK locally and through GitHub Actions.

### Stage 1 — UI prototype
Home screen, URL input, paste action, loading/invalid/empty states, navigation shell, reusable components, and light/dark theme. Prototype controls must not imply that downloading already works.
Acceptance: screens render and navigate without network access.

### Stage 2 — Direct download engine
Use a test endpoint or another source that explicitly permits downloading. Add progress, cancellation, retry, robust errors, and Android-supported storage. Select a suitable background execution strategy.
Acceptance: test media downloads directly to the device with accurate progress and no app-operated server.

### Stage 3 — Local library and history
List downloaded files; preview/play, share, delete, and persist metadata. Handle missing files safely.
Acceptance: library survives app restarts.

### Stage 4 — Provider integrations
Define provider contracts and capabilities. Evaluate public Instagram media access separately. Do not bypass authentication, private-content restrictions, DRM, or platform controls. Clearly report unsupported or restricted content.

### Stage 5 — Quality and polish
Accessibility, localization quality, performance, tests, privacy review, and known-limitations documentation.

## Initial feature inventory
| Area | Status |
|---|---|
| Android project skeleton and CI | Implemented; build verification pending |
| Home / URL entry | Connected to direct HTTPS file transfer; provider URL resolution remains planned |
| Android Sharesheet | Planned |
| Link validation | Planned |
| Media preview | Planned |
| Direct download engine | Connected to Home and Downloads; build and device acceptance pending |
| Single active download with progress, cancellation, and retry UI | Implemented; device acceptance pending |
| MediaStore publishing to shared media folders and open action | Implemented in code; build and device acceptance pending |
| Local library | Planned |
| Download history | Planned |
| Settings and themes | Appearance controls and persistent download-folder selection implemented in code; build/device verification pending |
| Persian and English localization | Initial UI strings and locale configuration implemented; device verification pending |
| Instagram provider | Research required |

## Confirmed product decisions
- UI languages: Persian and English from the beginning.
- Default locale: follow the Android system language when it is Persian or English; otherwise use English as the fallback.
- Layout direction: Persian is RTL; English is LTR.
- No forced language switch on the device; an in-app language selector can be considered when settings are implemented.
- Application ID and namespace: `com.alfamaniya.instdown`.
- Initial minimum Android version: API 26; provisional and revisitable.

## Current UI decisions
- Navigation: three destinations — Home, Downloads, Settings — using a Material 3 bottom navigation bar.
- Visual direction: clean Material 3 surfaces, purple accent, rounded cards, and system/light/dark appearance modes.
- Home accepts a direct HTTPS media-file URL and supports clipboard paste. The current action starts a direct file transfer; Instagram post/share URL resolution is a separate future provider integration.
- Downloads displays an honest empty state before the first transfer, then shows transfer status and a persistent list of successfully saved files with thumbnails. Full library management (delete/share/filter) remains planned.

## Open decisions
- Pause/resume versus cancellation/retry behavior.


## Change management
- Default branch is main.
- Do not create Pull Requests; make approved changes directly on main.
- Inspect repository and branch head before writing.
- Keep commits focused and descriptive; do not overwrite existing work without inspection.
- Update this plan when decisions change.
