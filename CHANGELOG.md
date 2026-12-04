# Changelog / سجل التغييرات

كل نسخة بالعربي والإنجليزي، الأحدث أولاً. / Every version in Arabic and English, newest first.

## 4.3 (versionCode 34)

- زر «معلومات» في شريط الأوامر السفلي لأي ملف أو مجلد، وشاشة تفاصيل كاملة: الحجم، آخر تعديل، تاريخ الإنشاء، وقت التحميل، المصدر (التطبيق والرابط لو معروف)، المسار، وبصمة SHA-256.
- An "Info" button in the bottom action bar for any file or folder, with a full details sheet: size, modified, created, download time, source (app and URL when known), path and SHA-256.

## 4.2 (versionCode 33)

- سحب لأسفل من أول قايمة الملفات يعمل تحديث للمجلد اللي انت جواه (Pull-to-refresh): دايرة تحميل فوق ماشية مع الصباع، سحب قبل الحد يرجع، وبعد الحد المجلد يتحدّث من غير ما يرجّعك للجذر.
- Pull-to-refresh on the file list: a spinner follows the finger, releasing before the threshold snaps back, and releasing past it reloads the current folder without jumping to the root.

## 4.0 (versionCode 31)

- التطبيق بيظهر في «فتح بواسطة» وفي «مشاركة» لأي ملف. الملف الجاي من تطبيق تاني بيتحفظ في التنزيلات، والمضغوط ليه «فك الضغط» مباشرة. نسخة بالختم الموحد منشورة جنب النسخة العادية.
- The app is listed in "Open with" and "Share to" for any file. A file from another app is saved to Downloads, and archives get "Extract" directly. A unified-key build is published next to the regular one.

## 3.9 (versionCode 30)

- كارت PKG يعد ويعرض ملفات `.pkg` فقط (ألعاب PS4).
- The PKG card now counts and lists only `.pkg` files (PS4 games).

## 3.8 (versionCode 29)

- صف ثاني من كروت التصنيفات: المضغوطات، PKG، Excel، Word، النصوص، بأعداد وأيقونات جديدة بنفس الأسلوب.
- A second row of category cards: Archives, PKG, Excel, Word, Text, with counts and new icons in the same style.

## 3.7 (versionCode 28)

- فك RAR 5: فك الضغط صار يمر بمكتبة 7-Zip الأصلية، فيدعم RAR بكل نسخه (1 إلى 5) وكمان 7z وtar. (مكتبة صغيرة ARM فقط، حوالي 2 ميجابايت زيادة.) لو المكتبة ما اشتغلت على الجهاز يرجع لمكتبة junrar (RAR حتى 4).
- ضغط ZIP: اختار ملفات ومجلدات ثم «ضغط»، اكتب الاسم، مع نسبة وإلغاء. بدون اتباع الروابط الرمزية، والملف الناتج ما يُضاف لنفسه. ZIP فقط (صنع RAR ممنوع برخصته).
- الضغط على ملف أرشيف يعرض الآن «فك الضغط» أولاً مع «فتح بتطبيق آخر».
- Extract RAR 5: extraction now goes through the native 7-Zip library, so RAR of every version (1 to 5), 7z and tar all work. (ARM only, about 2 MB larger.) If the library cannot start on a device it falls back to junrar (RAR up to 4).
- Create ZIP: select files and folders, tap "Compress", type a name, with progress and cancel. Symlinks are not followed and the output is never added to itself. ZIP only (RAR creation is forbidden by its license).
- Tapping an archive now offers "Extract" first, with "Open with another app" as the second choice.

## 3.6 (versionCode 27)

- فك ضغط ZIP وRAR داخل التطبيق وبدون إنترنت: اختار الأرشيف ثم «فك الضغط» ثم «هنا» أو «لمجلد جديد» (باسم الأرشيف). يعرض النسبة والحجم ويقدر تلغي. أي اسم فيه `..` أو مسار مطلق أو حرف درايف يُتخطى (حماية zip-slip)، والملفات الموجودة ما تُستبدل (يُضاف ` (1)`). يفحص المساحة قبل الفك.
- RAR حتى النسخة 4 وعلى أندرويد 8.0 فأحدث (مكتبة junrar). RAR 5 والأرشيف المحمي بكلمة سر غير مدعومين وتظهر رسالة واضحة. ZIP يشتغل على كل الإصدارات.
- مكتبات خارجية جديدة: junrar 7.5.5 وslf4j-api 1.7.36 (انظر THIRD_PARTY.md). ما زالت بدون صلاحية إنترنت.
- Extract ZIP and RAR inside the app, offline: pick the archive, "Extract", then "Here" or "To a new folder" (named after the archive). Shows percent and size, and can be cancelled. Entry names with `..`, absolute paths or drive letters are skipped (zip-slip protection). Existing files are never overwritten (` (1)` is added). Free space is checked first.
- RAR up to version 4, on Android 8.0 and newer (junrar library). RAR 5 and password-protected archives are not supported and a clear message is shown. ZIP works on all versions.
- New third-party libraries: junrar 7.5.5 and slf4j-api 1.7.36 (see THIRD_PARTY.md). Still no INTERNET permission.

## 3.5 (versionCode 26)

- كل نافذة حذف (شريط التحديد، محلل المساحة، المنظف، المكرر، الملفات الجديدة، تفريغ السلة، ونافذة الحذف النهائي الثانية) تعرض عدد العناصر والحجم الإجمالي. المجلدات تُحسب في الخلفية (النافذة تفتح فوراً بـ «جارٍ الحساب…»). الوحدات والأرقام حسب لغة التطبيق. عنصر واحد يعرض حجمه.
- Every delete dialog (selection bar, Space analyzer, cleaner, duplicates, new files, bin purge, and the second permanent-delete dialog) shows the item count and the total size. Folders are measured in the background, so the dialog opens at once with "Calculating..." and never waits. Units and digits follow the app language. A single item shows its own size.
- Space analyzer starts with nothing selected (it always did; the full selection seen in a screenshot came from Select all).

## 3.4 (versionCode 25)

- لو «للسلة» فشلت ما يحصل حذف نهائي صامت: التطبيق يوقف ويطلب تأكيد ثاني للحذف النهائي.
- حذف السلة (يدوي وتلقائي) يفحص النتيجة، والتلقائي ما يشيل العنصر من قائمة السلة لو الحذف فشل (يحاول مرة ثانية).
- فحص Android/data وobb في الواجهة يقارن المسارات الحقيقية (الروابط و`..`).
- النسخ والنقل وإنشاء المجلد في خدمة Shizuku: نفس قواعد المسار وداخل وحدات التخزين، والكتابة داخل Android/data وobb مسموحة. Android/media غير محمي عن قصد.
- If "to bin" fails there is no silent permanent delete: the app stops and asks for a second confirmation.
- Bin purges (manual and automatic) check the result; the automatic one keeps the entry in the bin list when a delete failed, for a retry.
- The UI Android/data and obb check compares resolved paths (symlinks, `..`).
- Copy, move and mkdir in the Shizuku service use the same path rules and stay inside the storage volumes; writing inside Android/data and obb is allowed. Android/media is intentionally not protected.

## 3.3 (versionCode 24)

- حماية الحذف: كل الحذف (في التطبيق وفي خدمة Shizuku) يمر بفحص مسار مشترك يرفض المسارات الفارغة والنسبية و`..` والروابط الرمزية الخارجة والجذور المحمية (جذر التخزين، Android، Android/data، Android/obb) وأي حذف أكبر من 500,000 عنصر أو أعمق من 64 مستوى. الحذف المرفوض ما يحذف شي ويُسجَّل. كل حذف في الواجهة كان وما زال بتأكيد.
- قسم «الصلاحيات والأمان» في README بالعربي والإنجليزي.
- Delete guards: every delete (in the app and in the Shizuku service) goes through a shared path check that refuses empty and relative paths, `..`, symlink escapes, protected roots (storage root, Android, Android/data, Android/obb) and any delete over 500,000 items or 64 levels. A refused delete deletes nothing and is logged. Every delete in the UI already asked for confirmation.
- New "Permissions and safety" README section in Arabic and English.

## 3.2 (versionCode 23)

- أيقونة المظهر الفاتح بقت فاتحة فعلاً: خلفية لافندر/أبيض زجاجية مع مجلد بنفسجي وحافة بنفسجية خفيفة عشان تبان على أي خلفية. الأيقونة الداكنة زي ما هي.
- The light-theme launcher icon is now actually light: a soft lavender/white glass background with a violet folder and a thin violet edge so it stays visible on any wallpaper. The dark icon is unchanged.

## 3.1 (versionCode 22)

- اسم التطبيق على اللانشر يتبع لغة الهاتف: «مدير الملفات» لو الهاتف عربي، و«File Explorer» لو إنجليزي (زي نزّلها)، للأيقونتين الفاتحة والداكنة. الاسم الإنجليزي كمان في شاشة الإعدادات وحول التطبيق.
- The launcher name follows the phone language: "مدير الملفات" on an Arabic phone and "File Explorer" on an English phone (like Nazzilha), for both the light and the dark icon. The English name is also used in Settings and About.

## 3.0 (versionCode 21)

- أيقونة التطبيق على الشاشة الرئيسية بقت تتبع المظهر: أيقونة فاتحة مع المظهر الفاتح، وأيقونة داكنة (بنفسجي غامق) مع المظهر الداكن. مع «حسب النظام» تتبع وضع الهاتف وقت فتح التطبيق. بعض اللانشرات تتأخر ثواني في تحديث الأيقونة.
- The launcher icon now follows the theme: a light icon for the light theme and a deep-violet dark icon for the dark theme. With "system" it follows the phone's mode when the app opens. Some launchers take a few seconds to refresh the icon.

## 2.9 (versionCode 20)

- شريط التحديد السفلي صار بطاقة زجاجية عائمة: أيقونة مرسومة فوق تسمية بسطر واحد (نسخ، نقل، حذف، مشاركة، تسمية، معلومات، إخفاء، تبويب، مفضلة، الكل أو لا شيء، إغلاق)، بعرض متساوٍ وتمرير أفقي إذا زادت، مع عداد التحديد، وفي الثيمين وبالاتجاهين. شريط اللصق بنفس الشكل.

- The bottom selection bar is now a floating glass card: a drawn icon above a one-line label (copy, move, delete, share, rename, info, hide, tab, favorite, all or none, close), equal widths and horizontal scrolling when crowded, with a selection counter, in both themes and both directions. The paste bar uses the same card.

## 2.8 (versionCode 19)

- زر + يفتح تبويباً جديداً على الصفحة الرئيسية بدل نسخة من المجلد الحالي. شريط التبويبات يظهر كمان في الرئيسية لما يكون فيه أكثر من تبويب. «تبويب جديد» من تحديد مجلد يبقى يفتح ذلك المجلد.

- The + button opens a new tab on Home instead of copying the current folder. The tab strip also shows on Home once more than one tab is open. New tab from a selected folder still opens that folder.

## 2.7 (versionCode 18)

- التطبيق دائماً يفتح على الصفحة الرئيسية بتبويب واحد بعد الإغلاق الكامل. التبويبات ما تُحفظ بين التشغيلات، وتبقى شغالة وأنت داخل التطبيق.

- The app always opens on Home with one fresh tab after a full close. Tabs are no longer saved between launches, and keep working while the app is alive.

## 2.6 (versionCode 17)

- تبويبات مثل كروم فوق قائمة الملفات: كل تبويب مجلد، زر +، وإغلاق بـ ✕ أو بضغطة مطوّلة، تمرير أفقي، التبويب النشط بنفسجي، وكل تبويب يحتفظ بمساره ومكان التمرير والتحديد والبحث. خيار «تبويب جديد» لمجلد محدد. حد أقصى 20 تبويباً.

- Chrome-style tabs above the file list: each tab is a folder, with a + button, closing by ✕ or long-press, horizontal scrolling and a violet active tab. Each tab keeps its path, scroll position, selection and search. A New tab action for a selected folder. Maximum 20 tabs.

## 2.5 (versionCode 16)

- صور APK المصغرة صار عليها شارة «APK» خضراء، فأيقونة التطبيق تظهر بوضوح إنها ملف تثبيت.

- APK thumbnails now carry a small green APK badge, so the app's own icon is clearly an installer.

## 2.4 (versionCode 15)

- قائمة Shizuku تعرض أخطاء واضحة (ممنوع الوصول، غير قابل للقراءة) وتعد العناصر اللي ما قدرت تقرأها بدل ما تعرض «فاضي» بصمت. وبعد قراءة ناجحة بدون أخطاء تكتب «المجلد فاضي فعلاً».

- Shizuku listing reports explicit errors (access denied, not readable) and counts unreadable entries instead of silently showing empty. After a successful read with no errors it says the folder is really empty.

## 2.3 (versionCode 14)

- معاينات لملفات مجلدات Shizuku (Android/data وobb): خدمة Shizuku تفتح الملف وتمرر ParcelFileDescriptor عبر Binder، فتظهر الصور (بعينة مصغرة) وإطارات الفيديو مع المدة وغلاف الصوت وأول صفحة PDF، وAPK وDOCX وXLSX وPPTX والنصوص عبر نسخة مؤقتة صغيرة. تخزين مؤقت للصور المصغرة على القرص (حد 40 ميجا). لو فشل تظهر رسالة بالسبب.
- نوافذ اختيار زجاجية من الأسفل (28dp): شبكة «جديد» بعمودين بأيقونات كبيرة، ونفس الشكل للغة والمظهر وتفريغ السلة والترتيب والقائمة.

- Previews for files in Shizuku-only folders (Android/data, obb): the Shizuku service opens the file and passes a ParcelFileDescriptor over Binder, so images (sampled), video frames with duration, audio cover art and the first PDF page appear, and APK, DOCX, XLSX, PPTX and text files use a small temporary copy. A disk thumbnail cache (40 MB cap). If it fails, a status line shows why.
- Glass bottom-sheet choosers (28dp): a 2-column New grid with larger icons, and the same look for language, theme, bin auto-empty, sort and the menu.

## 2.2 (versionCode 13)

- قائمة «جديد» لإنشاء: مجلد، Word (.docx)، Excel (.xlsx)، PowerPoint (.pptx)، ملف نصي، أو أي ملف باسم وامتداد. ملفات Office فارغة وصحيحة مكتوبة يدوياً بصيغة OOXML (فُتحت في LibreOffice بدون أخطاء). لو الاسم موجود يُضاف رقم. تعمل في مجلدات Shizuku المقيدة عبر نسخ ملف مؤقت.

- A New menu to create a folder, Word (.docx), Excel (.xlsx), PowerPoint (.pptx), a text file, or any file with a name and extension. The Office files are valid empty hand-written OOXML (opened by LibreOffice without errors). Existing names get a numeric suffix. Works in restricted Shizuku folders through a temporary file.

## 2.1 (versionCode 12)

- إصلاح التباين في الثيم الداكن: عناوين المجموعات في «الملفات الجديدة» وأزرار «تثبيت» وشريحة «تحديد المجموعة» والمربع المحدد كانت بنفسجي غامق على كحلي، وصارت بلافندر فاتح (حوالي 9:1). الثيم الفاتح بدون تغيير.

- Dark theme contrast fix: group headers in New files, the Install links, the Select group chip and the checked box were dark violet on navy. They now use a light lavender (about 9:1). The light theme is unchanged.

## 2.0 (versionCode 11)

- زر «تحديد الكل / إلغاء التحديد» في الشريط العلوي لكل قوائم التحديد (الاقتراحات، المحلل، المكررات، السلة، قوائم المجموعات) وفي وضع التحديد بقوائم الملفات العادية، مع شريحة «تحديد المجموعة» على عنوان كل مجموعة في الاقتراحات. شريط الأسفل يعرض العدد والحجم الكلي.
- الملفات بدون امتداد (مستندات واتساب مثلاً، أو أسماء تنتهي بنقطة) تُعرف من محتواها (PDF وJPG وPNG وDOCX وXLSX وPPTX وMP3 وMP4 وغيرها)، فيظهر الاسم بالامتداد الحقيقي والبلاطة والمعاينة المناسبة. العرض فقط، الملف على القرص لا يتغير.
- رابط GitHub في حول التطبيق واسم التوقيع صارا قابلين للضغط ويفتحان المتصفح.

- Select all / Deselect all in the top bar of every select-style list (suggestions, analyzer, duplicates, trash, group lists) and in selection mode of normal file lists, plus a per-group Select group chip in suggestions. The bottom bar shows the count and total size.
- Files without an extension (WhatsApp documents, names ending in a dot) are detected by content (PDF, JPG, PNG, DOCX, XLSX, PPTX, MP3, MP4 and more), so the name shows the real extension with the proper tile and preview. Display only, the file on disk is not renamed.
- The GitHub link in About and the signature name are tappable and open the browser.

## 1.9 (versionCode 10)

- شاشة إعدادات كاملة بدل نافذة النص: بطاقات زجاجية للمظهر واللغة، الملفات (إظهار المخفي، السحب للرجوع)، التخزين والوصول (حالة Shizuku والدليل)، سلة المحذوفات (تفريغ تلقائي بعد أبداً أو 7 أو 30 أو 90 يوم وفتح السلة)، وحول التطبيق بالإصدار وملاحظة عدم وجود إنترنت والتوقيع.
- التوقيع على سطرين: «صنع بواسطة» فوق «AbdElrahman». الخط من assets/name_font.ttf إن وُجد، وإلا خط سيريف مائل غامق بديل.
- نافذة حول القديمة اتشالت.

- New full-screen Settings screen with glass cards: appearance and language, files (show hidden, swipe back), storage and access (Shizuku status and guide), recycle bin (auto-empty after never, 7, 30 or 90 days, open the bin), and About with the version, the no-internet note and the signature.
- The signature is stacked on two lines: Made by above AbdElrahman. It uses a custom font if assets/name_font.ttf exists, otherwise a bold italic serif fallback.
- The old text-only About dialog is gone.

## 1.8 (versionCode 9)

- قوائم Android/data وobb أسلس: أسماء التطبيقات وأيقوناتها تُحل مرة وحدة لكل قائمة في الخلفية وتتخزن، ما فيه نداء PackageManager على الواجهة، والصفوف يُعاد تدويرها. تأثير الضبابية RenderEffect انشال (التدرج الشعاعي شبهه وأخف على البطارية).
- إصلاح المنظف: كل مجموعة تُحسب لوحدها فما تفضي الشاشة لو وحدة فشلت، نص تقدم وقت الفحص، ملخص لما يمكن تنظيفه، حد 300 صف لكل مجموعة، ورسالة واضحة بعدد الملفات المفحوصة وأي خطأ إذا ما لقى شي. الملفات الضخمة تشمل أي شي فوق 1 جيجا.
- مراجعة الثيم الداكن: حوارات وقوائم وحقول مثبّتة بالثيم، بطاقات أفتح مع حد ظاهر، ولون تحديد مقروء.
- اللغة: عربي أو إنجليزي أو حسب النظام (من القائمة والإعدادات) بدون إعادة تشغيل، مع تبديل RTL وLTR.
- توقيع «صنع بواسطة AbdElrahman» في حول التطبيق وتحت ترويسة الدرج وأسفل الرئيسية وشاشة الصلاحية.

- Android/data and obb lists are smoother: app labels and icons resolve once per listing on a background pool and are cached, with no PackageManager call on the UI thread and recycled rows. The RenderEffect background blur was removed (radial gradients look nearly the same and cost less battery).
- Cleaner fixed: each group is computed on its own so one failure cannot empty the screen, with progress text while scanning, a summary of what can be cleaned, a cap of 300 rows per group, and a clear message with the scan count and any error if nothing is found. Huge files now include anything over 1 GB.
- Dark theme audit: themed dialogs, popup menus and input fields, lighter translucent cards with a visible border, a readable selection color.
- Language: Arabic, English or follow system (menu and settings), applied without a restart, with RTL and LTR switching.
- A Made by AbdElrahman signature in About, under the drawer header, at the bottom of Home and on the permission screen.

## 1.7 (versionCode 8)

- المجلدات اللي اسمها اسم حزمة تحافظ على شكل المجلد، وأيقونة التطبيق صغيرة في منتصف جسم المجلد (حوالي 45% من عرضه). ينطبق كمان على مجلدات تحمل اسم تطبيق مثبت (واتساب، تيليجرام...) ما عدا المجلدات القياسية مثل Download وMusic.
- بطاقات الشبكة بارتفاع ثابت فما تتداخل الصفوف ولا تنقص الأسماء. اسم المجلد سطرين كحد أقصى، ومجلد الحزمة يعرض اسم التطبيق وتحته اسم الحزمة بخط أصغر.
- مسافة إضافية أسفل القائمة فلا ينقطع آخر صف تحت حافة الشاشة.
- ملفات النقطة مثل .nomedia تأخذ بلاطة ملف عامة مع شارة صغيرة للمخفي.
- الوصول لـ Android/data عبر Shizuku تأكد من المستخدم إنه يشتغل (436 عنصر) على نسخة 1.5.

- Folders named like an installed package keep the normal folder shape, with the app icon small and centered on the folder body (about 45% of its width). Also applies to folders named like an installed app (WhatsApp, Telegram...), except standard folders such as Download or Music.
- Grid cards have a fixed height, so rows no longer overlap or clip names. Folder names take at most 2 lines, and package folders show the app label with the package name under it in smaller text.
- Extra bottom padding so the last row is not cut by the screen edge.
- Dot files such as .nomedia get a generic file tile with a small hidden badge.
- Shizuku access to Android/data was confirmed working by the user (436 items listed) on the 1.5 build.

## 1.6 (versionCode 7)

- الثيم الافتراضي رجع فاتح (المظهر الزجاجي الفاتح من 1.4). الداكن اختياري من القائمة أو الإعدادات.
- الثيم الداكن اتعدل: خلفية كحلية بنفسجية عميقة، بطاقات شفافة كحلية، نص أبيض، أيقونات أفتح، نسبة حلقة المساحة مقروءة، وشريط الحالة بنفس لون الخلفية.

- Default theme is light again (the bright glass look of 1.4). Dark is opt-in from the menu or settings.
- Dark theme reworked: deep navy-violet background, translucent navy cards, white text, brighter icons, readable storage ring and a status bar that matches the background.

## 1.5 (versionCode 6)

- شاشة دليل Shizuku: 3 خطوات قصيرة بالعربي مع أزرار (فتح Shizuku، فتح خيارات المطوّر، منح الإذن) وسطر حالة. تحل محل الإعداد بضغطة واحدة القديم. لسه بدون صلاحية إنترنت.
- عناوين أقسام بالتاريخ (اليوم، أمس، هذا الأسبوع، هذا الشهر، ثم أسماء الشهور) في قوائم التصنيفات. التصنيفات تفتح الأحدث أولاً.
- السحب لليمين للرجوع، مع مفتاح في القائمة (مفعّل افتراضياً).
- وضع ADB المدمج اتفكر فيه وما اتبنى: يحتاج صلاحية الإنترنت.

- Shizuku guide screen: 3 short Arabic steps with buttons (open Shizuku, open developer options, grant permission) and a status line. Replaces the old one-tap setup. Still no INTERNET permission.
- Date section headers (today, yesterday, this week, this month, then month names) in category lists. Category lists open newest first.
- Swipe right to go back, with a toggle in the menu (on by default).
- A built-in ADB mode was considered and not built, since it needs the INTERNET permission.

## 1.4 (versionCode 5)

- بطاقات زجاجية لعناصر شبكة المجلدات وصفوف القوائم (زوايا مدورة، حد خفيف، ظل ناعم)، شريط علوي شفاف وشريط بحث زجاجي.
- صفوف القوائم: صور مصغرة أكبر وشارات للحجم والتاريخ والمجلد، وشاشة فارغة مرتبة.
- الصور والفيديو في شبكة من 3 أعمدة مع زر تبديل.
- ملفات .trashed-* مخفية دائماً من قوائم الوسائط، وباقي الملفات المخفية تظهر بمفتاح «إظهار المخفي».
- المجلدات اللي اسمها اسم حزمة تطبيق مثبت تعرض أيقونة التطبيق واسمه (صلاحية QUERY_ALL_PACKAGES، بدون إنترنت).
- ثيم فاتح وداكن وحسب النظام.
- المنظف اتكتب من جديد كشاشة اقتراحات: ملفات سلة النظام، مجلدات إعادة التدوير، المجلدات الفارغة، المؤقت والكاش، APK لتطبيقات مثبتة، تنزيلات مكررة، كاش واتساب القديم، تنزيلات غير مكتملة، ملفات ضخمة قديمة (مراجعة فقط). ما يتحدد شي تلقائياً، والحذف يروح لسلة التطبيق أولاً، ولا يُفحص Android/data أبداً.

- Glass cards for folder grid items and list rows (rounded, light border, soft shadow), a translucent app bar and a glass search bar.
- List rows: larger thumbnails, chips for size, date and folder, and a proper empty state.
- Images and videos in a 3-column grid with a toggle.
- .trashed-* files are always hidden from media lists. Other dot files show only with the show-hidden switch.
- Folders named like an installed package show the app icon and label (uses QUERY_ALL_PACKAGES, no internet).
- Light, dark and follow-system themes.
- Cleaner rewritten as a suggestions screen: system trash files, app recycler folders, empty folders, temp and cache items, APKs of installed apps, duplicate downloads, old WhatsApp caches, partial downloads, huge old files (review only). Nothing is selected automatically, deletes go to the app recycle bin first, and Android/data is never scanned.

## 1.3 (versionCode 4)

- كل صف في قوائم التحديد (محلل المساحة، المكررات، اقتراحات التنظيف، السلة، قوائم الملفات الجديدة) صار يبدأ بنفس الصورة المصغرة أو بلاطة النوع الموجودة في الشبكة، وتتحمل بالتدريج.

- Every row in the select-style lists (space analyzer, duplicates, cleanup suggestions, trash, New files groups) now starts with the same lazy thumbnail or type tile as the grid.

## 1.2 (versionCode 3)

- الضغط على عنوان مجموعة في «الملفات الجديدة» يفتح قائمتها كاملة (نفس الفترة ونفس المجلد)، الأحدث أولاً. الضغطة تفتح الملف والضغط المطوّل يحدده.

- Tapping a group header in New files opens that group's full list (same period and folder), newest first. Tap opens a file, long-press selects it.

## 1.1 (versionCode 2)

- الصفحة الرئيسية اتغيرت: أيقونات مرسومة (بدون إيموجي)، حلقة المساحة، بلاطات التصنيفات، شبكة الأدوات.
- معاينات للمحتوى: أول صفحة PDF، معاينة DOCX وXLSX وPPTX والنصوص، شارة الصورة والفيديو مع المدة، غلاف الصوت، أيقونة APK. تتحمل بالتدريج وتتخزن مؤقتاً.
- زر معلومات بملخص قصير عن الملف.
- بطاقات «زجاجية» فوق تدرج بنفسجي (ضبابية على أندرويد 12 فما فوق).
- Shizuku اتكتب من جديد بخدمة UserService وسطر حالة في شاشة المجلد (لسه ما اتجرب على Shizuku حقيقي).
- بلاطة «FILE» عامة للملفات بدون امتداد.

- Home redesigned with drawn vector icons (no emoji), a storage ring, category tiles and a tools grid.
- Content previews: PDF first page, DOCX/XLSX/PPTX/text preview, image and video badges with duration, audio cover art, APK icon. Loaded lazily and cached.
- Info action with a short file summary.
- Frosted glass cards over a violet gradient (blur on Android 12+).
- Shizuku rewritten around a UserService, with a status line in the folder view (not tested against a real Shizuku yet).
- Generic FILE tile for files without an extension.

## 1.0 (versionCode 1)

- أول نسخة: واجهة عربية من اليمين لليسار، تصفح المجلدات، التصنيفات (صور، فيديو، صوت، مستندات، تطبيقات)، نسخ ونقل وإعادة تسمية وحذف ومشاركة، ترتيب وبحث، مساحة التخزين، كاشف الملفات المكررة، تنظيف التنزيلات، اختصار تثبيت APK، صلاحية كل الملفات، وأول محاولة لدعم Shizuku (معروف إنها ما اشتغلت).

- First build: Arabic RTL UI, browse folders, categories (images, video, audio, documents, apps), copy, move, rename, delete, share, sort and search, storage usage, duplicate finder, downloads cleanup, APK install shortcut, all-files access, and a first Shizuku attempt (known not to work).

