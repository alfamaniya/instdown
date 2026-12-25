# InstDown — Architecture

## Direction
Begin with a single Android application module and enforce modular boundaries through packages and interfaces. Split into Gradle modules only when justified; avoid premature complexity.

## Current application structure
- `MainActivity`: Android entry point.
- `core/designsystem`: Compose theme and shared design primitives.
- `feature/home`: initial home screen placeholder.
- `res/values` and `res/values-fa`: English and Persian UI strings.
- `res/xml/locales_config.xml`: declared per-app locales.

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

This is a logical structure; do not create every package before it is needed.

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
- Keep locale-sensitive formatting (dates, numbers, and labels) separate from domain values.
- Test both locales, including navigation, dialogs, text overflow, icons, and mixed-direction URLs.
- Consider a user-controlled in-app language override when settings are implemented; until then, follow the system locale.

## Conceptual contracts
- MediaProvider identifies supported URLs and resolves permitted media metadata.
- DownloadRepository creates and observes download tasks.
- MediaRepository lists and manages locally stored media.
- SettingsRepository persists preferences.

Provider resolution and binary transfer are separate responsibilities. A provider may resolve a direct media source; the download engine handles transfer, progress, cancellation, and storage.

## Android implementation notes
- Jetpack Compose for UI.
- ViewModel and unidirectional state flow for screen state.
- Kotlin coroutines and Flow for asynchronous work.
- MediaStore / Storage Access Framework as appropriate.
- WorkManager or an appropriate foreground execution strategy, selected for the supported Android versions and user-visible requirements.
- No secrets or account credentials in the initial design.

## Reliability and privacy
Validate URLs and prefer HTTPS. Apply timeouts and file-size limits. Validate remote filenames and MIME types. Avoid logging signed media URLs or personal data. Handle expired URLs, HTTP errors, interrupted transfers, low storage, and permission denial. Never claim Instagram compatibility without a tested, currently permitted implementation.
