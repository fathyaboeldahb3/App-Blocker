# App Blocker 2.0 - Project Documentation & Showcase

This document contains a professional project summary for LinkedIn and detailed technical documentation for the App Blocker application.

---

## 🚀 LinkedIn Showcase (English)

**Headline: Building a "Commitment-First" Productivity Tool with Jetpack Compose & Android UsageStats API**

I’m excited to share my latest project: **App Blocker 2.0**. Unlike standard app blockers that are easy to bypass, this app is built around the concept of **Commitment Mode**—once you set a limit, you're locked in until the next day.

### Key Features:
*   🔒 **Commitment Mode**: Administrative controls (delete/disable) are hidden once a limit is set, preventing impulsive bypassing.
*   ⛓️ **Iron Focus Lock**: A "no-escape" mode for focus sessions. Once started, the timer cannot be stopped until it expires.
*   📊 **Deep Analytics**: Tracks time spent on **every app** on your phone. Identify your biggest time-wasters with detailed daily reports.
*   ⚪ **Whitelist Focus Mode**: A strict focus mode where only your selected apps (up to 3 for free) are allowed. Everything else is blocked automatically.
*   🔥 **Success Streaks**: Stay motivated with daily streaks and badges for consistency.
*   💡 **Motivational Triggers**: The block screen features high-impact productivity quotes to encourage focus.
*   💎 **Premium Tier**: Includes unlimited app limits, custom focus session durations, and Whitelist mode.
*   💳 **Official Google Play Billing**: Integration with the official Android Billing Library for secure, safe, and professional Premium upgrades.
*   📊 **Precise Tracking**: Real-time monitoring using the `UsageStatsManager` API for millisecond-perfect usage data.
*   ♻️ **Accumulative Mode**: Choose between daily resets or carry-over timers for long-term goal management.
*   🎨 **Modern UI**: Built entirely with **Jetpack Compose** following Material 3 design principles, featuring dynamic progress bars and app icon integration via Coil.

### Tech Stack:
*   **Language**: Kotlin
*   **UI Framework**: Jetpack Compose (Material 3)
*   **Database**: Room (for persistent app limits and usage history)
*   **Settings**: DataStore (Preferences)
*   **Image Loading**: Coil
*   **Background Processing**: Coroutines & Flow
*   **System Integration**: UsageStatsManager & System Alert Window (Overlay)

Check out the technical breakdown below! 👇

#AndroidDevelopment #Kotlin #JetpackCompose #Productivity #MobileApp #SoftwareEngineering

---

## 🛠 Technical Documentation

### 1. Overview
App Blocker 2.0 is a native Android application designed to help users reduce digital distractions. It employs a "hard-lock" strategy to ensure users adhere to their self-imposed time limits.

### 2. Architecture
The project follows the **MVVM (Model-View-ViewModel)** architectural pattern:
*   **Model**: Room entities and DataStore for persistence.
*   **View**: Declarative UI built with Jetpack Compose.
*   **ViewModel**: Handles business logic, state management, and interacts with repositories using Kotlin Flows.
*   **Repository Layer**: Abstracts data sources (Room and DataStore) from the rest of the app.

### 3. Core Technologies
| Component | Technology | Description |
| :--- | :--- | :--- |
| **Language** | **Kotlin** | Modern, concise, and safe programming language for Android. |
| **UI** | **Jetpack Compose** | Android's modern toolkit for building native UI using declarative functions. |
| **Local Database** | **Room** | An abstraction layer over SQLite for robust and type-safe data persistence. |
| **Key-Value Store** | **DataStore** | A modern replacement for SharedPreferences, providing reactive data updates via Coroutines. |
| **Concurrency** | **Coroutines & Flow** | Used for asynchronous tasks, background monitoring, and reactive UI updates. |
| **Image Loading** | **Coil** | Efficient and lightweight image loading library for Compose. |

### 4. Key Functional Components

#### **UsageMonitorService (Foreground Service)**
The heart of the app. It runs as a foreground service to monitor the current foreground application.
*   **API**: Uses `UsageStatsManager` instead of Accessibility Services for better security and compliance with Google Play Protect.
*   **Tracking**: Implements "Sticky Tracking" to ensure accuracy even when the user is idle within an app.

#### **OverlayManager**
Handles the display of a "Block Screen" using the `SYSTEM_ALERT_WINDOW` permission. When a limit is reached, this overlay covers the target app and redirects the user to the Home screen.

#### **Commitment Logic**
A custom validation layer that checks `isEditableToday`. If a limit is "Locked" and has been modified today, the UI dynamically hides administrative buttons (Delete, Toggle) to prevent the user from disabling the block.

#### **BillingManager**
The bridge between the app and the Google Play Store. It uses the `com.android.billingclient:billing` library to handle product discovery, purchase flows, and entitlement verification. This ensures compliance with Google Play policies and enables real payment methods.

### 5. Permissions
*   **Usage Access (`PACKAGE_USAGE_STATS`)**: Required to detect which app is currently in the foreground.
*   **Display Over Other Apps (`SYSTEM_ALERT_WINDOW`)**: Required to show the block screen.
*   **Post Notifications**: Required for the Foreground Service to comply with Android 13+ requirements.

---
*Created by [Your Name/Fathy]*
