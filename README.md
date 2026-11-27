# GTAG Universal Quest Companion — v0.2.0

Standalone Android app project targeting Quest 2, Quest 3 and Quest 3S.

## Included
- Dark companion dashboard and local mod-setting toggles.
- Asset browser for APK/ZIP archives selected through Android's document picker.
- Searchable asset list, readable image previews, and a local spawn-request queue.
- Export of the request list for use by a compatible game integration.
- GitHub Actions workflow to build a debug APK.

## Important technical boundary
This project does **not** spawn objects in a running fangame. A standalone Android app cannot instantiate Unity GameObjects inside another app merely by reading its APK/asset files or pairing ADB. Real spawning requires an existing game-provided developer interface, an exposed runtime API, or a game-side plugin/adapter. No such interface can be assumed universal across fangames. The queue is therefore a request/export feature, not a live spawn command.

The scanner only reads files the user explicitly selects and Android permits the app to access. Unity serialized assets and AssetBundles are not decoded into full prefab previews by this basic scanner; thumbnails are shown for ordinary image files it can decode.

## Build with GitHub Actions
1. Upload the contents of this folder to a GitHub repository (keep `.github/workflows/build-apk.yml`).
2. Open **Actions** and run **Build Quest APK**.
3. Download the `GTAG-Universal-debug-apk` artifact after the workflow succeeds.

The resulting debug APK is unsigned for Play Store distribution but can be installed for testing with developer mode/ADB.
