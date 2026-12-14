# SonicLift

A rootless Android audio boost experiment.

## Current prototype
- Android app with a 100%–2000% level control.
- Gain control up to +30 dB.
- Best-effort LoudnessEnhancer attached to audio session 0.
- GitHub Actions builds a debug APK and uploads it as an artifact.

## Important Android limitation
A normal third-party Android app cannot reliably amplify arbitrary audio from every other app on every device. Session 0 effects may be rejected, ignored, or behave differently by device firmware. This prototype reports initialization failures instead of claiming that global boosting works.

2000% amplitude is approximately +26.0 dB. +30 dB corresponds to approximately 3162% amplitude. High gain can cause clipping, distortion, and hearing damage.

## Build
Run gradle assembleDebug with JDK 17 and Android SDK platform 35 installed.
