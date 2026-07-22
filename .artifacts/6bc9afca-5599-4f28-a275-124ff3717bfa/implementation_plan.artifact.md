# Implementation Plan - Universal Focus Mode & Google Play Billing Integration

This plan solves the restriction on app selection for Focus Mode and explains/implements the foundation for real Google Play payments.

## 1. Universal Focus Selection (Feedback Fix)

> [!NOTE]
> **Issue**: Currently, the user feels forced to add a daily limit before using an app in Focus Mode.
> **Fix**: We will allow the "Add App" (+) button in the Focus card to pick **any** app from the phone. If picked, it will be added to the Focus session immediately, regardless of whether it has a daily limit.

### Changes:
- **[MODIFY] [HomeScreen.kt](file:///C:/Users/hp/OneDrive/Desktop/progect/AppBlocker2/app/src/main/java/com/fathy/appblocker/ui/screens/HomeScreen.kt)**:
    - Ensure `AppPickerDialog` correctly adds packages to the `focusSelectedPackages` state even if they don't exist in `blockedApps`.
    - Update the UI to show the correct icon/label for these "Focus-only" apps.

---

## 2. Google Play Billing (Real Payments)

> [!IMPORTANT]
> **Why Payment Methods don't appear yet**:
> Actual payment screens (Credit Card/PayPal) are controlled by the **Google Play Store app**, not our code. To see them, you must:
> 1. Create a "Product" in the **Google Play Console**.
> 2. Upload this APK to a **Testing Track** on Google Play.
> 3. Use the `com.android.billingclient:billing` library.
>
> I will now add the **official boilerplate code** so that once you upload the app, the real payment UI will trigger.

### Changes:
- **[MODIFY] [app/build.gradle.kts](file:///C:/Users/hp/OneDrive/Desktop/progect/AppBlocker2/app/build.gradle.kts)**: Add `com.android.billingclient:billing-ktx:7.0.0`.
- **[NEW] `BillingManager.kt`**: Create a helper to connect to Google Play's billing service.
- **[MODIFY] [ProfileScreen.kt](file:///C:/Users/hp/OneDrive/Desktop/progect/AppBlocker2/app/src/main/java/com/fathy/appblocker/ui/screens/ProfileScreen.kt)**: Link the "Activate Premium" button to the real `BillingManager`.

---

## 3. UI/UX Polish (Visual Identity)
- **Icons in Chips**: Show the app icon inside the selection chips.
- **Premium Identity**: Use the "Gold/Diamond" visual style for the activation card.

## Verification Plan
1. **Selection**: Pick an app (e.g. "Settings") that is NOT in the daily list. Start focus. Verify it blocks.
2. **Billing**: Tap "Activate". You will see a "Billing Service Disconnected" or "Product Not Found" error — **this is GOOD**, it means the code is trying to talk to the real Google Play store!
