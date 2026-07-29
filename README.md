# 🔒 App Blocker 2.0

![Android](https://img.shields.io/badge/Platform-Android-brightgreen.svg)
![Kotlin](https://img.shields.io/badge/Language-Kotlin-orange.svg)
![Compose](https://img.shields.io/badge/UI-Jetpack%20Compose-blue.svg)

**App Blocker 2.0** is a modern, commitment-focused productivity tool for Android. It helps you reclaim your time by setting "hard" limits on distracting applications. Once a limit is set and locked, you're committed—no shortcuts, no easy bypasses.

---

## 📥 Download APK
You can download the latest version of the app here:
> [**Download AppBlocker v2.0 APK**](https://github.com/fathyaboeldahb3/App-Blocker/releases/download/v2.0/app-debug.apk)  
> *(Note: You may need to allow "Install from Unknown Sources" on your device)*

---

## ✨ Key Features

* **🛡️ Commitment Mode**: Administrative controls (Delete/Toggle) disappear once a limit is active, ensuring you stay committed to your goals.
* **⏳ Focus Sessions**: Instantly block all distractions for 30, 60, or 120 minutes for deep work or study.
* **🔄 Accumulative vs. Daily Mode**: Choose between timers that reset every morning or carry-over budgets for long-term management.
* **📊 Precise Real-Time Tracking**: Powered by the `UsageStatsManager` API for high-accuracy usage monitoring.
* **🎨 Material 3 UI**: A sleek, modern interface built with Jetpack Compose, featuring dynamic progress bars and app icons.
* **🚀 Clean Onboarding**: A guided setup process to help users configure necessary permissions easily.

---

## 📸 Screenshots

<p align="center">
  <img src="https://raw.githubusercontent.com/fathyaboeldahb3/App-Blocker/main/docs/screenshots/home_screen.jpeg " width="32%" alt="Home Screen & Focus Mode" />
  <img src="https://raw.githubusercontent.com/fathyaboeldahb3/App-Blocker/main/docs/screenshots/add_limit_dialog.jpeg" width="32%" alt="Add Limit Dialog" />
  <img src="https://raw.githubusercontent.com/fathyaboeldahb3/App-Blocker/main/docs/screenshots/profile_screen.jpeg" width="32%" alt="Profile & Stats Screen" />
</p>

---

## 🛠 Tech Stack

- **Language:** [Kotlin](https://kotlinlang.org/)
- **UI Framework:** [Jetpack Compose](https://developer.android.com/jetpack/compose) (Material 3)
- **Database:** [Room](https://developer.android.com/training/data-storage/room)
- **Settings:** [DataStore Preferences](https://developer.android.com/topic/libraries/architecture/datastore)
- **Image Loading:** [Coil](https://coil-kt.github.io/coil/)
- **Background Tasks:** Coroutines & Flow

---

## 🔑 Permissions Needed
To function correctly, the app requires:
1. **Usage Access**: To detect current foreground apps.
2. **Display Over Other Apps**: To show the block overlay when a limit is reached.

---

## 🤝 Contributing
Contributions, issues, and feature requests are welcome! Feel free to check the [issues page](https://github.com/fathyaboeldahb3/App-Blocker/issues).

---

*Developed with ❤️ by [Fathy](https://github.com/fathyaboeldahb3)*
