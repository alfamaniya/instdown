# AI and Contributor Instructions

## Project identity
InstDown is a standalone educational Android application. Do not mix its files, requirements, package names, or architecture with GhestYar or other repositories.

## Working rules
1. Read relevant documentation before implementation.
2. Inspect current main branch and existing files before making changes.
3. The user prefers focused commits directly on main; do not create Pull Requests.
4. Do not change approved UI layout, sizing, positions, or ordering without explicit approval.
5. Keep the application modular: give each feature and shared responsibility its own focused package/files; avoid oversized files and premature cross-feature coupling.
6. Use the latest compatible stable versions of tools, plugins, libraries, and dependencies. Verify versions against official release information before adoption; do not use beta, RC, or alpha releases unless the user approves them.
7. Choose clear, consistent, responsibility-based names for files, folders, classes, and resources.
8. Update documentation when decisions or implementation status change.
9. Explain technical decisions in clear, beginner-friendly Persian when communicating with the user.
10. Do not claim a build, test, installation, or runtime check passed unless it actually ran and passed.
11. After each implementation stage, report changed files, commit, build/test result, and remaining limitations.

## Product and privacy boundaries
- All download processing is intended to happen on the Android device; do not add an InstDown-operated backend, proxy, or relay.
- Do not request or store Instagram passwords, session cookies, or private credentials.
- Do not bypass private-content restrictions, authentication barriers, DRM, or platform access controls.
- Integrations must be limited to content the user is authorized to download.
- Treat Instagram-specific extraction as an isolated experimental integration; platform changes may make it unavailable.
- Use permitted test media for development of the generic download engine.

## Engineering direction
- Kotlin and Jetpack Compose.
- Keep UI, domain, data, networking, and provider integrations separated.
- Prefer small, testable changes and focused commits.
- Keep dependency and toolchain versions explicit in `docs/TOOLCHAIN.md`.
- Build with `./gradlew assembleDebug` (Windows: `gradlew.bat assembleDebug`).

## Localization requirements
- Persian and English are supported from the first UI implementation.
- Follow the Android system language when it is Persian or English; use English as the fallback for other system languages.
- Ensure Persian uses RTL and English uses LTR.
- Put all visible UI text in localized Android resources; avoid hardcoded strings in Compose UI.
- Verify both locales and mixed-direction content such as URLs.
- Do not remove either language when adding or revising screens.
