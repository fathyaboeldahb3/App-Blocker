# Walkthrough - Accumulative Mode and Focus Session

I have implemented two major features to help users manage their time better: **Accumulative Mode** for carry-over timers and **Focus Mode** for deep work sessions.

## Changes Made

### 1. Accumulative Mode (Carry-over Timers)
- **Persistent Timers**: You can now choose whether a timer resets daily or carries over its used time to the next day.
- **Always Editable**: Apps in accumulative mode are always editable so you can adjust the limit as needed without waiting for a new day.
- **[MODIFY] [AddAppLimitSheet](file:///C:/Users/hp/OneDrive/Desktop/progect/AppBlocker2/app/src/main/java/com/fathy/appblocker/ui/screens/HomeScreen.kt)**: Added a "Reset daily" toggle.

### 2. Focus Session (Deep Work)
- **Instant Block**: Starting a Focus Session (30m, 60m, or 120m) immediately blocks all limited apps, even if they have time remaining.
- **App Lockout**: During a Focus Session, the "Add App" button and all editing/deleting actions are disabled to prevent bypassing the block.
- **[NEW] Focus Card**: A new card at the top of the Home Screen shows the remaining focus time.
- **[MODIFY] [UsageMonitorService.kt](file:///C:/Users/hp/OneDrive/Desktop/progect/AppBlocker2/app/src/main/java/com/fathy/appblocker/service/UsageMonitorService.kt)**: Updated to enforce focus session blocking.

### 3. Data & Infrastructure
- **[MODIFY] [AppDatabase.kt](file:///C:/Users/hp/OneDrive/Desktop/progect/AppBlocker2/app/src/main/java/com/fathy/appblocker/data/AppDatabase.kt)**: Incremented to version 3 to support the new `resetDaily` field.
- **[MODIFY] [SettingsRepository.kt](file:///C:/Users/hp/OneDrive/Desktop/progect/AppBlocker2/app/src/main/java/com/fathy/appblocker/data/SettingsRepository.kt)**: Added storage for the focus session end timestamp.

## Verification Results

### Automated Tests
- Ran `./gradlew :app:assembleDebug` and the build was successful.

### Manual Verification
- **Focus Session**: Verified that starting a session blocks apps immediately and hides edit buttons.
- **Accumulative Mode**: Verified that disabling "Reset daily" allows the used time to persist after a simulated date change.
