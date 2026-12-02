# Third-party code / مكتبات خارجية

| Library | Version | Used for | License |
|---|---|---|---|
| [Shizuku API](https://github.com/RikkaApps/Shizuku-API) | bundled jars in `libs/` | optional access to Android/data and obb | Apache-2.0 |
| [junrar](https://github.com/junrar/junrar) | 7.5.5 | fallback RAR extraction (RAR 1.x to 4.x) when the native library cannot start | UnRAR license (see `THIRD_PARTY_LICENSE_junrar.txt`) |
| [7-Zip-JBinding-4Android](https://github.com/omicronapps/7-Zip-JBinding-4Android) | 16.02-2.02 | extracting RAR (including RAR 5), 7z and tar. Java jar in `libs/`, native `.so` for arm64-v8a and armeabi-v7a in `nativelibs/` | LGPL 2.1 (see `THIRD_PARTY_LICENSE_7zip-jbinding_LGPL-2.1.txt`) plus the unRAR restriction of 7-Zip |
| [slf4j-api](https://www.slf4j.org/) | 1.7.36 | logging API required by junrar (no logger bundled, so it does nothing) | MIT |

The native library is loaded as a separate shared library (`lib7-Zip-JBinding.so`), so you can replace it with your own build (LGPL). The UnRAR license (junrar, and the RAR part of 7-Zip) allows using this code to handle RAR archives. It may not be used to build a RAR (WinRAR) compatible archiver, and this app does not do that: it only extracts.
The app code itself (everything in `src/`) is original and MIT licensed.

المكتبة الأصلية (`lib7-Zip-JBinding.so`) محملة كملف مشترك منفصل (LGPL) وتقدر تبدلها ببناءك. رخصة UnRAR تسمح باستخدام الكود لفك ملفات RAR فقط، ولا يجوز استخدامه لعمل برنامج ضغط متوافق مع RAR، والتطبيق ما يضغط شي، فقط يفك. كود التطبيق نفسه (`src/`) أصلي ورخصته MIT.
