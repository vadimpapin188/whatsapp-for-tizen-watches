# WhatsApp Companion — Galaxy Watch Active2 (Tizen)

**Main app: `tizen-watch/` — target package: `.wgt` for Galaxy Watch Active2 (SM-R830).**

This is an unofficial, read-only WhatsApp notification viewer for Tizen. It is not an Android watch app and does not install as an APK on the watch.

## What it does
- Shows WhatsApp notification previews received by the paired Android phone.
- Displays recent notifications on the Tizen watch.
- Uses the same local Wi-Fi network for phone-to-watch communication.
- Does not send messages, reply, or access WhatsApp's private database.

## Project layout
- `tizen-watch/` — the actual Tizen wearable web application.
- `android/` — optional phone-side notification relay. It is a helper for the phone, **not** the watch app.

## Important installation note
A Tizen `.wgt` must be packaged and signed with a Tizen certificate profile accepted by the target watch. A generic unsigned archive is not an installable WGT. No private certificates or signing keys are stored in this repository.

## Current build status
The Tizen app source is in `tizen-watch/`. It has not yet been packaged and device-tested as a signed `.wgt`. The repository's Android workflow is only for the optional phone relay and does not build the watch app.

## Phone relay
The optional Android helper listens only to notification previews that Android exposes after notification access is granted. It provides the latest previews on the local network at `http://PHONE-IP:8765/notifications`.

Keep the phone and watch on a trusted private Wi-Fi network. The first version's local endpoint has no authentication; do not expose it to the public internet.
