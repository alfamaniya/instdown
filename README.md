# InstDown

An educational Android application for learning modern Android development through a modular media-downloader project.

## Goals
- Build a polished Android interface with Kotlin and Jetpack Compose.
- Learn navigation, state management, permissions, networking, background work, and local file management.
- Support Persian and English from the first UI implementation, with RTL/LTR behavior handled correctly.
- Download media directly on the device; no InstDown-operated proxy or download backend.
- Begin with openly accessible, explicitly permitted test media. Instagram-specific support will remain an isolated experimental integration and must respect access controls, platform terms, copyright, and privacy.
- Keep features modular and decisions documented in this repository.

## Development approach
Work incrementally. Each stage has a defined scope and verification steps. Do not silently change approved UI layout or project decisions.

## Documentation
- [Project plan](docs/PROJECT_PLAN.md)
- [Architecture](docs/ARCHITECTURE.md)
- [AI and contributor instructions](AI_INSTRUCTIONS.md)

## Initial technical direction
Kotlin, Android, Jetpack Compose, Gradle, local-first storage, direct device networking, and Android localization resources for Persian and English. Exact SDK and dependency versions will be selected and recorded during project setup.
