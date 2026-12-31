# HLLauncher Remake v16.5 BETA

Android Studio / Gradle project for the HLLauncher prototype.

## Included
- Native Android Activity shell with black-and-blue neon styling.
- General and Visual catalogue screens.
- 2,000 structured catalogue entries (1,000 general + 1,000 visual).
- Search and category filtering.
- Switch controls for prototype state.
- Bundled neon visual asset-sheet preview.
- GitHub Actions workflow to build a debug APK.

## Important implementation status
The 2,000 entries are catalogue records, not 2,000 completed feature implementations. Switches currently demonstrate local UI state only. Real downloads, account authentication, mod creation, 3D editing, marketplace services, game-specific mod packages, persistent settings, and individual visual effects still require implementation and testing. No game mods are bundled.

## Build
Open in Android Studio or run `gradle assembleDebug` with JDK 17 and Android SDK 35.

## Next build additions
- 55-game library screen with search and locally saved favourites.
- Game information panels with explicit "not verified/not bundled" labels where content is not yet available.
- Game catalogue is bundled as JSON.

## Visuals and Mod Creator stage
- Visuals Studio screen with 50 named effect controls across 10 visual groups, intensity slider, and locally persisted settings.
- Mod Creator project workspace with create/list/delete project drafts and locally persisted metadata.
- These are functioning local UI controls and project metadata features; the visual rendering engine, 3D editor, mod compiler, game adapters, cloud account and marketplace remain future work.

## 3D Asset Maker and Marketplace stage
- 3D Asset Maker creates, lists and deletes local asset project drafts by asset type.
- Marketplace contains six clearly labelled illustrative sample listings with search.
- No marketplace downloads, real creator accounts, mesh editor or 3D export are provided in this stage.

## Catalogue verification
- General catalogue entries: 1000
- Visual catalogue entries: 1000
- Total catalogue entries: 2000
- These are catalogue entries, not 2,000 completed functional systems.

## Settings and local profile stage
- Local display name saved on device.
- Local preference switches for reduced motion, compact cards, count visibility and notifications.
- About section and local preference reset.
- No online authentication or cloud account is included.
