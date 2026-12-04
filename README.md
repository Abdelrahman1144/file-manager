<div align="center">

<img src="docs/icon.png" width="112" alt="File Explorer">

# مدير الملفات · File Explorer

مدير ملفات لأندرويد يعمل بدون إنترنت، بواجهة عربية من اليمين لليسار (وإنجليزي كمان) وتصميم زجاجي بنفسجي.

*An offline file manager for Android with an Arabic right-to-left interface (English too) and a violet glass look.*

![release](https://img.shields.io/github/v/release/Abdelrahman1144/file-manager?style=for-the-badge&labelColor=4C1D95&color=7C3AED)
![downloads](https://img.shields.io/endpoint?url=https://raw.githubusercontent.com/Abdelrahman1144/file-manager/main/docs/downloads.json&style=for-the-badge&labelColor=4C1D95&color=7C3AED)
![platform Android](https://img.shields.io/badge/platform-Android-7C3AED?style=for-the-badge&labelColor=4C1D95&color=7C3AED&logo=android&logoColor=white)
![min Android 7.0+](https://img.shields.io/badge/min%20Android-7.0%2B-6D28D9?style=for-the-badge&labelColor=4C1D95&color=6D28D9)
![no INTERNET permission](https://img.shields.io/badge/no%20INTERNET%20permission-8B5CF6?style=for-the-badge&labelColor=4C1D95&color=8B5CF6)
![license All Rights Reserved](https://img.shields.io/badge/license-All%20Rights%20Reserved-6D28D9?style=for-the-badge&labelColor=4C1D95&color=6D28D9)

[🎯 إيه هو البرنامج؟](#s1) · [✨ أهم المزايا](#s2) · [🗂️ الصيغ المدعومة](#s3) · [📥 التركيب من ملف APK](#s4) · [🔄 التحديث](#s5) · [🕘 سجل الإصدارات](#s6) · [📸 لقطات الشاشة](#s7) · [📥 التحميل](#s8)

</div>


> ## ⚠️ Legal notice

> **All rights reserved.** Copyright © 2026 Abdelrahman A. Saeed. This repository and everything in it is the owner's property. Copying, republishing, modifying, redistributing or using any part of it, in whole or in part, is allowed **only** with the owner's personal permission, given by the owner's own mark. Any copy, fork, build or redistribution that does not carry the owner's mark is unauthorized use and is not permitted.
>
> **كل الحقوق محفوظة.** حقوق النشر © 2026 عبدالرحمن عبدالونيس سعيد. هذا المستودع وكل ما فيه ملك لصاحبه. النسخ أو إعادة النشر أو التعديل أو إعادة التوزيع أو استخدام أي جزء منه، كله أو بعضه، مسموح **فقط** بإذن شخصي من صاحب العمل، ويُوثَّق الإذن بعلامة الملكية الخاصة به. أي نسخة أو تفريعة أو بناء أو إعادة توزيع من غير علامة الملكية = استخدام غير مصرح به وغير مسموح.
>
> The owner's permission is the ownership marker `ABDO-OWN-file-manager-2026`, written in the source files listed below. A copy is authorized only if the owner has marked it with this marker. Removing, changing or forging the marker is not permitted.
>
> **إزاي الإذن بيتوثّق.** إذن صاحب العمل هو علامة الملكية `ABDO-OWN-file-manager-2026`، وهي مكتوبة في ملفات السورس المذكورة تحت. النسخة تعتبر مصرح بها فقط لو صاحب العمل حاطط عليها العلامة دي. إزالة العلامة أو تغييرها أو تزويرها غير مسموح.
>
> - `src/com/abdelrahman/filemanager/MainActivity.java`
> - `src/com/abdelrahman/filemanager/Main2.java`
> - `src/com/abdelrahman/filemanager/Archives.java`
> - `src/com/abdelrahman/filemanager/PathGuard.java`
> - `src/com/abdelrahman/filemanager/FileService.java`


<a id="s1"></a>

## 🎯 إيه هو البرنامج؟

مدير ملفات كامل على الهاتف: تتصفّح مجلداتك، تفتح الملفات وتشوف معاينة ليها، تفك ضغط الأرشيفات، تنضّف المساحة، وتشوف الملفات المكررة والضخمة. الواجهة عربية من اليمين لليسار (وفي إنجليزي)، بتصميم زجاجي بنفسجي.

أهم حاجة فيه: التطبيق **مش بيطلب صلاحية إنترنت أصلاً**، يعني مش قادر يتصل بالنت ولا بيبعت أي حاجة عنك.


<a id="s2"></a>

## ✨ أهم المزايا

| | الميزة | التفاصيل |
|---|---|---|
| [`v4.3`](https://github.com/Abdelrahman1144/file-manager/releases/tag/v4.3) | 2026-12-04 | زر «معلومات» في شريط الأوامر وشاشة تفاصيل كاملة لأي ملف أو مجلد: الحجم، آخر تعديل، تاريخ الإنشاء، وقت التحميل، المصدر، المسار، وبصمة SHA-256، وتفاصيل حسب النوع (صفحات PDF، أبعاد الصور، مدة الصوت والفيديو، بيانات APK). ومعاها السحب للتحديث. |
| 📁 | شبكة مجلدات | مع مسار (breadcrumb) وشريط استخدام وترتيب وبحث |
| 📲 | «فتح بواسطة» و«مشاركة» | يظهر من التطبيقات التانية (زي جوجل درايف)، والأرشيف بيقدم فك الضغط على طول |
| 🗂️ | تبويبات زي كروم | كل تبويب بيحفظ مجلده ومكان التمرير والتحديد |
| 🖼️ | معاينات بالتدريج | صور، إطارات فيديو بالمدة، غلاف الصوت، أول صفحة PDF، مستندات Office ونصوص، أيقونات APK |
| 🔍 | كشف النوع الحقيقي | يعرف نوع الملفات بدون امتداد (مستندات واتساب) من محتواها |
| ➕ | قائمة «جديد» | مجلد، Word، Excel، PowerPoint، نص، أي ملف (OOXML فارغ وصحيح) |
| 🧹 | منظف بالاقتراحات | سلة النظام، مجلدات فارغة، مؤقت، كاش قديم، مكرر، ملفات ضخمة. مفيش تحديد تلقائي والحذف بيروح لسلة التطبيق الأول |
| 📦 | فك وإنشاء ضغط | فك ZIP وRAR (بما فيه RAR 5) و7z وtar، وإنشاء ZIP، مع تقدم وإلغاء |
| 🔐 | Shizuku اختياري | للوصول لـ Android/data و Android/obb، مع المعاينات |
| 🚫 | بدون إنترنت | مفيش صلاحية إنترنت، ولا منافذ شبكة، ولا إعلانات، ولا تحليلات |


<a id="s3"></a>

## 🗂️ الصيغ المدعومة

| النوع | الصيغ | ملاحظة |
|---|---|---|
| الأرشيفات (فك) | ZIP، RAR (بما فيه RAR 5)، 7z، tar | هنا أو لمجلد جديد، مع تقدم وإلغاء. محمي من zip-slip. الأرشيف المحمي بكلمة سر غير مدعوم |
| الأرشيفات (إنشاء) | ZIP | صنع RAR غير مسموح برخصته |
| معاينات | صور، فيديو، صوت، PDF، DOCX، XLSX، PPTX، نصوص، APK | بتتحمّل بالتدريج |
| إنشاء ملفات | مجلد، Word، Excel، PowerPoint، نص، أي ملف | OOXML فارغ وصحيح |


<a id="s4"></a>

## 📥 التركيب من ملف APK / Install from the APK

1. افتح [صفحة الإصدارات](https://github.com/Abdelrahman1144/file-manager/releases/latest) ونزّل `FileManager-4.3.apk`. / Open the [latest release](https://github.com/Abdelrahman1144/file-manager/releases/latest) and download `FileManager-4.3.apk`.
2. افتح الملف على الهاتف. لو طلب أندرويد السماح بالتثبيت من مصدر غير معروف، فعّله. / Open the file on the phone. If Android asks, allow installing from this source.
3. الملف المنشور للإصدار 4.3 اسمه `FileManager-4.3.apk` وهو متوقّع بالمفتاح الموحّد. / Release 4.3 ships as `FileManager-4.3.apk`, signed with the unified key.

<a id="s5"></a>

## 🔄 التحديث / Updates

التطبيق مش بيقرأ أي إعدادات من سيرفر، فالتحديث بييجي بملف APK جديد من [صفحة الإصدارات](https://github.com/Abdelrahman1144/file-manager/releases). ثبّت النسخة الجديدة فوق القديمة بنفس مفتاح التوقيع وبياناتك بتضل زي ما هي. / The app does not read any settings from a server, so updates arrive as a new APK on the [Releases page](https://github.com/Abdelrahman1144/file-manager/releases). Install it over the old version, same signing key, and your data stays.

<a id="s6"></a>

## 🕘 سجل الإصدارات / Version history

آخر 5 إصدارات، وكل الإصدارات في [صفحة الإصدارات](https://github.com/Abdelrahman1144/file-manager/releases).

| الإصدار | التاريخ | اللي اتغير |
|---|---|---|
| [`v4.0`](https://github.com/Abdelrahman1144/file-manager/releases/tag/v4.0) | 2026-12-03 | التطبيق دلوقتي بيظهر في قايمة «فتح بواسطة» من أي تطبيق (جوجل درايف وغيره) لأي نوع ملف، وبيستقبل «مشاركة» كمان (ملف واحد أو أكتر). |
| [`v3.9`](https://github.com/Abdelrahman1144/file-manager/releases/tag/v3.9) | 2026-12-02 | كارت PKG يعد ويعرض ملفات .pkg فقط (ملفات ألعاب PlayStation 4). apk وxapk وapks وapkm وaab ما بقوا ضمنه، وفضلوا تحت «التطبيقات». |
| [`v3.8`](https://github.com/Abdelrahman1144/file-manager/releases/tag/v3.8) | 2026-12-02 | صف ثاني من كروت التصنيفات تحت الصف الأول بنفس الشكل: المضغوطات (RAR/ZIP/7z)، PKG، Excel، Word، النصوص، كل كارت بعدد الملفات. |
| [`v3.7`](https://github.com/Abdelrahman1144/file-manager/releases/tag/v3.7) | 2026-12-02 | فك RAR 5: فك الضغط صار يمر بمكتبة 7-Zip الأصلية (7-Zip-JBinding 16.02)، فيدعم RAR بكل نسخه (1 إلى 5) وكمان 7z وtar. ضغط ZIP: اختار ملفات ومجلدات ثم «ضغط» واكتب الاسم؛ نسب |


<a id="s7"></a>

## 📸 لقطات الشاشة / Screenshots

الشاشة الرئيسية: حلقة التخزين وصفّين من كروت التصنيفات بأعداد مباشرة. / The home screen: storage ring and two rows of category cards with live counts.

<div align="center">

<img src="docs/home-screen.png" width="210" alt="home-screen.png">

</div>


<a id="s8"></a>

## 📥 التحميل / Download

**[⬇️ أحدث إصدار · Latest release](https://github.com/Abdelrahman1144/file-manager/releases/latest)** — ملف `FileManager-4.0.apk`.

الخصوصية مكتوبة بالتفصيل في [PRIVACY.md](PRIVACY.md)، والمكتبات الخارجية في [THIRD_PARTY.md](THIRD_PARTY.md). / Privacy is written out in [PRIVACY.md](PRIVACY.md), and third-party code in [THIRD_PARTY.md](THIRD_PARTY.md).

<a id="s9"></a>

## ✨ المزايا الكاملة بالعربية

- شبكة مجلدات مع مسار وشريط استخدام وترتيب وبحث.
- يظهر في «فتح بواسطة» و«مشاركة» من التطبيقات التانية (زي جوجل درايف)، والمضغوطات ليها فك الضغط مباشرة.
- تبويبات مثل كروم: كل تبويب بيحفظ مجلده ومكان التمرير والتحديد.
- معاينات بتتحمل بالتدريج: صور، إطارات فيديو بالمدة، غلاف الصوت، أول صفحة PDF، مستندات Office ونصوص، أيقونات APK.
- يعرف نوع الملفات بدون امتداد (مستندات واتساب) من محتواها.
- قائمة «جديد»: مجلد، Word، Excel، PowerPoint، نص، أي ملف (OOXML فارغ وصحيح).
- منظف بالاقتراحات: سلة النظام، مجلدات فارغة، مؤقت، كاش قديم، مكرر، ملفات ضخمة. ما فيش تحديد تلقائي والحذف بيروح لسلة التطبيق الأول.
- تحديد الكل، وتحديد مجموعة، وشريط إجراءات زجاجي عائم.
- محلل مساحة، وكاشف مكرر (بالحجم ثم البصمة)، وسلة محذوفات بتفريغ تلقائي.
- دعم Shizuku اختياري لـ Android/data و Android/obb، مع المعاينات.
- ثيم فاتح وداكن وحسب النظام، ولغة عربية أو إنجليزية أو حسب النظام.
- صفّين من كروت التصنيفات بأعداد: صور، فيديو، مستندات، صوتيات، تطبيقات، مضغوطات، PKG، Excel، Word، نصوص.
- فك ZIP وRAR (بما فيه RAR 5) و7z وtar بدون إنترنت، وإنشاء ZIP، مع تقدم وإلغاء. محمي من zip-slip: الأسماء اللي فيها `..` أو مسارات مطلقة أو حروف أقراص بتتخطى.
- بدون صلاحية إنترنت، بدون منافذ شبكة، بدون إعلانات، بدون تحليلات.

<a id="s10"></a>

## ✨ Full features in English

- Folder grid with breadcrumb, usage pill, sort and search.
- Appears in "Open with" and "Share to" from other apps (for example Google Drive); archives offer Extract directly.
- Chrome-style tabs: each tab keeps its folder, scroll and selection.
- Lazy previews: images, video frames with duration, audio cover art, PDF first page, DOCX/XLSX/PPTX/text, APK icons.
- Detects the real type of files with no extension (WhatsApp documents) from their content.
- New menu: folder, Word, Excel, PowerPoint, text, any file (valid empty OOXML).
- Suggestions cleaner: system trash, empty folders, temp, old caches, duplicates, huge files. Nothing is pre-selected and deletes go to the app recycle bin first.
- Select all, per-group select, and a floating glass action bar.
- Storage analyzer, duplicate finder (size then hash), recycle bin with auto-empty.
- Optional Shizuku for Android/data and Android/obb, with previews.
- Light, dark and system themes, Arabic, English or system language.
- Two rows of category cards with counts: Images, Video, Documents, Audio, Apps, Archives, PKG, Excel, Word, Text.
- Extract ZIP, RAR (including RAR 5), 7z and tar offline, and create ZIP, with progress and cancel. Zip-slip safe. Password-protected archives are not supported.
- No INTERNET permission, no network ports, no ads, no analytics.

<a id="s11"></a>

## 🔒 التوافق والخصوصية / Compatibility and privacy

| | English | العربية |
|---|---|---|
| 📱 | Android 7.0+. | أندرويد 7.0 أو أحدث. |
| 🚫 | The app cannot connect to the internet at all: no INTERNET permission. | التطبيق مش قادر يتصل بالإنترنت أصلاً: مفيش صلاحية إنترنت. |
| 🔐 | Shizuku is optional and only for Android/data and Android/obb. | Shizuku اختياري وبس لـ Android/data و Android/obb. |
| 🧾 | Original code written from scratch. Third-party code is listed in THIRD_PARTY.md (Shizuku API, 7-Zip-JBinding, junrar). | الكود أصلي ومكتوب من الصفر. المكتبات الخارجية مكتوبة في THIRD_PARTY.md (Shizuku API و7-Zip-JBinding وjunrar). |


<a id="s12"></a>

## 🧩 البناء من المصدر / Build from source

- الكود في `src/com/abdelrahman/filemanager/`، والموارد في `res/`. / Code in `src/com/abdelrahman/filemanager/`, resources in `res/`.
- أيقونات الواجهة كلها مرسومة بالكود (متجهية)، بدون صور جاهزة وبدون إيموجي في الواجهة. / All UI icons are drawn in code (vector), no image assets and no emoji in the UI.

مفتاح التوقيع مش منشور. أي حد يبني التطبيق بنفسه بيوقّعه بمفتاحه، فمش هيتحدّث فوق النسخة الرسمية. / The signing key is not published, so a self-built copy will not update over the official build.


<a id="s13"></a>

## 👨‍💻 المطور / Developer

**عبدالرحمن عبدالونيس** — [@Abdelrahman1144](https://github.com/Abdelrahman1144)

تطبيقات أندرويد عربية، مجانية وبدون إعلانات. / Arabic-first Android apps. Free, no ads.

**صدقة جارية على والداي، الله يعطيهم الصحة والعافية.**

© جميع الحقوق محفوظة. / All rights reserved.
