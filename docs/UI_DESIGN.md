# InstDown — UI Design Notes

## Visual direction
- Modern, calm Material 3 interface with generous spacing and rounded surfaces.
- Purple primary accent with coordinated light and dark color schemes.
- System theme is the default; users can switch to Light or Dark in Settings.
- Persian and English use Android's locale-aware RTL/LTR behavior.
- All visible text belongs in localized Android string resources.

## Main navigation
- Home: brand header, public-media URL entry, paste action, permission reminder, and a short three-step explainer.
- Downloads: honest empty state until the download engine exists.
- Settings: appearance selection and current locale behavior.

## Interaction boundaries in this prototype
- URL field accepts text and can paste from the clipboard.
- Check link is enabled only when the field is non-empty. It opens a clear prototype notice; it does not parse, validate, resolve, or download a URL.
- Downloads contains no fabricated entries or progress.
- Theme choice is held in Compose saved UI state for the current app session; persistent settings storage is a later task.

## Component ownership
- App shell and destination switching: core/navigation/InstDownApp.kt.
- Shared bottom navigation: core/navigation/components/InstDownBottomBar.kt.
- Theme and color schemes: core/designsystem/InstDownTheme.kt.
- Home screen: feature/home/HomeScreen.kt.
- Home reusable elements: feature/home/components/.
- Downloads: feature/downloads/DownloadsScreen.kt.
- Settings: feature/settings/SettingsScreen.kt.

## Acceptance checklist
- [ ] Build debug APK successfully.
- [ ] Verify Home, Downloads, and Settings navigation.
- [ ] Verify URL typing and clipboard paste.
- [ ] Verify prototype notice clearly states download is not implemented.
- [ ] Verify System, Light, and Dark theme options.
- [ ] Verify Persian RTL and English LTR on a device/emulator.
- [ ] Verify layout on narrow and larger screens.
