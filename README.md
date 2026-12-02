<div align="center">

![file-manager](docs/banner.png)

File Explorer: an offline file manager for Android with an Arabic right-to-left interface (English too) and a violet glass look.

مدير ملفات لأندرويد يعمل بدون إنترنت، بواجهة عربية من اليمين لليسار (وإنجليزي أيضاً) وتصميم زجاجي بنفسجي.

![release](https://img.shields.io/github/v/release/Abdelrahman1144/file-manager?color=6d28d9&label=release) ![downloads](https://img.shields.io/github/downloads/Abdelrahman1144/file-manager/total?color=16a34a&label=downloads) ![platform](https://img.shields.io/badge/platform-Android-3ddc84?logo=android&logoColor=white) ![stars](https://img.shields.io/github/stars/Abdelrahman1144/file-manager?style=flat&color=eab308) ![min Android](https://img.shields.io/badge/min%20Android-7.0%2B-0d9488) ![language](https://img.shields.io/badge/language-AR%20%7C%20EN-e11d48) ![internet](https://img.shields.io/badge/INTERNET%20permission-none-7c3aed)

[✨ Features](#-features--المزايا) · [🎨 Design](#-design--التصميم) · [📊 Overview](#-overview--نظرة-عامة) · [📥 Install](#-install--التثبيت) · [📦 Releases](#-releases--الإصدارات) · [🧩 Source](#-source--المصدر)

</div>

## ✨ Features / المزايا

| | English | العربية |
|---|---|---|
| 📁 | Folder grid with breadcrumb, usage pill, sort and search | شبكة مجلدات مع مسار وشريط استخدام وترتيب وبحث |
| 🗂️ | Chrome-style tabs: each tab keeps its folder, scroll and selection | تبويبات مثل كروم: كل تبويب يحفظ مجلده ومكان التمرير والتحديد |
| 🖼️ | Lazy previews: images, video frames with duration, audio cover art, PDF first page, DOCX/XLSX/PPTX/text, APK icons | معاينات تتحمل بالتدريج: صور، إطارات فيديو بالمدة، غلاف الصوت، أول صفحة PDF، مستندات Office ونصوص، أيقونات APK |
| 🔍 | Detects the real type of files with no extension (WhatsApp documents) from their content | يعرف نوع الملفات بدون امتداد (مستندات واتساب) من محتواها |
| ➕ | New menu: folder, Word, Excel, PowerPoint, text, any file (valid empty OOXML) | قائمة «جديد»: مجلد، Word، Excel، PowerPoint، نص، أي ملف (OOXML فارغ وصحيح) |
| 🧹 | Suggestions cleaner: system trash, empty folders, temp, old caches, duplicates, huge files. Nothing is pre-selected and deletes go to the app recycle bin first | منظف بالاقتراحات: سلة النظام، مجلدات فارغة، مؤقت، كاش قديم، مكرر، ملفات ضخمة. ما يتحدد شي تلقائياً والحذف يروح لسلة التطبيق أولاً |
| ✅ | Select all, per-group select, and a floating glass action bar | تحديد الكل، تحديد مجموعة، وشريط إجراءات زجاجي عائم |
| 📊 | Storage analyzer, duplicate finder (size then hash), recycle bin with auto-empty | محلل مساحة، كاشف مكرر (الحجم ثم البصمة)، سلة محذوفات بتفريغ تلقائي |
| 🔐 | Optional [Shizuku](https://shizuku.rikka.app/) for Android/data and Android/obb, with previews | دعم [Shizuku](https://shizuku.rikka.app/) اختياري لـ Android/data وobb، مع المعاينات |
| 🌗 | Light, dark and system themes, Arabic, English or system language | ثيم فاتح وداكن وحسب النظام، لغة عربية أو إنجليزية أو حسب النظام |
| 🚫 | **No INTERNET permission, no network ports, no ads, no analytics** | **بدون صلاحية إنترنت، بدون منافذ شبكة، بدون إعلانات، بدون تحليلات** |

**Privacy note / ملاحظة خصوصية:** the app cannot connect to the internet at all. See [PRIVACY.md](PRIVACY.md). / التطبيق لا يقدر يتصل بالإنترنت أصلاً. شوف [PRIVACY.md](PRIVACY.md).

## 🎨 Design / التصميم

<p align="center"><img src="docs/icon.png" width="128" alt="File Explorer icon / أيقونة مدير الملفات"/></p>

| | English | العربية |
|---|---|---|
| 🎨 | Violet palette: `#6D28D9`, `#4C1D95`, `#EDE9FE`. Frosted glass cards over a soft gradient | ألوان بنفسجية: `#6D28D9` و`#4C1D95` و`#EDE9FE`. بطاقات زجاجية فوق تدرج ناعم |
| ↔️ | Real RTL layout for Arabic and LTR for English, switchable without a restart | تخطيط RTL حقيقي للعربي وLTR للإنجليزي، بدون إعادة تشغيل |
| 🌙 | Dark theme in navy-violet with high contrast text | ثيم داكن كحلي بنفسجي بنص عالي التباين |
| ✏️ | All icons are drawn in code (vector), no image assets and no emoji in the UI | كل الأيقونات مرسومة بالكود (متجهية)، بدون صور جاهزة وبدون إيموجي في الواجهة |
| 🪟 | Glass bottom sheets for choosers and a floating glass selection bar | نوافذ اختيار زجاجية من الأسفل وشريط تحديد زجاجي عائم |

Original code written from scratch. It contains no code, assets or decompiled material from any other app. / الكود أصلي ومكتوب من الصفر، بدون أي كود أو موارد أو مواد مفكوكة من تطبيق آخر.

## 📊 Overview / نظرة عامة

![overview](docs/overview.png)

## 📥 Install / التثبيت

1. Open the [latest release](https://github.com/Abdelrahman1144/file-manager/releases/latest) and download the APK. / افتح [آخر إصدار](https://github.com/Abdelrahman1144/file-manager/releases/latest) ونزّل ملف APK.
2. Open the file on your phone. Allow "Install from unknown sources" if Android asks. / افتح الملف على الهاتف. فعّل "التثبيت من مصادر غير معروفة" إن طلب الهاتف.
3. Package: `com.abdelrahman.filemanager`. Minimum Android 7.0. On Android 11+ grant "All files access" when asked. / الحزمة: `com.abdelrahman.filemanager`. الحد الأدنى أندرويد 7.0. على أندرويد 11 فما فوق فعّل «الوصول لكل الملفات» عند الطلب.

All releases are signed with the same key, so each one installs over the previous. Signing certificate SHA-256 / كل النسخ موقّعة بنفس المفتاح فتتثبت فوق بعضها. بصمة الشهادة:

`9aa3894029abd12d32828d039df50c6dcd848a067eb1121ef57e3c08efa853e6`

Check an APK with `sha256sum -c SHA256SUMS.txt` and `apksigner verify --print-certs`. / تحقق من الملف بالأمرين أعلاه.

## 📦 Releases / الإصدارات

Every build is on the [Releases page](https://github.com/Abdelrahman1144/file-manager/releases) with notes in Arabic and English, in order from v1.0 to the latest. / كل نسخة منشورة في [صفحة الإصدارات](https://github.com/Abdelrahman1144/file-manager/releases) مع شرح بالعربي والإنجليزي، بالترتيب من v1.0 لآخر نسخة.

| Release | versionCode | APK SHA-256 |
|---|---|---|
| [v1.0](https://github.com/Abdelrahman1144/file-manager/releases/tag/v1.0) | 1 | `adb00dbc4506d395…` |
| [v1.1](https://github.com/Abdelrahman1144/file-manager/releases/tag/v1.1) | 2 | `f6ab3ec659386e6b…` |
| [v1.2](https://github.com/Abdelrahman1144/file-manager/releases/tag/v1.2) | 3 | `e57f7fa86f5cf5ee…` |
| [v1.3](https://github.com/Abdelrahman1144/file-manager/releases/tag/v1.3) | 4 | `04b3afee095e5c8c…` |
| [v1.4](https://github.com/Abdelrahman1144/file-manager/releases/tag/v1.4) | 5 | `a273e89cb49fcee2…` |
| [v1.5](https://github.com/Abdelrahman1144/file-manager/releases/tag/v1.5) | 6 | `979222dfbfdde193…` |
| [v1.6](https://github.com/Abdelrahman1144/file-manager/releases/tag/v1.6) | 7 | `a1450f337adc2107…` |
| [v1.7](https://github.com/Abdelrahman1144/file-manager/releases/tag/v1.7) | 8 | `37ea9d556b12f4a9…` |
| [v1.8](https://github.com/Abdelrahman1144/file-manager/releases/tag/v1.8) | 9 | `5deb66864a94b3c1…` |
| [v1.9](https://github.com/Abdelrahman1144/file-manager/releases/tag/v1.9) | 10 | `5e5151ed85cfc016…` |
| [v2.0](https://github.com/Abdelrahman1144/file-manager/releases/tag/v2.0) | 11 | `95cb6bf19801414a…` |
| [v2.1](https://github.com/Abdelrahman1144/file-manager/releases/tag/v2.1) | 12 | `6bf964dabf4ae641…` |
| [v2.2](https://github.com/Abdelrahman1144/file-manager/releases/tag/v2.2) | 13 | `49381bc0421975b8…` |
| [v2.3](https://github.com/Abdelrahman1144/file-manager/releases/tag/v2.3) | 14 | `6bd3ee66360b6b79…` |
| [v2.4](https://github.com/Abdelrahman1144/file-manager/releases/tag/v2.4) | 15 | `1e6197e73cc4fd97…` |
| [v2.5](https://github.com/Abdelrahman1144/file-manager/releases/tag/v2.5) | 16 | `1c595c4bfc0b6b22…` |
| [v2.6](https://github.com/Abdelrahman1144/file-manager/releases/tag/v2.6) | 17 | `3dc627f4df37345c…` |
| [v2.7](https://github.com/Abdelrahman1144/file-manager/releases/tag/v2.7) | 18 | `6e203754fd40d894…` |
| [v2.8](https://github.com/Abdelrahman1144/file-manager/releases/tag/v2.8) | 19 | `9505a6220ab8ed6e…` |
| [v2.9](https://github.com/Abdelrahman1144/file-manager/releases/tag/v2.9) | 20 | `c3a1a1f697fe1ab1…` |
| [v3.0](https://github.com/Abdelrahman1144/file-manager/releases/tag/v3.0) | 21 | `8f93f771b6b94cc4…` |
| [v3.1](https://github.com/Abdelrahman1144/file-manager/releases/tag/v3.1) | 22 | `cb2de495b8b23fae…` |
| [v3.2](https://github.com/Abdelrahman1144/file-manager/releases/tag/v3.2) | 23 | `32fe4314da3f0b7e…` |

Full notes: [CHANGELOG.md](CHANGELOG.md) · [releases-notes/](releases-notes/)

## 🧩 Source / المصدر

- `src/`: Java code (the source of the latest release). / أكواد Java (مصدر آخر إصدار).
- `res/`, `assets/`, `libs/` (Shizuku API jars), `AndroidManifest.xml`, `build.sh`

The source folder holds the latest version only. Versions v1.0 to v2.8 are published as signed APKs with their notes. / مجلد المصدر يحوي آخر نسخة فقط. النسخ من v1.0 إلى v2.8 منشورة كملفات APK موقّعة مع شرحها.

Build: JDK 17 and the Android SDK (build-tools 33, platform 33), then `KEYSTORE=your.jks KEYSTORE_PASSWORD=... ./build.sh`. The signing key is not published, so a build you make will not update over the official one. / البناء: JDK 17 وAndroid SDK، ثم الأمر أعلاه. مفتاح التوقيع غير منشور، فما تبنيه بنفسك لن يتحدّث فوق النسخة الرسمية.

## ⚠️ Status / الحالة

Built and signed, but not tested on a physical device by the code's author, and the screens were not visually checked. Bugs are possible. The signature font is a fallback until the real font file is added to `assets/name_font.ttf`. / مبنية وموقّعة، لكن لم تُجرَّب على جهاز حقيقي من كاتب الكود ولم تُراجع الشاشات بصرياً. قد توجد أخطاء. خط التوقيع بديل لحين إضافة الملف الحقيقي في `assets/name_font.ttf`.

License: MIT. / الرخصة: MIT.
