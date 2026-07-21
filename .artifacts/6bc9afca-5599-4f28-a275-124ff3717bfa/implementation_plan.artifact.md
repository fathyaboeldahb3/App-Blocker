# Implementation Plan - Accumulative Mode and Focus Session

This plan adds two major features:
1.  **Accumulative Mode**: Timers that persist across days (no auto-reset).
2.  **Focus Session**: A way to lock the app and block all distractions for a specific duration (e.g., 2 hours for studying).

## Proposed Changes

### Data Layer

#### [MODIFY] [BlockedApp.kt](file:///C:/Users/hp/OneDrive/Desktop/progect/AppBlocker2/app/src/main/java/com/fathy/appblocker/data/model/BlockedApp.kt)
- Add `resetDaily: Boolean = true`.
- Update `isEditableToday` to return `true` if `resetDaily` is `false`.

#### [MODIFY] [SettingsRepository.kt](file:///C:/Users/hp/OneDrive/Desktop/progect/AppBlocker2/app/src/main/java/com/fathy/appblocker/data/SettingsRepository.kt)
- Add `focusSessionEndTimestamp: Flow<Long>`.
- Add `startFocusSession(durationMinutes: Int)`.

#### [MODIFY] [AppDatabase.kt](file:///C:/Users/hp/OneDrive/Desktop/progect/AppBlocker2/app/src/main/java/com/fathy/appblocker/data/AppDatabase.kt)
- Increment version to `3` and handle destructive migration.

#### [MODIFY] [AppBlockerRepository.kt](file:///C:/Users/hp/OneDrive/Desktop/progect/AppBlocker2/app/src/main/java/com/fathy/appblocker/data/AppBlockerRepository.kt)
- Update `addOrUpdateApp` and `getFreshRecord` to handle `resetDaily`.

### Background Services

#### [MODIFY] [UsageMonitorService.kt](file:///C:/Users/hp/OneDrive/Desktop/progect/AppBlocker2/app/src/main/java/com/fathy/appblocker/service/UsageMonitorService.kt)
- Check if a **Focus Session** is active.
- If active, block **any** app in the `blocked_apps` list immediately, regardless of its usage time.

### ViewModels

#### [MODIFY] [HomeViewModel.kt](file:///C:/Users/hp/OneDrive/Desktop/progect/AppBlocker2/app/src/main/java/com/fathy/appblocker/ui/viewmodel/HomeViewModel.kt)
- Expose `isFocusSessionActive` and `focusRemainingTime`.
- Add `startFocusSession(minutes: Int)`.

### UI Components

#### [MODIFY] [HomeScreen.kt](file:///C:/Users/hp/OneDrive/Desktop/progect/AppBlocker2/app/src/main/java/com/fathy/appblocker/ui/screens/HomeScreen.kt)
- **AddAppLimitSheet**: Add "Reset daily" toggle.
- **Focus Mode UI**:
    - Add a "Focus Mode" card or button at the top of the list.
    - If active, show a countdown and a message: "Focusing... Settings are locked."
    - Disable the "Add App" button and all "Edit" actions while focusing.

## Verification Plan

### Manual Verification
1.  **Accumulative Mode**: Set a 10-minute limit, use 5 minutes, move date forward. Verify it stays at 5 minutes.
2.  **Focus Session**:
    - Start a 5-minute Focus Session.
    - Try to open a blocked app (e.g. YouTube). It should block immediately even if you have 0 usage.
    - Try to delete the limit. The UI should prevent you.
    - Wait 5 minutes. Verify everything returns to normal.
