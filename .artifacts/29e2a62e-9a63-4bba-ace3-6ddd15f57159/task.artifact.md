# SmartLens Production Engineering & UX Completion Task List

- `[x]` **Phase 1: Dependencies & Base Models**
    - `[x]` Add ML Kit (OCR & QR) and DataStore dependencies to `build.gradle.kts`
    - `[x]` Create `ScanRequest` and `ScanType` models in `domain.models`
    - `[x]` Update `UiState` to include new states (SCANNING, DETECTED, etc.)

- `[x]` **Phase 2: Data & Persistence**
    - `[x]` Implement `OnboardingRepository` using DataStore
    - `[x]` Update `ScanRepository` to use `ScanRequest`
    - `[x]` Implement `ImageExtractor` (OCR) using ML Kit

- `[x]` **Phase 3: Navigation & Shell**
    - `[x]` Update `AppRoutes` to include `QrScanner` and `ShareAnalysis`
    - `[x]` Fix Home navigation bug in `SmartLensNavGraph`
    - `[x]` Implement Share Intent handling in `MainActivity`

- `[x]` **Phase 4: Core Screens Redesign**
    - `[x]` Redesign `OnboardingScreen` (3 pages, human-first copy)
    - `[x]` Create `QrScannerScreen` (CameraX + ML Kit)
    - `[x]` Enhance `ResultScreen` (Risk vs Confidence, Evidence)
    - `[x]` Update `ScannerScreen` for universal source picking

- `[x]` **Phase 5: Localization & Polish**
    - `[x]` Move all strings to `strings.xml`
    - `[x]` Add Swahili (`values-sw/strings.xml`)
    - `[x]` Ensure all Previews are working and deterministic
    - `[x]` Final `gradle build` and verification
