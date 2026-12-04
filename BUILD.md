# File Manager / File Explorer 4.3 — build notes

Plain Android build, no Gradle, no AndroidX. Needs: Android SDK build-tools 33.0.2 + platform android-33, JDK 17.

    KEYSTORE=/path/to/your.jks KEYSTORE_PASSWORD=... ./build.sh

`build.sh` reads `ANDROID_HOME` (default `$HOME/sdk`), signs with `apksigner` and writes `build/FileManager.apk`.
Output version is 4.3 / versionCode 34 (set in AndroidManifest.xml and in the aapt2 line of build.sh).

Signing: the keystore is NOT in this archive. Sign with your unified key, then verify:
    apksigner verify --print-certs build/FileManager.apk

What is in here
- `src/` Java sources (MainActivity, Thumbs, PullRefresh, Icons, Lang, Sh, Archives, Office, PathGuard, ShareProvider, FileService, Main2 + IFileService.aidl)
- `res/` resources (values, values-ar, mipmap)
- `libs/` junrar, 7-Zip-JBinding (ARM only), slf4j, Shizuku stubs
- `nativelibs/lib/arm64-v8a` and `armeabi-v7a` — lib7-Zip-JBinding.so, zipped into the APK by build.sh
- `assets/` — nothing secret
- `RELEASE-NOTES-4.3.md` — the release text (Arabic + English)

No keystore, password or signing material is included. The app declares no INTERNET permission.
