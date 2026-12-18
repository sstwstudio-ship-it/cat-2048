# 貓咪 2048

Offline portrait 2048 for Android (`com.sstwstudio.cat2048`). Each tile is one of 11 Traditional Chinese cat tiers, from 奶貓 (2) to 招財貓王 (2048).

## Build

JDK 17 or newer, and Android SDK 35 with build-tools 35.

```bash
./gradlew testDebugUnitTest
./gradlew assembleDebug
```

Debug APK: `app/build/outputs/apk/debug/app-debug.apk`
