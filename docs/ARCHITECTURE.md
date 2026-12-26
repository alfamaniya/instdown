# InstDown — Architecture

## Direction
Start with one Android application module and enforce modular boundaries through focused packages and interfaces. Split into Gradle modules only when build, ownership, or testing boundaries justify it; avoid premature complexity.

## Current application structure
- MainActivity: Android entry point; delegates to the app shell.
- core/designsystem: color schemes and system/light/dark theme modes.
- core/navigation: app destination state and top-level screen switching.
- core/navigation/components: shared bottom navigation.
- feature/home: URL entry, home content, and prototype notice.
- feature/home/components: reusable home header, link-entry card, and permission notice.
- feature/downloads: downloads empty state (no download engine connected yet).
- feature/settings: appearance selection and locale information.
- res/values and res/values-fa: English and Persian UI strings.
- res/xml/locales_config.xml: declared per-app locales.

## Proposed logical package boundaries
- core/common: result types, dispatchers, shared utilities.
- core/designsystem: theme, typography, colors, reusable components.
- core/navigation: routes and navigation graph.
- feature/home: URL entry and home screen.
- feature/preview: media metadata and preview states.
- feature/downloads: queue, progress, cancellation.
- feature/library: downloaded media collection.
- feature/history: completed and failed tasks.
- feature/settings: preferences.
- domain/model: media, download, and provider capability models.
- domain/repository: domain-facing contracts.
- domain/usecase: application actions.
- data/local: preferences and download metadata.
- data/network: HTTP client and transfer implementation.
- data/repository: repository implementations.
- provider/api: provider interface and capability definitions.
- provider/direct: permitted direct-source provider.
- provider/instagram: isolated experimental adapter, disabled until validated.

Create a package only when its responsibility is implemented. Keep each feature's UI, state holder, and reusable components close to that feature; extract shared components only when at least two features genuinely need them.

## Dependency direction
- UI depends on domain contracts and observes state.
- Domain contains platform-independent models and use cases.
- Data implements domain repository contracts.
- Provider adapters implement provider contracts.
- Android framework APIs stay in platform-facing implementations.
- Provider-specific parsing must not leak into UI or general download logic.

## Localization and layout direction
- Ship Persian (fa) and English (en) resources from the first UI implementation.
- Keep all user-facing strings in Android string resources; do not hardcode visible copy in composables.
- Use Android locale resolution with Persian and English as supported locales, and English as the fallback for unsupported device languages.
- Persian screens must render RTL; English screens must render LTR. Prefer Android's locale/layout-direction handling rather than manually reversing individual components.
- Keep locale-sensitive formatting separate from domain values.
- Test both locales, including navigation, dialogs, text overflow, icons, and mixed-direction URLs.
- Until a language selector is implemented, follow the system locale.

## Current UI prototype boundaries
- Home accepts text and can paste from the clipboard.
- The check-link action intentionally displays a notice that link checking/download are not implemented yet.
- Downloads is an empty state; no fake tasks or progress are shown.
- Settings supports in-session System, Light, and Dark theme selection. Persistence across app restarts is not implemented yet.
- Navigation uses a small internal destination switch; add a navigation dependency only when nested/deep-link navigation needs it.

## Conceptual contracts
- MediaProvider identifies supported URLs and resolves permitted media metadata.
- DownloadRepository creates and observes download tasks.
- MediaRepository lists and manages locally stored media.
- SettingsRepository persists preferences.

Provider resolution and binary transfer are separate responsibilities. A provider may resolve a direct media source; the download engine handles transfer, progress, cancellation, and storage.

## Android implementation notes
- Jetpack Compose and Material 3 for UI.
- ViewModel and unidirectional state flow when asynchronous feature state is introduced.
- Kotlin coroutines and Flow for asynchronous work.
- MediaStore / Storage Access Framework as appropriate.
- WorkManager or an appropriate foreground execution strategy, selected for supported Android versions and user-visible requirements.
- No secrets or account credentials in the initial design.

## Reliability and privacy
Validate URLs and prefer HTTPS. Apply timeouts and file-size limits. Validate remote filenames and MIME types. Avoid logging signed media URLs or personal data. Handle expired URLs, HTTP errors, interrupted transfers, low storage, and permission denial. Never claim Instagram compatibility without a tested, currently permitted implementation.


## Implemented direct-download boundary
- domain/download: download request, progress value, repository contract, and typed download errors.
- data/download: direct HTTP transfer implementation; stores completed files in app-private storage.
