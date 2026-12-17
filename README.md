# ChinaSource Android

A fullscreen Android WebView wrapper for https://chinasource.bd/.

The app uses Android WebView (not a Chrome Custom Tab), so there is no browser address bar. The APK is built by the GitHub Actions workflow in `.github/workflows/android-apk.yml`.

Build output: `app/build/outputs/apk/debug/app-debug.apk`.

Note: Website behavior such as authentication, checkout, file uploads, and external payment apps must be tested on a real device.