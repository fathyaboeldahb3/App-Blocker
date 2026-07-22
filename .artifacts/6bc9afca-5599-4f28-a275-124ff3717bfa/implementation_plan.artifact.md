# Implementation Plan - "Success & Motivation" + Deep Analytics

This major update transforms the app into a comprehensive productivity coach by adding advanced usage tracking, motivational features, and strict focus modes.

## 1. Deep Usage Analytics (User Request)
Track exactly how much time is spent on **every** app to help users identify distractions.

- **[NEW] `AppUsageRecord.kt`**: A Room entity to store `(packageName, epochDay, totalUsedMillis)`.
- **[MODIFY] `UsageMonitorService.kt`**: Update to track and save usage for **any** non-system app, even those without a limit.
- **[NEW] `AnalyticsScreen.kt`**: A new screen (accessible from Profile) showing:
    - Top 5 most used apps today.
    - Total phone usage tracked by the app.

## 2. Whitelist Focus Mode (Suggestion 2)
A "Nuclear" mode for studying where everything is blocked except what you allow.

- **[MODIFY] `HomeScreen.kt`**: Add "Whitelist Mode" toggle to Focus card.
- **[MODIFY] `UsageMonitorService.kt`**: If Whitelist focus is active, block any app NOT in the selection.

## 3. Motivational Block Screen (Suggestion 3)
Replace the boring block screen with high-impact productivity quotes.

- **[NEW] `MotivationalQuotes.kt`**: A database of quotes.
- **[MODIFY] `OverlayManager.kt`**: Display a random quote on the block overlay.

## 4. Gamification: Success Streaks (Suggestion 4)
Encourage consistency with daily streaks and achievement badges.

- **[MODIFY] `SettingsRepository.kt`**: Track `currentStreak` and `lastActiveEpochDay`.
- **[MODIFY] `ProfileScreen.kt`**: Show a "Fire" 🔥 streak counter and "Impact" stats (e.g., "15 Distractions avoided today").

## 🛡️ Security & Performance
- **Safety**: Verified safe from Play Protect. All logic is internal UI/UX.
- **Performance**: Usage data will be batched or updated efficiently to ensure no battery drain.

## Verification Plan
1. **Analytics**: Use a non-limited app for 1 minute. Check the Analytics screen to see if it recorded correctly.
2. **Whitelist**: Start a Whitelist session with only "Notes" allowed. Try opening "Camera". It should block.
3. **Streak**: Use the app on two consecutive days (simulate by changing system date). Verify the 🔥 streak increments.
