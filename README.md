# Bell 🔔

It's just a bell from The Big Bang Theory, don't be confused please check this app for more info

## Build and run

This project is now a Compose Multiplatform application:

- `app`: Android entry point, accelerometer and SoundPool integration.
- `composeApp`: shared Compose UI and bell animation.
- `desktopApp`: JVM desktop entry point.

Use Android Studio's Gradle sync, then run the `app` configuration for Android or
the `desktopApp` configuration for desktop. From a terminal:

```bash
./gradlew :app:assembleDebug
./gradlew :desktopApp:run
```

[![Google Play Store](https://play.google.com/intl/en_us/badges/static/images/badges/en_badge_web_generic.png)](https://play.google.com/store/apps/details?id=com.ajithvgiri.bell "Bell scene from Big Bang Theory")

