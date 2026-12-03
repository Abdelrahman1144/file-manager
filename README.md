<div align="center">

![file-manager](docs/banner.png)

File Explorer: an offline file manager for Android with an Arabic right-to-left interface (English too) and a violet glass look.

مدير ملفات لأندرويد يعمل بدون إنترنت، بواجهة عربية من اليمين لليسار (وإنجليزي أيضاً) وتصميم زجاجي بنفسجي.

![release](https://img.shields.io/github/v/release/Abdelrahman1144/file-manager?color=6d28d9&label=release) ![downloads](https://img.shields.io/github/downloads/Abdelrahman1144/file-manager/total?color=16a34a&label=downloads) ![platform](https://img.shields.io/badge/platform-Android-3ddc84?logo=android&logoColor=white) ![stars](https://img.shields.io/github/stars/Abdelrahman1144/file-manager?style=flat&color=eab308) ![min Android](https://img.shields.io/badge/min%20Android-7.0%2B-0d9488) ![language](https://img.shields.io/badge/language-AR%20%7C%20EN-e11d48) ![internet](https://img.shields.io/badge/INTERNET%20permission-none-7c3aed)

[✨ Features](#-features--المزايا) · [🎨 Design](#-design--التصميم) · [📊 Overview](#-overview--نظرة-عامة) · [📥 Install](#-install--التثبيت) · [🛡️ Safety](#️-permissions-and-safety--الصلاحيات-والأمان) · [📦 Releases](#-releases--الإصدارات) · [🧩 Source](#-source--المصدر)

</div>

## ✨ Features / المزايا

| | English | العربية |
|---|---|---|
| 📁 | Folder grid with breadcrumb, usage pill, sort and search | شبكة مجلدات مع مسار وشريط استخدام وترتيب وبحث |
| 📲 | Appears in "Open with" and "Share to" from other apps (for example Google Drive); archives offer Extract directly | يظهر في «فتح بواسطة» و«مشاركة» من التطبيقات التانية (زي جوجل درايف)، والمضغوطات ليها فك الضغط مباشرة |
| 🗂️ | Chrome-style tabs: each tab keeps its folder, scroll and selection | تبويبات مثل كروم: كل تبويب يحفظ مجلده ومكان التمرير والتحديد |
| 🖼️ | Lazy previews: images, video frames with duration, audio cover art, PDF first page, DOCX/XLSX/PPTX/text, APK icons | معاينات تتحمل بالتدريج: صور، إطارات فيديو بالمدة، غلاف الصوت، أول صفحة PDF، مستندات Office ونصوص، أيقونات APK |
| 🔍 | Detects the real type of files with no extension (WhatsApp documents) from their content | يعرف نوع الملفات بدون امتداد (مستندات واتساب) من محتواها |
| ➕ | New menu: folder, Word, Excel, PowerPoint, text, any file (valid empty OOXML) | قائمة «جديد»: مجلد، Word، Excel، PowerPoint، نص، أي ملف (OOXML فارغ وصحيح) |
| 🧹 | Suggestions cleaner: system trash, empty folders, temp, old caches, duplicates, huge files. Nothing is pre-selected and deletes go to the app recycle bin first | منظف بالاقتراحات: سلة النظام، مجلدات فارغة، مؤقت، كاش قديم، مكرر، ملفات ضخمة. ما يتحدد شي تلقائياً والحذف يروح لسلة التطبيق أولاً |
| ✅ | Select all, per-group select, and a floating glass action bar | تحديد الكل، تحديد مجموعة، وشريط إجراءات زجاجي عائم |
| 📊 | Storage analyzer, duplicate finder (size then hash), recycle bin with auto-empty | محلل مساحة، كاشف مكرر (الحجم ثم البصمة)، سلة محذوفات بتفريغ تلقائي |
| 🔐 | Optional [Shizuku](https://shizuku.rikka.app/) for Android/data and Android/obb, with previews | دعم [Shizuku](https://shizuku.rikka.app/) اختياري لـ Android/data وobb، مع المعاينات |
| 🌗 | Light, dark and system themes, Arabic, English or system language | ثيم فاتح وداكن وحسب النظام، لغة عربية أو إنجليزية أو حسب النظام |
| 🗂️ | Two rows of category cards with counts: Images, Video, Documents, Audio, Apps, Archives, PKG (.pkg), Excel, Word, Text | صفان من كروت التصنيفات بأعداد: صور، فيديو، مستندات، صوتيات، تطبيقات، مضغوطات، PKG، Excel، Word، نصوص |
| 📦 | Extract ZIP, RAR (including RAR 5), 7z and tar offline: here or to a new folder, with progress and cancel. Tapping an archive offers the built-in extractor first. Zip-slip safe (names with `..`, absolute paths or drive letters are skipped). Password-protected archives are not supported | فك ZIP وRAR (بما فيه RAR 5) و7z وtar بدون إنترنت: هنا أو لمجلد جديد، مع تقدم وإلغاء. الضغط على أرشيف يعرض فك الضغط الداخلي أولاً. محمي من zip-slip. الأرشيف المحمي بكلمة سر غير مدعوم |
| 🗜️ | Create ZIP from selected files and folders, with progress and cancel (ZIP only: RAR creation is not allowed by its license) | إنشاء ZIP من الملفات والمجلدات المحددة مع تقدم وإلغاء (ZIP فقط: صنع RAR غير مسموح برخصته) |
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

Original code written from scratch. It contains no code, assets or decompiled material from any other app. The only third-party code is listed in [THIRD_PARTY.md](THIRD_PARTY.md) (Shizuku API, 7-Zip-JBinding for RAR/7z/tar, junrar). / الكود أصلي ومكتوب من الصفر، بدون أي كود أو موارد أو مواد مفكوكة من تطبيق آخر.

## 📊 Overview / نظرة عامة

<p align="center"><img src="docs/home-screen.png" width="360" alt="Home screen / الشاشة الرئيسية"/></p>

The home screen: storage ring and two rows of category cards with live counts. / الشاشة الرئيسية: حلقة التخزين وصفان من كروت التصنيفات بأعداد مباشرة.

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
| [v3.3](https://github.com/Abdelrahman1144/file-manager/releases/tag/v3.3) | 24 | `76dee4cdeda7a202…` |
| [v3.4](https://github.com/Abdelrahman1144/file-manager/releases/tag/v3.4) | 25 | `421381322c2f17ab…` |
| [v3.5](https://github.com/Abdelrahman1144/file-manager/releases/tag/v3.5) | 26 | `1b7eadf647cfc6f2…` |
| [v3.6](https://github.com/Abdelrahman1144/file-manager/releases/tag/v3.6) | 27 | `a75595251f04d4f7…` |
| [v3.7](https://github.com/Abdelrahman1144/file-manager/releases/tag/v3.7) | 28 | `cddc02104187ef8d…` |
| [v3.8](https://github.com/Abdelrahman1144/file-manager/releases/tag/v3.8) | 29 | `309350237e7b063c…` |
| [v3.9](https://github.com/Abdelrahman1144/file-manager/releases/tag/v3.9) | 30 | `78c18eff331464cc…` |
| [v4.0](https://github.com/Abdelrahman1144/file-manager/releases/tag/v4.0) | 31 | `83e94e477677993d…` |

Full notes: [CHANGELOG.md](CHANGELOG.md) · [releases-notes/](releases-notes/)

## 🧩 Source / المصدر

- `src/`: Java code (the source of the latest release). / أكواد Java (مصدر آخر إصدار).
- `res/`, `assets/`, `libs/` (Shizuku API, 7-Zip-JBinding, junrar and slf4j-api jars, see [THIRD_PARTY.md](THIRD_PARTY.md)), `nativelibs/` (7-Zip native library for arm64-v8a and armeabi-v7a), `AndroidManifest.xml`, `build.sh`

The source folder holds the latest version only. Versions v1.0 to v2.8 are published as signed APKs with their notes. / مجلد المصدر يحوي آخر نسخة فقط. النسخ من v1.0 إلى v2.8 منشورة كملفات APK موقّعة مع شرحها.

Build: JDK 17 and the Android SDK (build-tools 33, platform 33), then `KEYSTORE=your.jks KEYSTORE_PASSWORD=... ./build.sh`. The signing key is not published, so a build you make will not update over the official one. / البناء: JDK 17 وAndroid SDK، ثم الأمر أعلاه. مفتاح التوقيع غير منشور، فما تبنيه بنفسك لن يتحدّث فوق النسخة الرسمية.

## 🛡️ Permissions and safety / الصلاحيات والأمان

| Permission | Why it is needed | الصلاحية | ليه محتاجها |
|---|---|---|---|
| `MANAGE_EXTERNAL_STORAGE` (all files access) | A file manager has to list, open, copy, move and delete files in every folder. Android has no narrower permission for this. | الوصول لكل الملفات | مدير الملفات لازم يعرض وينسخ وينقل ويحذف الملفات في كل المجلدات. أندرويد ما فيه صلاحية أضيق لده. |
| `REQUEST_INSTALL_PACKAGES` | Only to open an APK you tap, so Android can show its installer. The app never installs anything by itself. | تثبيت الحزم | فقط لفتح ملف APK تضغط عليه ويظهر مثبّت أندرويد. التطبيق ما يثبت شي من نفسه. |
| `QUERY_ALL_PACKAGES` | To show the real app name and icon for folders named like a package (Android/data, Android/obb) and for APK files. | قراءة قائمة التطبيقات | لعرض اسم وأيقونة التطبيق الحقيقي لمجلدات Android/data وobb وملفات APK. |
| Shizuku (optional) | Lets you browse Android/data and Android/obb, which Android hides from normal apps. You grant it in the Shizuku app, and you can skip it. | Shizuku (اختياري) | يتيح لك تتصفح Android/data وobb اللي أندرويد يخفيها. تفعّله من تطبيق Shizuku وتقدر تتجاهله. |
| No INTERNET | The app cannot connect to a network at all. | بدون إنترنت | التطبيق ما يقدر يتصل بأي شبكة أصلاً. |

**Delete safety (3.3) / أمان الحذف (3.3)**

- Every delete in the interface asks first: the confirmation dialog (to the recycle bin or permanent) and the separate confirmation in the recycle bin. The only delete without a dialog is the automatic emptying of the app's own recycle bin after its retention period. / كل حذف في الواجهة يسأل قبلها: نافذة التأكيد (للسلة أو نهائي) وتأكيد منفصل داخل السلة. الحذف الوحيد بدون نافذة هو التفريغ التلقائي لسلة التطبيق نفسها بعد مدة الاحتفاظ.
- Below the interface, the delete code (in the app and in the Shizuku service) refuses to run on: an empty or relative path, a path with `.` or `..` or doubled slashes, a path outside the storage volumes, a storage volume root, and the folders `Android`, `Android/data` and `Android/obb` themselves. Symlinks are unlinked, never followed. A single delete is capped at 500,000 items and 64 levels deep. A refused delete deletes nothing, returns a failure and is logged. / تحت الواجهة، كود الحذف (في التطبيق وفي خدمة Shizuku) يرفض التنفيذ على: مسار فارغ أو نسبي، مسار فيه `.` أو `..` أو شرطات مكررة، مسار خارج وحدات التخزين، جذر وحدة التخزين، والمجلدات `Android` و`Android/data` و`Android/obb` نفسها. الروابط الرمزية تُفك ولا تُتبع. الحذف الواحد محدود بـ 500,000 عنصر و64 مستوى. الحذف المرفوض ما يحذف شي ويرجع فشل ويُسجَّل.
- **3.4 additions / إضافات 3.4:** if "to bin" fails the app never falls back to a permanent delete on its own: it stops and asks a second time. Bin purges check their result and keep an entry for a retry when a delete fails. The Android/data and obb check in the UI compares resolved paths. Copy, move and mkdir in the Shizuku service use the same path rules and must stay inside the storage volumes, but writing inside Android/data and Android/obb is still allowed because managing them is a feature. / لو «للسلة» فشلت التطبيق ما يحذف نهائياً من نفسه: يوقف ويسأل مرة ثانية. تفريغ السلة يفحص النتيجة ويحتفظ بالعنصر لإعادة المحاولة لو فشل. فحص Android/data وobb في الواجهة يقارن المسارات الحقيقية. النسخ والنقل وإنشاء المجلد في خدمة Shizuku تستخدم نفس قواعد المسار وتبقى داخل وحدات التخزين، لكن الكتابة داخل Android/data وobb مسموحة لأن إدارتها ميزة.
- **Not protected on purpose / غير محمي عن قصد:** `Android/media` is not protected, because people legitimately manage WhatsApp and similar media there. / `Android/media` غير محمي لأن الناس بتدير ميديا واتساب وغيره هناك فعلاً.
- **3.5:** every delete dialog (selection bar, Space analyzer, cleaner, duplicates, new files, bin purge, and the second permanent-delete dialog) shows the item count and the total size. Folders are measured in the background, so the dialog opens at once with "Calculating..." and never waits. / كل نافذة حذف تعرض عدد العناصر والحجم الإجمالي، والمجلدات تُحسب في الخلفية فالنافذة تفتح فوراً وتكتب «جارٍ الحساب…».
- These guards were written and unit-checked on a computer for the path rules only. They have not been run on a phone. / هذه الحمايات كُتبت وفُحصت قواعد المسارات فيها على الكمبيوتر فقط، ولم تُشغَّل على هاتف.

## ⚠️ Status / الحالة

Built and signed, but not tested on a physical device by the code's author, and the screens were not visually checked. Bugs are possible. The signature font is a fallback until the real font file is added to `assets/name_font.ttf`. / مبنية وموقّعة، لكن لم تُجرَّب على جهاز حقيقي من كاتب الكود ولم تُراجع الشاشات بصرياً. قد توجد أخطاء. خط التوقيع بديل لحين إضافة الملف الحقيقي في `assets/name_font.ttf`.

License: MIT. / الرخصة: MIT.
