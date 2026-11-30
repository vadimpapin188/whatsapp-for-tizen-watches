# WhatsApp Companion for Galaxy Watch Active2

Unofficial companion: the Android app mirrors WhatsApp notification previews to a Tizen watch over the same Wi-Fi network.

## Features and limits
- Filters notifications from WhatsApp and WhatsApp Business on Android.
- Serves the latest previews at http://PHONE-IP:8765/notifications.
- Tizen watch app polls the endpoint and displays recent previews.
- Read-only first version. No message sending or quick replies.
- Not an official WhatsApp client. It cannot sign in to WhatsApp or read its private chat database; it sees only notification content Android exposes.
- Phone and watch must share a trusted Wi-Fi network. Port 8765 has no authentication; never expose it to the public internet.
- The Tizen WGT must be signed with a certificate accepted by your own watch. No private signing keys are included.

## Android build
Open android/ in Android Studio, or run gradle assembleDebug from that folder. APK output: app/build/outputs/apk/debug/app-debug.apk. GitHub Actions also builds and uploads the debug APK.

## Setup
1. Install the Android APK on the Galaxy A35.
2. Open it and enable notification access for WhatsApp Companion in Android Settings.
3. Keep the phone and watch on the same Wi-Fi.
4. Open the watch app, enter the phone Wi-Fi IP shown in Android, and connect.

The Android app retains up to 20 recent previews in memory. Revoke notification access to stop mirroring.
