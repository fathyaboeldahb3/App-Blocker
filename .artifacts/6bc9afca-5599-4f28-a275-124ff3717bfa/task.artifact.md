# Tasks - Accumulative Mode and Focus Session

- [x] Data & Persistence
    - [x] Update `BlockedApp` entity with `resetDaily`
    - [x] Update `AppDatabase` to version 3 (destructive migration)
    - [x] Add Focus Session keys to `SettingsRepository`
    - [x] Update `AppBlockerRepository` for `resetDaily` logic
- [x] Background Service
    - [x] Update `UsageMonitorService` to check Focus Session status
- [x] ViewModels
    - [x] Expose Focus Session state in `HomeViewModel`
    - [x] Add `startFocusSession` to `HomeViewModel`
    - [x] Update `saveLimit` in `HomeViewModel`
- [x] UI
    - [x] Add Focus Session UI to `HomeScreen.kt`
    - [x] Add "Reset Daily" toggle to `AddAppLimitSheet`
    - [x] Disable administrative actions during Focus Session
- [x] Verification
    - [x] Test Accumulative Mode persistence
    - [x] Test Focus Session blocking and lockout
