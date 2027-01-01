# System Replacements

Simple, open source replacements for the system apps on Xiaomi phones (made on a Redmi Note 13 4G),
useful on any Android 8+ phone. No ads, no tracking, no account. None of them go online except Store, which downloads apps, and Maps, which loads the map from OpenStreetMap.

## Install

The apps come from our own F-Droid repository, so they install and update like any F-Droid app.

1. **Get an app store for F-Droid repositories.** [Droid-ify](https://github.com/Droid-ify/client/releases)
   is recommended (it can update apps in the background); [F-Droid](https://f-droid.org) works too.
   When Android asks, allow it to install apps.
2. **Add the repository.** Copy this address and add it in the app:
   Droid-ify: Settings → Repositories → **+**. F-Droid: Settings → Repositories → **+**.

   ```
   https://raw.githubusercontent.com/SystemReplacements/SystemReplacements/fdroid/repo?fingerprint=9B33DF9B6F7C7E2A0180B2B9B7A68FFDC9E9A68BA366ADB3BBCB088EE787CA8D
   ```

   If the app asks for the address and the fingerprint separately:

   - Address: `https://raw.githubusercontent.com/SystemReplacements/SystemReplacements/fdroid/repo`
   - Fingerprint: `9B33DF9B6F7C7E2A0180B2B9B7A68FFDC9E9A68BA366ADB3BBCB088EE787CA8D`

3. **Install.** Refresh the list, then install the apps you want. Updates show up there too.

Once it's installed, our own app store, **Store**, can take over: it comes with this repository, F-Droid,
IzzyOnDroid, microG and Guardian Project already added.

Apps you installed earlier with the old System Replacements app update in place: no need to uninstall
them. That old app itself is no longer needed and can be uninstalled.

Each app's source code is in its own repository (list below).

## Main devices

The apps are made for, and tested on, these three devices first:

| Device | Screen | Android |
|---|---|---|
| Xiaomi Redmi Note 13 4G | 6.67" phone, 1080 × 2400 | Android 14 (HyperOS) |
| Realme 8 | 6.4" phone, 1080 × 2400 | Android 13 (Realme UI 4) |
| Lenovo Tab P11 (2nd gen), TB350FU | 11.5" tablet, 2000 × 1200 | Android 14 |

They should work on any phone or tablet with Android 8 or newer, but problems on these three are fixed first.

## Apps

- [Calculator](https://github.com/SystemReplacements/Calculator): A simple calculator with history.
- [Compass](https://github.com/SystemReplacements/Compass): A simple compass.
- [Notes](https://github.com/SystemReplacements/Notes): Simple notes.
- [Recorder](https://github.com/SystemReplacements/Recorder): A simple voice recorder.
- [Settings](https://github.com/SystemReplacements/Settings): Settings for your phone, with Shizuku for what Android keeps for itself, and every app: uninstall, disable, permissions, privacy check.
- [Files](https://github.com/SystemReplacements/Files): A simple file manager.
- [Camera](https://github.com/SystemReplacements/Camera): A simple camera for photos and videos.
- [Keyboard](https://github.com/SystemReplacements/Keyboard): A keyboard with word suggestions, Polish letters, emoji and clipboard history.
- [Phone](https://github.com/SystemReplacements/Phone): Calls, contacts and messages in one app: dialer, call screen, contacts and SMS.
- [Launcher](https://github.com/SystemReplacements/Launcher): Home screen: pages of apps, dock, app drawer (or none: every app on the home screen), folders, widgets and search.
- [Cleaner](https://github.com/SystemReplacements/Cleaner): Clears cache, leftovers, trash, temporary files, APKs, duplicates and large files.
- [Viewer](https://github.com/SystemReplacements/Viewer): Opens photos, videos, music, PDFs and text.
- [Store](https://github.com/SystemReplacements/Store): App store for F-Droid repositories (F-Droid, IzzyOnDroid, microG, Guardian Project and this one), laid out like F-Droid.
- [Map](https://github.com/SystemReplacements/Map): Maps from OpenStreetMap (search, directions) and seeing where the people you choose are, over encrypted texts, with their consent.
- [Clock](https://github.com/SystemReplacements/Clock): Alarms, a world clock, a timer and a stopwatch.
- [Draw](https://github.com/SystemReplacements/Draw): Paint: drawing with layers, brushes, fill, stabilizer and undo, with the tools along the bottom and size and opacity sliders on the side.

## License

GPL-3.0, see LICENSE. Privacy policy: [PRIVACY.md](PRIVACY.md). Terms of use: [TERMS.md](TERMS.md).
