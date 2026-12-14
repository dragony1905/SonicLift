<div align="center">

# 🔊 SonicLift

### Rootless Android Audio Booster — Experimental Prototype

**Push your audio further.** A small Android experiment exploring audio amplification without root access.

[![Build](https://github.com/dragony1905/SonicLift/actions/workflows/android.yml/badge.svg)](https://github.com/dragony1905/SonicLift/actions/workflows/android.yml)
[![Android](https://img.shields.io/badge/Android-8.0%2B-3DDC84?logo=android&logoColor=white)](https://www.android.com/)
[![Kotlin](https://img.shields.io/badge/Kotlin-2.x-7F52FF?logo=kotlin&logoColor=white)](https://kotlinlang.org/)
[![Root](https://img.shields.io/badge/Root-Not%20required-success)](#)

**[⬇️ DOWNLOAD APK — Direct download](https://github.com/dragony1905/SonicLift/releases/download/latest/app-debug.apk)** · **[View source](https://github.com/dragony1905/SonicLift/tree/main)** · **[Build history](https://github.com/dragony1905/SonicLift/actions)**

</div>

---

## ✨ What is SonicLift?

SonicLift is an experimental Android app that explores audio amplification without requiring root access. The first prototype provides a simple interface for adjusting the requested gain.

> ⚠️ **Experimental:** Android does not let ordinary apps reliably boost every other app's audio on every device. Actual behavior depends on Android version, manufacturer firmware, and audio-session support.

## 🎚️ Prototype controls

| Control | Range |
|---|---:|
| Amplification | 100%–2000% |
| Gain | 0–30 dB |
| Root access | Not required |

- Minimal control interface.
- Uses Android's `LoudnessEnhancer` effect on a best-effort audio session.
- Reports effect initialization failures rather than pretending global amplification is guaranteed.

## 📥 Download and install

**[⬇️ Tap here to download the latest APK directly](https://github.com/dragony1905/SonicLift/releases/download/latest/app-debug.apk)**

The link downloads `app-debug.apk` directly. The GitHub Release is automatically updated after each successful build on the main branch.

After downloading, open the APK and follow Android's installation prompts. You may need to allow installation from your browser or file manager.

## 🛠️ Build from source

Requirements:
- JDK 17
- Android SDK Platform 35
- Gradle 8.9

Build the debug APK:

```bash
gradle --no-daemon assembleDebug
```

Output:

```
app/build/outputs/apk/debug/app-debug.apk
```

## ⚠️ Safety and technical notes

- 2000% amplitude is approximately **+26 dB**.
- +30 dB corresponds to approximately **3162% amplitude**.
- High gain can cause clipping, harsh distortion, and hearing damage. Start at a low level and increase carefully.
- This prototype does **not** guarantee system-wide amplification across music, video, games, calls, or other apps.
- Compatibility must be tested on each device and firmware version.

## 🧭 Roadmap

- [x] Initial Android project
- [x] Gain control prototype
- [x] Automated debug APK build
- [x] Automatic latest-release APK publishing
- [ ] Test on real devices and document compatibility
- [ ] Improve gain behavior and add safe output limiting
- [ ] Publish versioned APK releases

---

<div align="center">

**SonicLift** · An independent open-source experiment

[GitHub repository](https://github.com/dragony1905/SonicLift) · [Report an issue](https://github.com/dragony1905/SonicLift/issues)

</div>
