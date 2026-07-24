# Implementation Plan - Whitelist Reliability & UI Cleanup

This plan addresses the non-functional Whitelist Mode, restores the intended Focus Mode experience, and polishes the Custom Duration logic.

## 1. Whitelist Logic Fix (The Bug)

> [!IMPORTANT]
> **Issue**: YouTube was not being blocked even in Whitelist Mode.
> **Potential Cause**: The `UsageMonitorService` might be missing events or failing to correctly compare the `newPackage` with the `selected` packages from DataStore.
> **Solution**:
> - Enhance the foreground detection logic with better logging.
> - Ensure the `focusSelectedPackages` flow is being read correctly inside the background service.

### Changes:
- **[MODIFY] [UsageMonitorService.kt](file:///C:/Users/hp/OneDrive/Desktop/progect/AppBlocker2/app/src/main/java/com/fathy/appblocker/service/UsageMonitorService.kt)**: Improve log visibility and ensure `handleAppSwitch` is called correctly on every relevant change.

---

## 2. Focus Card & Premium Refinement

- **Remove "Iron Lock"**: Delete the toggle and the "Strict" state entirely. As per your request, the timer started by the user should simply be un-deletable by default (hide the stop button always during session).
- **Free Custom Time**: Allow free users to use the "Custom" duration button.
    - If `input <= 120`, start session normally.
    - If `input > 120` AND `!isPremium`, show the Premium upsell dialog.

### Changes:
- **[MODIFY] [HomeScreen.kt](file:///C:/Users/hp/OneDrive/Desktop/progect/AppBlocker2/app/src/main/java/com/fathy/appblocker/ui/screens/HomeScreen.kt)**:
    - Remove `isStrictSession` from parameters and logic.
    - Update `FocusModeCard` to always hide the "Stop" button when `isFocusing` is true (to ensure user cannot delete the timer).
    - Update the Custom Time dialog validation.

---

## 3. UI/UX: Minute-Based Accurate Timer
Ensure all countdowns and displays show minutes and seconds correctly.

## Verification Plan
1. **Whitelist Test**: Select ONLY "Calculator". Try to open "YouTube". It MUST block within 500ms.
2. **Iron Timer**: Start any session (30m or 60m). Verify the "Stop" button is not visible.
3. **Custom Limit**: Enter "150" as a free user. Verify it shows the "Unlock Premium" message.
