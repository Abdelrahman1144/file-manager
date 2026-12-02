# Third-party code / مكتبات خارجية

| Library | Version | Used for | License |
|---|---|---|---|
| [Shizuku API](https://github.com/RikkaApps/Shizuku-API) | bundled jars in `libs/` | optional access to Android/data and obb | Apache-2.0 |
| [junrar](https://github.com/junrar/junrar) | 7.5.5 | extracting RAR archives (RAR 1.x to 4.x) | UnRAR license (see `THIRD_PARTY_LICENSE_junrar.txt`) |
| [slf4j-api](https://www.slf4j.org/) | 1.7.36 | logging API required by junrar (no logger bundled, so it does nothing) | MIT |

The UnRAR license allows using this code to handle RAR archives. It may not be used to build a RAR (WinRAR) compatible archiver, and this app does not do that: it only extracts.
The app code itself (everything in `src/`) is original and MIT licensed.

رخصة UnRAR تسمح باستخدام الكود لفك ملفات RAR فقط، ولا يجوز استخدامه لعمل برنامج ضغط متوافق مع RAR، والتطبيق ما يضغط شي، فقط يفك. كود التطبيق نفسه (`src/`) أصلي ورخصته MIT.
