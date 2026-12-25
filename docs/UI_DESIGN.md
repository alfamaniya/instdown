# InstDown — UI Design

## Visual direction

- Modern Material 3 interface with a calm violet identity and restrained teal privacy accents.
- Soft surfaces, generous spacing, rounded cards, clear hierarchy, and accessible contrast in light and dark themes.
- System theme is the default; users can switch to Light or Dark in Settings.
- Persian and English use Android locale-aware RTL/LTR behavior.
- All visible text belongs in localized Android string resources.

## Main navigation

- Home: brand header, on-device indicator, public-media URL entry, paste action, permission reminder, three-step explainer, and independent-product disclaimer.
- Downloads: intentionally honest empty state until the download engine and local library exist.
- Settings: appearance selection, current locale behavior, and on-device processing information.

## Interaction boundaries

- URL field accepts text and can paste from the clipboard.
- Check link is enabled only when the field is non-empty. It opens a clear prototype notice; it does not parse, validate, resolve, or download a URL.
- Downloads contains no fabricated entries or progress.
- Theme choice is held in Compose saved UI state for the current app session; persistent settings storage is a later task.
- Language follows Android per-app/system locale behavior; an in-app language selector is not implemented yet.

## Component ownership

- App shell and destination switching: core/navigation/InstDownApp.kt.
- Shared bottom navigation: core/navigation/components/InstDownBottomBar.kt.
- Theme and color schemes: core/designsystem/InstDownTheme.kt.
- Home screen composition: feature/home/HomeScreen.kt.
- Home header, URL entry, permission note, and steps card: feature/home/components/.
- Downloads empty state: feature/downloads/DownloadsScreen.kt.
- Appearance, language information, and privacy settings: feature/settings/SettingsScreen.kt.
- Localized copy: res/values/strings.xml and res/values-fa/strings.xml.
- Dependency versions: gradle/libs.versions.toml.

## Acceptance checklist

- [ ] Clean debug APK build succeeds on CI.
- [ ] Verify Home, Downloads, and Settings navigation.
- [ ] Verify URL typing and clipboard paste.
- [ ] Verify prototype notice clearly states download is not implemented.
- [ ] Verify System, Light, and Dark theme options.
- [ ] Verify Persian RTL and English LTR on a device/emulator.
- [ ] Verify layout on narrow and larger screens.
