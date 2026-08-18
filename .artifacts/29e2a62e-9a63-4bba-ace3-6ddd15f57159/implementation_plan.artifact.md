# SmartLens UI/UX Production Rebuild Plan

This plan outlines a complete overhaul of the SmartLens presentation layer to achieve a premium, production-grade experience with full theme support, functional navigation, and intelligent assistant UX.

## User Review Required

> [!IMPORTANT]
> - **Full Navigation Path**: We will transition from a single "Scanner" screen to dedicated entry points for every source (Message, URL, QR, etc.) to ensure a focused user journey.
> - **Theme Persistence**: Theme selection (Light/Dark/System) will be persisted via DataStore and applied globally.
> - **Premium Visuals**: The Graphite/Teal identity will be refined to look more like a "Premium Assistant" and less like a "Security Tool".

## Open Questions

- **OCR for Screenshots**: We are already using ML Kit for OCR. Should we also support PDF/Document text extraction in this phase, or keep it limited to images/screenshots? (Plan assumes Image/Screenshot OCR for now).
- **Secondary Sources**: Which sources should be under "More Sources" on the Home screen? (Plan assumes Document and Payment Requests are secondary).

## Proposed Changes

### 1. Theme & Design System
Rebuild the theme architecture for reactive, persisted Light/Dark mode.

#### [NEW] [SettingsRepository.kt](file:///C:/Users/admin/AndroidStudioProjects/smartlens/app/src/main/java/com/smartlens/domain/repository/SettingsRepository.kt)
- Define `AppTheme` enum (SYSTEM, LIGHT, DARK).
- Methods to get/set theme preference.

#### [NEW] [SettingsRepositoryImpl.kt](file:///C:/Users/admin/AndroidStudioProjects/smartlens/app/src/main/java/com/smartlens/data/repository/SettingsRepositoryImpl.kt)
- Implementation using Jetpack DataStore.

#### [MODIFY] [Color.kt](file:///C:/Users/admin/AndroidStudioProjects/smartlens/app/src/main/java/com/smartlens/presentation/theme/Color.kt)
- Design sophisticated schemes: Charcoal/Midnight foundation for Dark, Soft Alabaster/Slate for Light.
- Teal (#00BFA5) remains the "Intelligence" accent.

#### [MODIFY] [Theme.kt](file:///C:/Users/admin/AndroidStudioProjects/smartlens/app/src/main/java/com/smartlens/presentation/theme/Theme.kt)
- Reactive theme application based on user preference.

---

### 2. Navigation Architecture
Centralize and strengthen route definitions.

#### [MODIFY] [AppRoutes.kt](file:///C:/Users/admin/AndroidStudioProjects/smartlens/app/src/main/java/com/smartlens/presentation/navigation/AppRoutes.kt)
- Add explicit routes for `MessageInput`, `UrlInput`, `ImageInput`, `QrScan`.
- Centralize all navigation logic.

#### [MODIFY] [SmartLensNavGraph.kt](file:///C:/Users/admin/AndroidStudioProjects/smartlens/app/src/main/java/com/smartlens/presentation/navigation/SmartLensNavGraph.kt)
- Map all new routes to their respective screens.

---

### 3. Screen Redesigns (Premium UX)
Every screen built from scratch or heavily refactored for the new visual system.

#### [MODIFY] [HomeScreen.kt](file:///C:/Users/admin/AndroidStudioProjects/smartlens/app/src/main/java/com/smartlens/presentation/screens/home/HomeScreen.kt)
- Hierarchy: Brand Header -> Safety Status -> Primary Action (Smart Check) -> Source Grid.
- Real navigation for every source.

#### [NEW] Source Input Screens
- **MessageInputScreen**: Focused text area with paste capability.
- **UrlInputScreen**: Clean URL field with validation.
- **ImageInputScreen**: Gallery picker + OCR preview.

#### [MODIFY] [QrScannerScreen.kt](file:///C:/Users/admin/AndroidStudioProjects/smartlens/app/src/main/java/com/smartlens/presentation/screens/scanner/QrScannerScreen.kt)
- Refine scanning UI.
- Implement "Analyze before Open" security flow.

#### [MODIFY] [ResultScreen.kt](file:///C:/Users/admin/AndroidStudioProjects/smartlens/app/src/main/java/com/smartlens/presentation/screens/result/ResultScreen.kt)
- **Trust Assistant** layout.
- Clear separation of Risk Score (0-100) and Confidence (%).
- Explainable evidence and provenance.

---

### 4. Shared Intent & Integration
Ensure the app is accessible from the rest of the OS.

#### [MODIFY] [MainActivity.kt](file:///C:/Users/admin/AndroidStudioProjects/smartlens/app/src/main/java/com/smartlens/MainActivity.kt)
- Robust handling of `ACTION_SEND`.
- Map incoming data to the universal `ScanRequest`.

## Verification Plan

### Automated Tests
- `gradle build` to ensure project integrity.
- Check Previews for BOTH Light and Dark modes.

### Manual Verification
- **Theme Sync**: Toggle theme in Settings -> Verify immediate update.
- **Source Flow**: Home -> URL -> Input -> Analysis -> Result.
- **QR Security**: Scan QR -> Verify safety report appears BEFORE any option to open link.
- **Deep Linking**: Share a link from Chrome -> Verify app opens directly to analysis preview.
- **Returning User**: Restart app -> Verify theme and onboarding state are preserved.
