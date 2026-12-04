package com.abdelrahman.filemanager;

import android.graphics.Paint;
import android.graphics.Canvas;
import android.app.Activity;
import android.app.AlertDialog;
import android.content.ClipData;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.content.SharedPreferences;
import android.util.LruCache;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.os.StatFs;
import android.provider.Settings;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.view.inputmethod.InputMethodManager;
import android.widget.*;

import java.io.*;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import android.content.pm.PackageInfo;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.BitmapDrawable;
import android.media.ThumbnailUtils;
import android.provider.MediaStore;
import java.security.MessageDigest;
import java.text.DateFormat;
import java.util.*;

public class MainActivity extends Activity {
    static final int P = 0xFF6D28D9, PD = 0xFF4C1D95, PL = 0xFFEDE9FE, BG = 0xFFF5F3FF;
    static final int RED = 0xFFDC2626;
    static int ACP = 0xFF6D28D9, TXT = 0xFF1F1B2E, SUB = 0xFF6B6485, ACC = 0xFF4C1D95, PLc = 0xFFEDE9FE, GL = 0xB8FFFFFF, GLS = 0xCCFFFFFF,
        DRW = 0xFFF8F7FC, DRR = 0xFFECE9F5, DRT = 0xFF55506B, CRUMB = 0x99FFFFFF, CHIP = 0x99EDE9FE, ROWSEL = 0xFFFDE8E8, SELBG = 0xCCC4B5FD, PILLBG = 0xFFFDECEC, PILLTX = 0xFFDC2626;
    static boolean DARK;
    static int ICN = 0xFF6D28D9;
    AlertDialog.Builder dlg() { return new AlertDialog.Builder(this, DARK ? android.R.style.Theme_DeviceDefault_Dialog_Alert : android.R.style.Theme_DeviceDefault_Light_Dialog_Alert); }
    EditText styled(EditText e) {
        e.setTextColor(DARK ? 0xFFFFFFFF : 0xFF1F1B2E);
        e.setHintTextColor(DARK ? 0x99FFFFFF : 0x996B6485);
        return e;
    }
    PopupMenu popup(View anchor) {
        return new PopupMenu(new android.view.ContextThemeWrapper(this, DARK ? android.R.style.Theme_DeviceDefault : android.R.style.Theme_DeviceDefault_Light), anchor);
    }
    int langPref() { return prefs().getInt("lang", 1); }
    void applyLang() {
        int l = langPref();
        Lang.EN = l == 2 || (l == 0 && !Locale.getDefault().getLanguage().equals("ar"));
        if (content != null) content.setLayoutDirection(Lang.EN ? View.LAYOUT_DIRECTION_LTR : View.LAYOUT_DIRECTION_RTL);
    }
    String langName() { return langPref() == 1 ? "العربية" : langPref() == 2 ? "English" : Lang.t("حسب النظام"); }
    void langDialog() {
        String[] o = {"العربية", "English", Lang.t("حسب النظام")};
        int[] map = {1, 2, 0};
        int cur = langPref() == 1 ? 0 : langPref() == 2 ? 1 : 2;
        choose(Lang.t("اللغة"), o, cur, i -> {
            prefs().edit().putInt("lang", map[i]).apply(); applyLang(); closeDrawer(); refreshScreen();
        });
    }
    android.graphics.Typeface nameFont;
    android.graphics.Typeface nameFont() {
        if (nameFont == null) {
            try { nameFont = android.graphics.Typeface.createFromAsset(getAssets(), "name_font.ttf"); }
            catch (Throwable t) { nameFont = android.graphics.Typeface.create(android.graphics.Typeface.SERIF, android.graphics.Typeface.BOLD_ITALIC); }
        }
        return nameFont;
    }
    void openGh() {
        try { startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse("https://github.com/Abdelrahman1144"))); }
        catch (Exception e) { toast(Lang.t("ما فيه متصفح يفتح الرابط")); }
    }
    View sig() {
        LinearLayout c = col();
        c.setGravity(Gravity.CENTER_HORIZONTAL);
        c.setPadding(0, dp(14), 0, dp(18));
        TextView a = label(Lang.t("صنع بواسطة"), 11, SUB, false);
        a.setGravity(Gravity.CENTER);
        c.addView(a, new LinearLayout.LayoutParams(-1, -2));
        TextView b = label("AbdElrahman", 20, ACC, false);
        b.setTypeface(nameFont());
        b.setGravity(Gravity.CENTER);
        b.setTextDirection(View.TEXT_DIRECTION_LTR);
        b.setLetterSpacing(0.04f);
        b.setOnClickListener(v -> openGh());
        c.addView(b, new LinearLayout.LayoutParams(-1, -2));
        return c;
    }
    String themeName() { return themePref() == 1 ? Lang.t("فاتح") : themePref() == 2 ? Lang.t("داكن") : Lang.t("حسب النظام"); }
    LinearLayout sCard(LinearLayout parent, String title) {
        LinearLayout c = glassCard();
        c.setPadding(dp(14), dp(12), dp(14), dp(6));
        TextView h = label(Lang.t(title), 13, ACC, true);
        h.setPadding(dp(4), 0, dp(4), dp(6));
        c.addView(h);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
        lp.setMargins(dp(4), dp(6), dp(4), dp(6));
        parent.addView(c, lp);
        return c;
    }
    void sRow(LinearLayout card, String glyph, String title, String value, Runnable act) {
        LinearLayout r = rowL();
        r.setPadding(dp(4), dp(12), dp(4), dp(12));
        r.addView(gi(glyph, 22, ACC));
        LinearLayout c = col();
        c.setPadding(dp(14), 0, dp(8), 0);
        c.addView(label(Lang.t(title), 15, TXT, false));
        if (value != null && !value.isEmpty()) { TextView v = label(value, 12, SUB, false); v.setPadding(0, dp(2), 0, 0); c.addView(v); }
        r.addView(c, new LinearLayout.LayoutParams(0, -2, 1));
        if (act != null) { r.addView(label("›", 20, SUB, false)); r.setOnClickListener(v -> act.run()); }
        card.addView(r);
    }
    void sSwitch(LinearLayout card, String glyph, String title, String key) {
        LinearLayout r = rowL();
        r.setPadding(dp(4), dp(8), dp(4), dp(8));
        r.addView(gi(glyph, 22, ACC));
        TextView n = label(Lang.t(title), 15, TXT, false);
        n.setPadding(dp(14), 0, dp(8), 0);
        r.addView(n, new LinearLayout.LayoutParams(0, -2, 1));
        Switch sw = new Switch(this);
        sw.setChecked(prefs().getBoolean(key, key.equals("swipeBack")));
        sw.setOnCheckedChangeListener((b, on) -> { prefs().edit().putBoolean(key, on).apply(); if (key.equals("showHidden")) startScan(); });
        r.addView(sw);
        card.addView(r);
    }
    String trashDaysName() { int d = prefs().getInt("trashDays", 0); return d == 0 ? Lang.t("أبداً") : d == 7 ? Lang.t("بعد 7 أيام") : d == 30 ? Lang.t("بعد 30 يوم") : Lang.t("بعد 90 يوم"); }
    void trashDaysDialog() {
        String[] o = {Lang.t("أبداً"), Lang.t("بعد 7 أيام"), Lang.t("بعد 30 يوم"), Lang.t("بعد 90 يوم")};
        int[] map = {0, 7, 30, 90};
        int cur = 0; for (int i = 0; i < 4; i++) if (map[i] == prefs().getInt("trashDays", 0)) cur = i;
        choose(Lang.t("تفريغ السلة تلقائياً"), o, cur, i -> {
            prefs().edit().putInt("trashDays", map[i]).apply(); purgeOldTrash(); showSettings();
        });
    }
    void purgeOldTrash() {
        final int days = prefs().getInt("trashDays", 0);
        if (days <= 0) return;
        pool.execute(() -> {
            try {
                long cutoff = System.currentTimeMillis() - days * 86400000L;
                Map<String, String> m = trashMap();
                boolean ch = false;
                for (String k : new ArrayList<>(m.keySet())) {
                    int u = k.indexOf('_');
                    if (u <= 0) continue;
                    long ts; try { ts = Long.parseLong(k.substring(0, u)); } catch (Exception e) { continue; }
                    if (ts < cutoff) { File tf = new File(trashDir(), k); if (delRec(tf) || !tf.exists()) { m.remove(k); ch = true; } } // keep the entry for a retry when the delete failed
                }
                if (ch) saveTrash(m);
            } catch (Throwable t) { }
        });
    }
    void showSettings() {
        mode = 6; sel.clear();
        LinearLayout page = col();
        page.addView(topBar(Lang.t("الإعدادات"), true));
        ScrollView sv = new ScrollView(this);
        LinearLayout l = col();
        l.setPadding(dp(8), dp(6), dp(8), dp(24));
        sv.addView(l);
        LinearLayout c1 = sCard(l, "المظهر واللغة");
        sRow(c1, "layers", "المظهر", themeName(), this::themeDialog);
        sRow(c1, "phone", "اللغة", langName(), this::langDialog);
        LinearLayout c2 = sCard(l, "الملفات");
        sSwitch(c2, "eye", "إظهار الملفات المخفية", "showHidden");
        sSwitch(c2, "back", "السحب لليمين للرجوع", "swipeBack");
        LinearLayout c3 = sCard(l, "التخزين والوصول");
        sRow(c3, "lock", "الوصول إلى Android/data", Sh.status(this), this::showShizukuGuide);
        sRow(c3, "trash", "تفعيل Shizuku", Lang.t("دليل الإعداد"), this::showShizukuGuide);
        LinearLayout c4 = sCard(l, "السلة");
        sRow(c4, "clock", "تفريغ السلة تلقائياً", trashDaysName(), this::trashDaysDialog);
        sRow(c4, "trash", "فتح السلة", null, () -> showTrash());
        LinearLayout c5 = sCard(l, "عن التطبيق");
        sRow(c5, "info", Lang.t("مدير الملفات 3.7"), Lang.t("بدون إنترنت. كل شي يشتغل على جهازك فقط."), null);
        c5.addView(sig());
        TextView gh = label("github.com/Abdelrahman1144", 13, ACC, false);
        gh.setPaintFlags(gh.getPaintFlags() | android.graphics.Paint.UNDERLINE_TEXT_FLAG);
        gh.setTextDirection(View.TEXT_DIRECTION_LTR);
        gh.setOnClickListener(v -> openGh());
        gh.setGravity(Gravity.CENTER); gh.setTextDirection(View.TEXT_DIRECTION_LTR);
        gh.setPadding(0, 0, 0, dp(10));
        c5.addView(gh, new LinearLayout.LayoutParams(-1, -2));
        page.addView(sv, new LinearLayout.LayoutParams(-1, 0, 1));
        setScreen(page);
    }
    int themePref() { return prefs().getInt("theme", 1); }
    void applyTheme() {
        int t = themePref();
        DARK = t == 2 || (t == 0 && (getResources().getConfiguration().uiMode & android.content.res.Configuration.UI_MODE_NIGHT_MASK) == android.content.res.Configuration.UI_MODE_NIGHT_YES);
        getWindow().setStatusBarColor(DARK ? 0xFF0D1024 : PD);
        if (DARK) {
            TXT = 0xFFFFFFFF; SUB = 0xFFD2CCEE; ACC = 0xFFE4DEFF; PLc = 0xFF2C3166; GL = 0xB8363E80; GLS = 0x88C9BBFF; SELBG = 0xCC5646C9; PILLBG = 0x66DC2626; PILLTX = 0xFFFFB4B4; ICN = 0xFFDDD6FE; ACP = 0xFFD8CCFF;
            DRW = 0xFF12152E; DRR = 0xFF1B1F44; DRT = 0xFFE4DEFF; CRUMB = 0x661B1F44; CHIP = 0x992C3166; ROWSEL = 0x66DC2626;
        } else {
            TXT = 0xFF1F1B2E; SUB = 0xFF6B6485; ACC = 0xFF4C1D95; PLc = 0xFFEDE9FE; GL = 0xB8FFFFFF; GLS = 0xCCFFFFFF; ICN = 0xFF6D28D9; ACP = 0xFF6D28D9; ACP = 0xFF6D28D9; SELBG = 0xCCC4B5FD; PILLBG = 0xFFFDECEC; PILLTX = 0xFFDC2626;
            DRW = 0xFFF8F7FC; DRR = 0xFFECE9F5; DRT = 0xFF55506B; CRUMB = 0x99FFFFFF; CHIP = 0x99EDE9FE; ROWSEL = 0xFFFDE8E8;
        }
        syncLauncherIcon();
    }
    // Launcher icon follows the effective theme: enable one alias, then disable the other (never both off).
    void syncLauncherIcon() {
        try {
            android.content.pm.PackageManager pm = getPackageManager();
            android.content.ComponentName on = new android.content.ComponentName(this, "com.abdelrahman.filemanager." + (DARK ? "IconDark" : "IconLight"));
            android.content.ComponentName off = new android.content.ComponentName(this, "com.abdelrahman.filemanager." + (DARK ? "IconLight" : "IconDark"));
            boolean onOk = pm.getComponentEnabledSetting(on) == android.content.pm.PackageManager.COMPONENT_ENABLED_STATE_ENABLED
                || (!DARK && pm.getComponentEnabledSetting(on) == android.content.pm.PackageManager.COMPONENT_ENABLED_STATE_DEFAULT);
            boolean offOk = pm.getComponentEnabledSetting(off) == android.content.pm.PackageManager.COMPONENT_ENABLED_STATE_DISABLED
                || (DARK && pm.getComponentEnabledSetting(off) == android.content.pm.PackageManager.COMPONENT_ENABLED_STATE_DEFAULT);
            if (onOk && offOk) return;
            pm.setComponentEnabledSetting(on, android.content.pm.PackageManager.COMPONENT_ENABLED_STATE_ENABLED, android.content.pm.PackageManager.DONT_KILL_APP);
            pm.setComponentEnabledSetting(off, android.content.pm.PackageManager.COMPONENT_ENABLED_STATE_DISABLED, android.content.pm.PackageManager.DONT_KILL_APP);
        } catch (Throwable ignored) {}
    }
    void refreshScreen() {
        if (mode == 0) showHome(); else if (mode == 3) showDuplicatesOrCleanupAgain(); else if (mode == 5) showShizukuGuide(); else if (mode == 6) showSettings(); else showFiles();
    }
    void themeDialog() {
        String[] o = {Lang.t("فاتح"), Lang.t("داكن"), Lang.t("حسب النظام")};
        int[] map = {1, 2, 0};
        int cur = themePref() == 1 ? 0 : themePref() == 2 ? 1 : 2;
        choose(Lang.t("المظهر"), o, cur, i -> {
            prefs().edit().putInt("theme", map[i]).apply(); applyTheme(); closeDrawer(); refreshScreen();
        });
    }
    static final String[] CK = {"images", "videos", "audio", "docs", "apks", "downloads", "archives", "all", "excel", "word", "text", "pkg"};
    static final String[] CN = {Lang.t("الصور"), Lang.t("الفيديو"), Lang.t("الصوتيات"), Lang.t("المستندات"), Lang.t("التطبيقات"), Lang.t("التنزيلات"), Lang.t("المضغوطات"), Lang.t("كل الملفات"), "Excel", "Word", Lang.t("نصوص"), "PKG"};
    static final String[] CE = {"🖼️", "🎬", "🎵", "📄", "📦", "⬇️", "🗜️", "🔍", "📊", "📝", "📃", "📦"};
    int ci(String k) { return Arrays.asList(CK).indexOf(k); }
    static final long OLD_DAYS = 90, BIG = 100L * 1024 * 1024;

    static class Item {
        File f; long size, mtime; boolean dir;
        boolean shell;
        Item(File f) { this.f = f; this.dir = f.isDirectory(); this.size = dir ? 0 : f.length(); this.mtime = f.lastModified(); }
        Item(File f, boolean dir, long size, long mtime) { this.f = f; this.dir = dir; this.size = size; this.mtime = mtime; this.shell = true; }
    }
    static class Row { boolean header; String title; Item item; int group; }

    final File root = Environment.getExternalStorageDirectory();
    FrameLayout content;
    int mode; // 0 home, 1 folder, 2 category, 3 select list
    File curDir;
    String catKey;
    volatile List<Item> all = new ArrayList<>();
    volatile boolean scanning;
    List<File> clip = new ArrayList<>();
    boolean clipMove;
    int sortKey = 0; boolean sortDesc = false, sortTouched = false;
    String query = "";
    final LinkedHashSet<String> sel = new LinkedHashSet<>();
    AlertDialog busy;
    Runnable onScanDone;

    // select-list (duplicates / cleanup) state
    List<Row> selRows = new ArrayList<>();
    String selTitle; boolean selGuard;

    int dp(int v) { return (int) (v * getResources().getDisplayMetrics().density + 0.5f); }

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        applyTheme();
        prefs().edit().remove("tabs").remove("tabCur").apply();
        buildLabelMap();
        getWindow().setStatusBarColor(PD);
        content = new FrameLayout(this);
        applyLang();
        setContentView(content);
        getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_PAN);
        try { rikka.shizuku.Shizuku.addBinderReceivedListenerSticky(() -> Sh.connect(MainActivity.this)); } catch (Throwable t) { }
    }

    @Override protected void onDestroy() { super.onDestroy(); }

    // ---------- "Open with" / "Share to" entry ----------
    Intent pendingIn;
    @Override protected void onNewIntent(Intent i) { super.onNewIntent(i); setIntent(i); pendingIn = i; if (hasAccess()) handleIncoming(); }
    boolean incomingChecked;
    void handleIncoming() {
        Intent in = pendingIn;
        if (in == null && !incomingChecked) { in = getIntent(); }
        incomingChecked = true;
        pendingIn = null;
        if (in == null) return;
        String act = in.getAction();
        if (!Intent.ACTION_VIEW.equals(act) && !Intent.ACTION_SEND.equals(act) && !Intent.ACTION_SEND_MULTIPLE.equals(act)) return;
        if ((in.getFlags() & Intent.FLAG_ACTIVITY_LAUNCHED_FROM_HISTORY) != 0) return;
        final ArrayList<Uri> uris = new ArrayList<>();
        if (Intent.ACTION_VIEW.equals(act)) { if (in.getData() != null) uris.add(in.getData()); }
        else if (Intent.ACTION_SEND.equals(act)) { Uri u = in.getParcelableExtra(Intent.EXTRA_STREAM); if (u != null) uris.add(u); }
        else { ArrayList<Uri> l = in.getParcelableArrayListExtra(Intent.EXTRA_STREAM); if (l != null) uris.addAll(l); }
        in.setAction(null);
        if (uris.isEmpty()) return;
        incomingDialog(uris);
    }
    String uriName(Uri u) {
        String n = null;
        if ("file".equals(u.getScheme()) && u.getPath() != null) n = new File(u.getPath()).getName();
        else {
            try (android.database.Cursor c = getContentResolver().query(u, new String[]{android.provider.OpenableColumns.DISPLAY_NAME}, null, null, null)) {
                if (c != null && c.moveToFirst()) n = c.getString(0);
            } catch (Throwable t) { }
            if (n == null && u.getLastPathSegment() != null) n = u.getLastPathSegment();
        }
        if (n == null) n = "file";
        n = n.replace('/', '_').replace('\\', '_').replace("\u0000", "");
        while (n.startsWith(".")) n = n.substring(1);
        if (n.isEmpty()) n = "file";
        return n;
    }
    File uniqueFile(File dir, String name) {
        File f = new File(dir, name);
        if (!f.exists()) return f;
        int dot = name.lastIndexOf('.');
        String b = dot > 0 ? name.substring(0, dot) : name, e = dot > 0 ? name.substring(dot) : "";
        for (int i = 1; i < 10000; i++) { f = new File(dir, b + " (" + i + ")" + e); if (!f.exists()) return f; }
        return new File(dir, b + "_" + System.currentTimeMillis() + e);
    }
    /** Try to find the real file behind a Uri so it can be opened in place, without a copy. */
    File realFile(Uri u) {
        try {
            if ("file".equals(u.getScheme()) && u.getPath() != null) { File f = new File(u.getPath()); return f.isFile() && f.canRead() ? f : null; }
            if (!"content".equals(u.getScheme())) return null;
            if ("com.android.externalstorage.documents".equals(u.getAuthority())) {
                String id = android.provider.DocumentsContract.getDocumentId(u);
                int c = id.indexOf(':');
                if (c > 0 && id.substring(0, c).equalsIgnoreCase("primary")) { File f = new File(root, id.substring(c + 1)); if (f.isFile() && f.canRead()) return f; }
                return null;
            }
            if (u.getAuthority() != null && u.getAuthority().startsWith("media")) {
                try (android.database.Cursor c = getContentResolver().query(u, new String[]{"_data"}, null, null, null)) {
                    if (c != null && c.moveToFirst() && c.getString(0) != null) { File f = new File(c.getString(0)); if (f.isFile() && f.canRead()) return f; }
                }
            }
        } catch (Throwable t) { }
        return null;
    }
    void incomingDialog(ArrayList<Uri> uris) {
        if (uris.size() == 1) { File r = realFile(uris.get(0)); if (r != null && !restricted(r)) { incomingActions(r, false); return; } }
        importUris(uris);
    }
    /** Copies the shared streams into Download, then shows actions for the file. */
    void importUris(ArrayList<Uri> uris) {
        final File dir = new File(root, "Download");
        dir.mkdirs();
        final TextView tv = new TextView(this);
        tv.setText(Lang.t("جاري النسخ…")); tv.setPadding(dp(24), dp(20), dp(24), dp(10));
        final AlertDialog pd = dlg().setTitle(uris.size() == 1 ? uriName(uris.get(0)) : (uris.size() + Lang.t(" ملفات"))).setView(tv).setCancelable(false).create();
        pd.show();
        new Thread(() -> {
            final ArrayList<File> out = new ArrayList<>();
            String err = null;
            for (Uri u : uris) {
                File dst = uniqueFile(dir, uriName(u));
                try (InputStream is = "file".equals(u.getScheme()) ? new FileInputStream(u.getPath()) : getContentResolver().openInputStream(u)) {
                    if (is == null) { err = "x"; continue; }
                    long av = new StatFs(dir.getPath()).getAvailableBytes();
                    try { if (is.available() > 0 && is.available() > av - 8L * 1024 * 1024) { err = "space"; break; } } catch (Throwable t) { }
                    try (OutputStream os = new FileOutputStream(dst)) {
                        byte[] buf = new byte[256 * 1024]; int n;
                        while ((n = is.read(buf)) > 0) os.write(buf, 0, n);
                    }
                    out.add(dst);
                } catch (Throwable t) { dst.delete(); err = "x"; }
            }
            final String fe = err;
            runOnUiThread(() -> {
                try { pd.dismiss(); } catch (Throwable t) { }
                if (out.isEmpty()) { toast(Lang.t(fe != null && fe.equals("space") ? "المساحة الفاضية مش كفاية" : "تعذر قراءة الملف")); return; }
                startScan();
                if (out.size() == 1) incomingActions(out.get(0), true);
                else { curDir = dir; mode = 1; sel.clear(); query = ""; showFiles(); toast(Lang.t("اتحفظت في التنزيلات")); }
            });
        }).start();
    }
    void incomingActions(File f, boolean copied) {
        final boolean arch = Archives.isArchive(f);
        final ArrayList<String> names = new ArrayList<>(); final ArrayList<Runnable> acts = new ArrayList<>();
        names.add(arch ? Lang.t("فك الضغط") : Lang.t("عرض")); acts.add(() -> { if (arch) extractDialog(f); else viewFile(f); });
        if (arch) { names.add(Lang.t("فتح بتطبيق آخر")); acts.add(() -> openExternal(f)); }
        else { names.add(Lang.t("فتح بتطبيق آخر")); acts.add(() -> openExternal(f)); }
        names.add(Lang.t("عرض في المجلد")); acts.add(() -> { curDir = f.getParentFile(); mode = 1; sel.clear(); query = ""; showFiles(); });
        names.add(Lang.t("معلومات")); acts.add(() -> showInfo(f));
        String msg = typeName(f) + "  \u2022  " + fmtL(f.length()) + (copied ? "\n" + Lang.t("اتحفظت نسخة في التنزيلات") : "\n" + f.getParent());
        dlg().setTitle(f.getName()).setMessage(msg)
            .setItems(names.toArray(new String[0]), (d, i) -> acts.get(i).run())
            .setNegativeButton(Lang.t("إلغاء"), null).show();
    }
    static final String TEXT_EXT = " txt log md json xml csv tsv ini cfg conf properties yml yaml html htm css js java kt gradle sh py c h cpp srt vtt gpx kml ";
    void viewFile(File f) {
        String e = ext(f);
        try {
            if (inCat(new Item(f), "images") && !e.equals("heic")) {
                BitmapFactory.Options o = new BitmapFactory.Options(); o.inJustDecodeBounds = true;
                BitmapFactory.decodeFile(f.getPath(), o);
                int ss = 1; while (o.outWidth / ss > 2048 || o.outHeight / ss > 2048) ss *= 2;
                o = new BitmapFactory.Options(); o.inSampleSize = ss;
                Bitmap bm = BitmapFactory.decodeFile(f.getPath(), o);
                if (bm != null) {
                    ImageView iv = new ImageView(this); iv.setImageBitmap(bm); iv.setAdjustViewBounds(true); iv.setPadding(dp(8), dp(8), dp(8), dp(8));
                    dlg().setTitle(f.getName()).setView(iv).setPositiveButton(Lang.t("تمام"), null).show();
                    return;
                }
            }
            if (f.length() <= 2L * 1024 * 1024) {
                byte[] data = new byte[(int) f.length()];
                try (FileInputStream is = new FileInputStream(f)) { int n = 0, r; while (n < data.length && (r = is.read(data, n, data.length - n)) > 0) n += r; }
                boolean text = TEXT_EXT.contains(" " + e + " ");
                if (!text) { text = data.length > 0; for (int i = 0; i < Math.min(4096, data.length); i++) if (data[i] == 0) { text = false; break; } }
                if (text) {
                    TextView t = new TextView(this);
                    t.setText(new String(data, java.nio.charset.StandardCharsets.UTF_8));
                    t.setTypeface(Typeface.MONOSPACE); t.setTextSize(12); t.setTextIsSelectable(true);
                    t.setPadding(dp(16), dp(8), dp(16), dp(8));
                    ScrollView sv = new ScrollView(this); sv.addView(t);
                    dlg().setTitle(f.getName()).setView(sv).setPositiveButton(Lang.t("تمام"), null).show();
                    return;
                }
            }
        } catch (Throwable t) { }
        if (inCat(new Item(f), "images") || inCat(new Item(f), "videos") || inCat(new Item(f), "audio") || e.equals("pdf") || inCat(new Item(f), "docs")) openExternal(f);
        else showInfo(f);
    }

    @Override protected void onResume() {
        super.onResume();
        Sh.connect(this);
        if (!hasAccess()) { showPermission(); return; }
        purgeOldTrash();
        if (mode == 0 || content.getChildCount() == 0 || permScreen) { permScreen = false; mode = 0; showHome(); startScan(); }
        handleIncoming();
    }
    boolean permScreen;

    boolean hasAccess() {
        if (Build.VERSION.SDK_INT >= 30) return Environment.isExternalStorageManager();
        return checkSelfPermission(android.Manifest.permission.WRITE_EXTERNAL_STORAGE) == PackageManager.PERMISSION_GRANTED;
    }

    @Override public void onRequestPermissionsResult(int c, String[] p, int[] r) {
        if (hasAccess()) { permScreen = false; mode = 0; showHome(); startScan(); }
    }

    void showPermission() {
        permScreen = true;
        LinearLayout l = col();
        l.setGravity(Gravity.CENTER);
        l.setPadding(dp(32), dp(32), dp(32), dp(32));
        l.addView(iconCircle("folder", 88, P, Color.WHITE));
        l.addView(space(16));
        l.addView(label(Lang.t("مدير الملفات يحتاج صلاحية الوصول لكل الملفات"), 18, TXT, true));
        TextView d = label(Lang.t("بدونها ما يقدر يعرض المجلدات ولا ينظف التنزيلات. التطبيق بدون إنترنت ولا يرسل أي شي خارج جهازك."), 14, SUB, false);
        d.setGravity(Gravity.CENTER);
        l.addView(d);
        TextView go = button(Lang.t("السماح بالوصول"), P, Color.WHITE);
        go.setOnClickListener(v -> {
            if (Build.VERSION.SDK_INT >= 30) {
                try {
                    startActivity(new Intent(Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION, Uri.parse("package:" + getPackageName())));
                } catch (Exception e) {
                    startActivity(new Intent(Settings.ACTION_MANAGE_ALL_FILES_ACCESS_PERMISSION));
                }
            } else {
                requestPermissions(new String[]{android.Manifest.permission.READ_EXTERNAL_STORAGE, android.Manifest.permission.WRITE_EXTERNAL_STORAGE}, 1);
            }
        });
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-2, -2);
        lp.topMargin = dp(24);
        l.addView(go, lp);
        l.addView(sig());
        setScreen(l);
    }

    // ---------- helpers: views ----------
    LinearLayout col() { LinearLayout l = new LinearLayout(this); l.setOrientation(LinearLayout.VERTICAL); return l; }
    LinearLayout rowL() { LinearLayout l = new LinearLayout(this); l.setOrientation(LinearLayout.HORIZONTAL); l.setGravity(Gravity.CENTER_VERTICAL); return l; }
    TextView label(String s, int sp, int color, boolean bold) {
        TextView t = new TextView(this);
        t.setText(s); t.setTextSize(sp); t.setTextColor(color);
        if (bold) t.setTypeface(Typeface.DEFAULT_BOLD);
        return t;
    }
    TextView button(String s, int bg, int fg) {
        TextView t = label(s, 14, fg, true);
        t.setGravity(Gravity.CENTER);
        t.setPadding(dp(14), dp(10), dp(14), dp(10));
        t.setBackground(round(bg, 12));
        return t;
    }
    GradientDrawable round(int color, int r) {
        GradientDrawable g = new GradientDrawable();
        g.setColor(color); g.setCornerRadius(dp(r));
        return g;
    }
    void setScreen(View v) {
        drawer = null;
        content.removeAllViews();
        content.addView(new Icons.Bg(this), new FrameLayout.LayoutParams(-1, -1));
        content.addView(v, new FrameLayout.LayoutParams(-1, -1));
    }
    View space(int h) { View v = new View(this); v.setLayoutParams(new LinearLayout.LayoutParams(1, dp(h))); return v; }
    void toast(String s) { Toast.makeText(this, s, Toast.LENGTH_SHORT).show(); }

    View topBar(String title, boolean back) {
        LinearLayout bar = rowL();
        GradientDrawable g = new GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT, new int[]{0xEE6D28D9, 0xEE8B5CF6});
        bar.setBackground(g);
        bar.setPadding(dp(8), dp(10), dp(8), dp(10));
        if (back) {
            View b = gi("back", 22, Color.WHITE);
            b.setOnClickListener(v -> onBackPressed());
            bar.addView(b, new LinearLayout.LayoutParams(dp(44), dp(36)));
        }
        TextView t = label(title, 18, Color.WHITE, true);
        t.setSingleLine(true);
        t.setEllipsize(android.text.TextUtils.TruncateAt.START);
        bar.addView(t, new LinearLayout.LayoutParams(0, -2, 1));
        return bar;
    }

    // ---------- formatting ----------
    static String fmt(long b) {
        if (b < 1024) return b + " B";
        double v = b / 1024.0; String[] u = {"KB", "MB", "GB", "TB"}; int i = 0;
        while (v >= 1024 && i < 3) { v /= 1024; i++; }
        return String.format(Locale.US, v >= 100 ? "%.0f %s" : "%.1f %s", v, u[i]);
    }
    /** Size text in the current app language: Arabic digits and units on Arabic, MB/GB on English. */
    static String fmtL(long b) {
        if (Lang.EN) return fmt(b);
        String[] u = {"بايت", "كيلوبايت", "ميجابايت", "جيجابايت", "تيرابايت"};
        double v = b; int i = 0;
        while (v >= 1024 && i < 4) { v /= 1024; i++; }
        String n = i == 0 ? String.valueOf(b) : String.format(Locale.US, v >= 100 ? "%.0f" : "%.1f", v);
        StringBuilder sb = new StringBuilder();
        for (char c : n.toCharArray()) sb.append(c >= '0' && c <= '9' ? (char) ('٠' + (c - '0')) : c == '.' ? '٫' : c);
        return sb + " " + u[i];
    }
    static long sizeOf(File f, java.util.concurrent.atomic.AtomicBoolean stop) {
        if (stop.get()) return 0;
        if (!f.isDirectory()) return f.length();
        if (PathGuard.isLink(f)) return 0;
        long t = 0; File[] fs = f.listFiles();
        if (fs != null) for (File c : fs) { if (stop.get()) return t; t += sizeOf(c, stop); }
        return t;
    }
    /** Shows the dialog at once with "calculating...", then fills in the count total in the background. The dialog never waits for it. */
    void showWithSize(AlertDialog.Builder b, String base, List<File> files) {
        final String lbl = files.size() == 1 ? Lang.t("الحجم: ") : Lang.t("الحجم الإجمالي: ");
        b.setMessage(base + "\n\n" + lbl + Lang.t("جارٍ الحساب…"));
        final AlertDialog d = b.create();
        final java.util.concurrent.atomic.AtomicBoolean stop = new java.util.concurrent.atomic.AtomicBoolean(false);
        d.setOnDismissListener(x -> stop.set(true));
        d.show();
        pool.execute(() -> {
            long tot = 0; boolean skipped = false;
            for (File f : files) { if (restricted(f)) { skipped = true; continue; } tot += sizeOf(f, stop); }
            if (stop.get()) return;
            final String txt = base + "\n\n" + lbl + fmtL(tot) + (skipped ? Lang.t(" (من غير عناصر Android/data)") : "");
            runOnUiThread(() -> { if (d.isShowing()) d.setMessage(txt); });
        });
    }
    String date(long t) { return DateFormat.getDateInstance(DateFormat.MEDIUM).format(new Date(t)); }
    static String ext(File f) {
        String n = f.getName(); int i = n.lastIndexOf('.');
        String e = i < 0 ? "" : n.substring(i + 1).toLowerCase(Locale.ROOT);
        if (e.isEmpty() && f.isFile()) return sniff(f);
        return e;
    }
    static final java.util.concurrent.ConcurrentHashMap<String, String> SNIFF = new java.util.concurrent.ConcurrentHashMap<>();
    static String sniff(File f) {
        String key = f.getPath() + "|" + f.lastModified();
        String c = SNIFF.get(key);
        if (c != null) return c;
        String r = "";
        try (java.io.FileInputStream in = new java.io.FileInputStream(f)) {
            byte[] b = new byte[16]; int n = in.read(b); if (n < 0) n = 0;
            String h = new String(b, 0, n, java.nio.charset.StandardCharsets.ISO_8859_1);
            if (h.startsWith("%PDF")) r = "pdf";
            else if (n >= 3 && (b[0] & 255) == 0xFF && (b[1] & 255) == 0xD8) r = "jpg";
            else if (n >= 4 && (b[0] & 255) == 0x89 && h.startsWith("\u0089PNG")) r = "png";
            else if (h.startsWith("GIF8")) r = "gif";
            else if (h.startsWith("RIFF") && n >= 12 && h.startsWith("WEBP", 8)) r = "webp";
            else if (h.startsWith("OggS")) r = "ogg";
            else if (h.startsWith("ID3")) r = "mp3";
            else if (n >= 12 && h.startsWith("ftyp", 4)) r = h.startsWith("M4A", 8) ? "m4a" : "mp4";
            else if (h.startsWith("PK\u0003\u0004")) r = zipKind(f);
            else if (h.startsWith("\u00D0\u00CF\u0011\u00E0")) r = "doc";
            else if (n >= 2 && h.startsWith("#!AMR")) r = "amr";
        } catch (Exception ignored) {}
        SNIFF.put(key, r);
        return r;
    }
    static String zipKind(File f) {
        try (java.util.zip.ZipFile z = new java.util.zip.ZipFile(f)) {
            if (z.getEntry("word/document.xml") != null) return "docx";
            if (z.getEntry("xl/workbook.xml") != null) return "xlsx";
            if (z.getEntry("ppt/presentation.xml") != null) return "pptx";
            if (z.getEntry("AndroidManifest.xml") != null) return "apk";
        } catch (Exception ignored) {}
        return "zip";
    }
    static String shownName(File f) {
        String n = f.getName();
        if (n.endsWith(".") || n.lastIndexOf('.') < 0) { String e = ext(f); if (!e.isEmpty()) return (n.endsWith(".") ? n : n + ".") + e; }
        return n;
    }
    static boolean in(String e, String list) { return (" " + list + " ").contains(" " + e + " "); }
    String emoji(Item it) {
        if (it.dir) return "📁";
        String e = ext(it.f);
        if (in(e, "jpg jpeg png gif webp bmp heic")) return "🖼️";
        if (in(e, "mp4 mkv avi mov 3gp webm ts m4v")) return "🎬";
        if (in(e, "mp3 m4a wav ogg flac aac opus amr")) return "🎵";
        if (e.equals("apk")) return "📦";
        if (in(e, "zip rar 7z tar gz")) return "🗜️";
        if (in(e, "pdf doc docx xls xlsx ppt pptx txt csv odt epub")) return "📄";
        return "📃";
    }
    boolean inCat(Item it, String key) {
        String e = ext(it.f);
        switch (key) {
            case "images": return in(e, "jpg jpeg png gif webp bmp heic");
            case "videos": return in(e, "mp4 mkv avi mov 3gp webm ts m4v");
            case "audio": return in(e, "mp3 m4a wav ogg flac aac opus amr");
            case "docs": return in(e, "pdf doc docx xls xlsx ppt pptx txt csv odt epub rtf");
            case "apks": return e.equals("apk");
            case "downloads": return it.f.getPath().startsWith(new File(root, "Download").getPath() + "/");
            case "excel": return in(e, "xlsx xls xlsm xlsb ods");
            case "word": return in(e, "doc docx docm odt rtf");
            case "text": return in(e, "txt log md");
            case "pkg": return e.equals("pkg");
            case "archives": return in(e, "zip rar 7z tar gz tgz bz2 xz");
            case "all": return true;
        }
        return false;
    }

    // ---------- scan ----------
    void startScan() {
        if (scanning) return;
        scanning = true;
        new Thread(() -> {
            ArrayList<Item> out = new ArrayList<>();
            ArrayDeque<File> st = new ArrayDeque<>();
            st.push(root);
            final Set<String> hid = hiddenSet();
            while (!st.isEmpty()) {
                File d = st.pop();
                File[] fs = d.listFiles();
                if (fs == null) continue;
                for (File f : fs) {
                    String n = f.getName();
                    if (f.isDirectory()) {
                        if (n.startsWith(".") || hid.contains(f.getPath())) continue;
                        if (d.equals(root) && n.equals("Android")) continue;
                        st.push(f);
                    } else out.add(new Item(f));
                }
            }
            all = out;
            scanning = false;
            runOnUiThread(() -> {
                if (mode == 0) showHome();
                else if (mode == 2) showFiles();
                if (onScanDone != null) { Runnable r = onScanDone; onScanDone = null; r.run(); }
            });
        }).start();
    }

    // ---------- thumbnails / bookmarks ----------
    final LruCache<String, Bitmap> thumbs = new LruCache<>(80);
    final ExecutorService pool = Executors.newFixedThreadPool(2);
    boolean hasThumb(Item it) { return !it.dir && Thumbs.has(ext(it.f)) && (!it.shell || Sh.granted()); }
    void loadThumb(Item it, ImageView iv, int px, View base) {
        File f = it.f;
        Bitmap b = thumbs.get(f.getPath());
        iv.setTag(f.getPath());
        if (b != null) { iv.setImageBitmap(b); if (base != null) base.setVisibility(View.INVISIBLE); return; }
        iv.setImageDrawable(null);
        final String e = ext(f);
        pool.execute(() -> {
            try {
                if (!f.getPath().equals(iv.getTag())) return;
                Bitmap bm;
                if (it.shell) {
                    bm = diskGet(it, px);
                    if (bm == null) {
                        bm = Thumbs.makeShell(this, f, e, px, it.size);
                        if (bm != null) diskPut(it, px, bm);
                        else if (!Sh.lastErr.isEmpty() && Sh.lastErr.matches("(open|thumb|video|audio|pdf):.*")) { final String er = Sh.lastErr; runOnUiThread(() -> { if (statusTv != null) statusTv.setText(Lang.t("تعذر عرض المعاينة عبر Shizuku: ") + er); }); }
                    }
                } else bm = Thumbs.make(this, f, e, px);
                if (bm == null) return;
                final Bitmap fb = bm;
                thumbs.put(f.getPath(), fb);
                runOnUiThread(() -> { if (f.getPath().equals(iv.getTag())) { iv.setImageBitmap(fb); if (base != null) base.setVisibility(View.INVISIBLE); } });
            } catch (Throwable t) { }
        });
    }

    File thDir() { File d = new File(getCacheDir(), "th"); d.mkdirs(); return d; }
    File thFile(Item it, int px) {
        String k = it.f.getPath() + "|" + it.mtime + "|" + it.size + "|" + px;
        return new File(thDir(), Integer.toHexString(k.hashCode()) + "_" + Integer.toHexString(k.length()) + ".png");
    }
    Bitmap diskGet(Item it, int px) {
        File c = thFile(it, px);
        if (!c.exists()) return null;
        c.setLastModified(System.currentTimeMillis());
        return android.graphics.BitmapFactory.decodeFile(c.getPath());
    }
    void diskPut(Item it, int px, Bitmap b) {
        try (OutputStream o = new FileOutputStream(thFile(it, px))) { b.compress(Bitmap.CompressFormat.PNG, 90, o); } catch (Exception ignored) { }
        File[] fs = thDir().listFiles();
        if (fs == null) return;
        long tot = 0; for (File f : fs) tot += f.length();
        if (tot > 40L << 20) {
            Arrays.sort(fs, (x, y) -> Long.compare(x.lastModified(), y.lastModified()));
            for (File f : fs) { if (tot <= 30L << 20) break; tot -= f.length(); f.delete(); }
        }
    }
    SharedPreferences prefs() { return getSharedPreferences("fm", MODE_PRIVATE); }
    List<File> bookmarks() {
        Set<String> s = prefs().getStringSet("bm", null);
        List<File> out = new ArrayList<>();
        if (s == null) {
            for (String n : new String[]{"Download", "DCIM", "Pictures"}) { File f = new File(root, n); if (f.isDirectory()) out.add(f); }
        } else for (String p : s) { File f = new File(p); out.add(f); }
        Collections.sort(out);
        return out;
    }
    void saveBookmarks(List<File> l) {
        Set<String> s = new HashSet<>();
        for (File f : l) s.add(f.getPath());
        prefs().edit().putStringSet("bm", s).apply();
    }

    // ---------- glass helpers ----------
    GradientDrawable glassBg(int radiusDp) {
        GradientDrawable g = new GradientDrawable();
        g.setColor(GL);
        g.setCornerRadius(dp(radiusDp));
        g.setStroke(dp(1), GLS);
        return g;
    }
    TextView chip(String t) {
        TextView c = label(t, 11, ACC, false);
        c.setSingleLine(true); c.setEllipsize(android.text.TextUtils.TruncateAt.END);
        c.setPadding(dp(8), dp(2), dp(8), dp(2));
        c.setBackground(round(CHIP, 10));
        return c;
    }
    final java.util.concurrent.ConcurrentHashMap<String, String> appLbl = new java.util.concurrent.ConcurrentHashMap<>();
    final LruCache<String, Bitmap> appIcons = new LruCache<>(240);
    volatile int prefetchGen;
    /** UI-thread safe: reads the cache only. Returns the app label or null. */
    String appLabel(String n) {
        if (n == null) return null;
        String c = appLbl.get(n);
        return (c == null || c.isEmpty()) ? null : c;
    }
    /** Resolves labels and 96px icons for every package-like folder, once per listing, off the UI thread. */
    void prefetchApps(List<Item> items) {
        final int gen = ++prefetchGen;
        final List<File> dirs = new ArrayList<>();
        for (Item it : items) if (it.dir) dirs.add(it.f);
        if (dirs.isEmpty()) return;
        pool.execute(() -> {
            boolean changed = false;
            PackageManager pm = getPackageManager();
            for (int w = 0; w < 10 && labelMap == null; w++) { try { Thread.sleep(100); } catch (Exception e) { } }
            for (File d : dirs) {
                if (gen != prefetchGen) return;
                String n = d.getName();
                if (n.matches("[a-zA-Z][a-zA-Z0-9_]*(\\.[a-zA-Z0-9_]+)+") && !appLbl.containsKey(n)) {
                    try { appLbl.put(n, String.valueOf(pm.getApplicationLabel(pm.getApplicationInfo(n, 0)))); changed = true; }
                    catch (Exception e) { appLbl.put(n, ""); }
                }
                String pk = pkgOf(d);
                if (pk != null && appIcons.get(pk) == null) {
                    try {
                        Drawable dr = pm.getApplicationIcon(pk);
                        Bitmap b = Bitmap.createBitmap(96, 96, Bitmap.Config.ARGB_8888);
                        android.graphics.Canvas cv = new android.graphics.Canvas(b); dr.setBounds(0, 0, 96, 96); dr.draw(cv);
                        appIcons.put(pk, b); changed = true;
                        if (appLbl.get(pk) == null) appLbl.put(pk, String.valueOf(pm.getApplicationLabel(pm.getApplicationInfo(pk, 0))));
                    } catch (Exception e) { }
                }
            }
            if (changed && gen == prefetchGen) runOnUiThread(() -> { if (fa != null && gen == prefetchGen) fa.notifyDataSetChanged(); });
        });
    }
    volatile HashMap<String, String> labelMap;
    void buildLabelMap() {
        new Thread(() -> {
            HashMap<String, String> m = new HashMap<>();
            try {
                PackageManager pm = getPackageManager();
                for (android.content.pm.ApplicationInfo ai : pm.getInstalledApplications(0)) {
                    if (pm.getLaunchIntentForPackage(ai.packageName) == null) continue;
                    String l = String.valueOf(pm.getApplicationLabel(ai)).toLowerCase(Locale.ROOT).replace(" ", "");
                    if (!l.isEmpty() && !m.containsKey(l)) m.put(l, ai.packageName);
                }
            } catch (Throwable t) { }
            labelMap = m;
        }).start();
    }
    /** Package whose icon belongs on this folder: the folder is named like an installed package, or like an installed app. */
    String pkgOf(File dir) {
        String n = dir.getName();
        if (appLbl.containsKey(n) && !appLbl.get(n).isEmpty()) return n;
        if (STD_DIRS.contains(n) || n.equals("Android") || n.startsWith(".")) return null;
        HashMap<String, String> m = labelMap;
        return m == null ? null : m.get(n.toLowerCase(Locale.ROOT).replace(" ", ""));
    }
    LinearLayout glassCard() {
        LinearLayout c = col();
        c.setBackground(glassBg(22));
        c.setPadding(dp(16), dp(14), dp(16), dp(14));
        if (Build.VERSION.SDK_INT >= 21) c.setElevation(dp(2));
        return c;
    }
    View gi(String name, int sizeDp, int color) {
        View v = new Icons.Glyph(this, name, color);
        v.setLayoutParams(new LinearLayout.LayoutParams(dp(sizeDp), dp(sizeDp)));
        return v;
    }
    View iconCircle(String glyph, int circleDp, int bg, int fg) {
        FrameLayout f = new FrameLayout(this);
        f.setBackground(round(bg, circleDp / 2));
        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(dp(circleDp * 11 / 20), dp(circleDp * 11 / 20));
        lp.gravity = Gravity.CENTER;
        View g = new Icons.Glyph(this, glyph, fg);
        f.addView(g, lp);
        f.setLayoutParams(new LinearLayout.LayoutParams(dp(circleDp), dp(circleDp)));
        return f;
    }

    // ---------- home ----------
    void showHome() {
        mode = 0; sel.clear(); query = "";
        LinearLayout page = col();

        LinearLayout bar = rowL();
        bar.setPadding(dp(10), dp(14), dp(10), dp(8));
        View menu = gi("menu", 26, ACC);
        menu.setPadding(dp(4), dp(4), dp(4), dp(4));
        menu.setOnClickListener(v -> openDrawer());
        bar.addView(menu, new LinearLayout.LayoutParams(dp(44), dp(44)));
        TextView title = label(Lang.t("ملفاتي"), 22, ACC, true);
        title.setPadding(dp(8), 0, dp(8), 0);
        bar.addView(title, new LinearLayout.LayoutParams(0, -2, 1));
        View sb = gi("search", 24, ACC);
        sb.setOnClickListener(v -> openSearch());
        bar.addView(sb, new LinearLayout.LayoutParams(dp(44), dp(44)));
        View more = gi("more", 24, ACC);
        more.setOnClickListener(v -> mainMenu(v));
        bar.addView(more, new LinearLayout.LayoutParams(dp(44), dp(44)));
        page.addView(bar);
        if (tabs != null && curTab < tabs.size()) { tabs.get(curTab).dir = null; if (tabs.size() > 1) page.addView(tabStrip()); }

        ScrollView sv = new ScrollView(this);
        sv.setVerticalScrollBarEnabled(false);
        LinearLayout body = col();
        body.setPadding(dp(14), dp(4), dp(14), dp(28));
        sv.addView(body);
        page.addView(sv, new LinearLayout.LayoutParams(-1, 0, 1));

        // category sizes
        String[] ck = {"images", "videos", "docs", "audio", "apks"};
        long[] csz = new long[5]; long[] cnt = new long[5]; long totalKnown = 0;
        for (Item it : all) for (int i = 0; i < 5; i++) if (inCat(it, ck[i])) { csz[i] += it.size; cnt[i]++; totalKnown += it.size; break; }

        // hero: storage
        StatFs sf = new StatFs(root.getPath());
        long total = sf.getTotalBytes(), free = sf.getAvailableBytes(), used = total - free;
        int pct = (int) (used * 100 / Math.max(1, total));
        LinearLayout hero = glassCard();
        LinearLayout hr = rowL();
        View ring = new Icons.Ring(this, pct);
        hr.addView(ring, new LinearLayout.LayoutParams(dp(84), dp(84)));
        LinearLayout ht = col();
        ht.setPadding(dp(14), 0, 0, 0);
        ht.addView(label(Lang.t("التخزين الداخلي"), 17, TXT, true));
        ht.addView(label(Lang.t("مستخدم ") + fmt(used), 13, SUB, false));
        ht.addView(label(Lang.t("متاح ") + fmt(free) + Lang.t(" من ") + fmt(total), 13, SUB, false));
        hr.addView(ht);
        hr.setOnClickListener(v -> { curDir = root; mode = 1; sel.clear(); query = ""; showFiles(); });
        hero.addView(hr);
        // segmented bar
        LinearLayout seg = rowL();
        seg.setBackground(round(DARK ? 0x33FFFFFF : (0x22000000 | (PD & 0xFFFFFF)), 6));
        int[] segCol = {0xFF7C3AED, 0xFF9333EA, 0xFF6D28D9, 0xFFA855F7, 0xFF5B21B6};
        long denom = Math.max(1, used);
        for (int i = 0; i < 5; i++) {
            if (csz[i] <= 0) continue;
            View b = new View(this);
            b.setBackground(round(segCol[i], 3));
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, dp(8), Math.max(0.5f, csz[i] * 100f / denom));
            lp.setMargins(0, 0, dp(2), 0);
            seg.addView(b, lp);
        }
        View rest = new View(this);
        seg.addView(rest, new LinearLayout.LayoutParams(0, dp(8), Math.max(1f, (denom - totalKnown) * 100f / denom)));
        LinearLayout.LayoutParams sl = new LinearLayout.LayoutParams(-1, dp(8));
        sl.topMargin = dp(14);
        hero.addView(seg, sl);
        body.addView(hero);
        body.addView(space(12));

        // category tiles
        String[] cn = {Lang.t("الصور"), Lang.t("الفيديو"), Lang.t("المستندات"), Lang.t("الصوتيات"), Lang.t("التطبيقات")};
        String[] cg = {"image", "video", "doc", "music", "apk"};
        LinearLayout cats = rowL();
        for (int i = 0; i < 5; i++) {
            final String key = ck[i];
            LinearLayout c = col();
            c.setGravity(Gravity.CENTER_HORIZONTAL);
            c.setBackground(glassBg(18));
            c.setPadding(dp(2), dp(12), dp(2), dp(10));
            c.addView(iconCircle(cg[i], 40, segCol[i], Color.WHITE));
            TextView t = label(cn[i], 12, TXT, true);
            t.setGravity(Gravity.CENTER); t.setSingleLine(true);
            t.setPadding(0, dp(6), 0, 0);
            c.addView(t);
            TextView n = label(scanning && all.isEmpty() ? "…" : String.valueOf(cnt[i]), 11, SUB, false);
            n.setGravity(Gravity.CENTER);
            c.addView(n);
            c.setOnClickListener(v -> openCategory(key));
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, -2, 1);
            lp.setMargins(dp(3), 0, dp(3), 0);
            cats.addView(c, lp);
        }
        body.addView(cats);
        body.addView(space(8));
        String[] k2 = {"archives", "pkg", "excel", "word", "text"};
        String[] n2 = {Lang.t("المضغوطات"), "PKG", "Excel", "Word", Lang.t("نصوص")};
        String[] g2 = {"archive", "pkg", "excel", "word", "text"};
        int[] c2 = {0xFF6D28D9, 0xFF5B21B6, 0xFF7C3AED, 0xFF9333EA, 0xFFA855F7};
        LinearLayout cats2 = rowL();
        for (int i = 0; i < 5; i++) {
            final String key = k2[i];
            long cn2 = 0; for (Item it : all) if (inCat(it, key)) cn2++;
            LinearLayout c = col();
            c.setGravity(Gravity.CENTER_HORIZONTAL);
            c.setBackground(glassBg(18));
            c.setPadding(dp(2), dp(12), dp(2), dp(10));
            c.addView(iconCircle(g2[i], 40, c2[i], Color.WHITE));
            TextView t = label(n2[i], 12, TXT, true);
            t.setGravity(Gravity.CENTER); t.setSingleLine(true);
            t.setPadding(0, dp(6), 0, 0);
            c.addView(t);
            TextView n = label(scanning && all.isEmpty() ? "…" : String.valueOf(cn2), 11, SUB, false);
            n.setGravity(Gravity.CENTER);
            c.addView(n);
            c.setOnClickListener(v -> openCategory(key));
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, -2, 1);
            lp.setMargins(dp(3), 0, dp(3), 0);
            cats2.addView(c, lp);
        }
        body.addView(cats2);
        body.addView(space(12));

        // analyzer
        LinearLayout an = glassCard();
        an.setOrientation(LinearLayout.HORIZONTAL);
        an.setGravity(Gravity.CENTER_VERTICAL);
        an.addView(iconCircle("chart", 44, PLc, ICN));
        LinearLayout at = col();
        at.setPadding(dp(12), 0, 0, 0);
        at.addView(label(Lang.t("محلل المساحة"), 15, TXT, true));
        at.addView(label(Lang.t("أكبر 100 ملف على جهازك"), 12, SUB, false));
        an.addView(at, new LinearLayout.LayoutParams(0, -2, 1));
        an.addView(gi("back", 18, SUB));
        an.setOnClickListener(v -> showAnalyzer());
        body.addView(an);
        body.addView(space(12));

        // tools grid
        LinearLayout tools = glassCard();
        tools.setPadding(dp(6), dp(10), dp(6), dp(10));
        String[][] tl = {
            {"broom", Lang.t("المنظف")}, {"copy", Lang.t("المكرر")}, {"archive", Lang.t("المضغوطات")}, {"trash", Lang.t("السلة")}, {"download", Lang.t("التنزيلات")},
            {"folder", Lang.t("المجلدات")}, {"lock", "Android/data"}, {"clock", Lang.t("الأحدث")}, {"refresh", Lang.t("تحديث")}, {"info", Lang.t("عن التطبيق")}};
        for (int r = 0; r < 2; r++) {
            LinearLayout line = rowL();
            for (int c = 0; c < 5; c++) {
                final int idx = r * 5 + c;
                LinearLayout cell = col();
                cell.setGravity(Gravity.CENTER_HORIZONTAL);
                cell.setPadding(0, dp(8), 0, dp(8));
                cell.addView(iconCircle(tl[idx][0], 44, PLc, ICN));
                TextView t = label(tl[idx][1], 11, TXT, false);
                t.setGravity(Gravity.CENTER); t.setSingleLine(true);
                t.setPadding(0, dp(5), 0, 0);
                cell.addView(t);
                cell.setOnClickListener(v -> tool(idx));
                line.addView(cell, new LinearLayout.LayoutParams(0, -2, 1));
            }
            tools.addView(line);
        }
        body.addView(tools);
        body.addView(space(12));

        // new files
        LinearLayout nf = glassCard();
        nf.addView(label(Lang.t("الملفات الجديدة"), 16, TXT, true));
        if (scanning && all.isEmpty()) nf.addView(label(Lang.t("جارٍ الفحص…"), 12, SUB, false));
        else addNewFiles(nf);
        body.addView(nf);
        body.addView(space(12));

        // bookmarks
        LinearLayout bm = glassCard();
        bm.addView(label(Lang.t("المفضلة"), 16, TXT, true));
        List<File> bl = bookmarks();
        if (bl.isEmpty()) {
            TextView h = label(Lang.t("حدّد مجلداً في التصفح واضغط ★ لإضافته هنا"), 12, SUB, false);
            h.setPadding(0, dp(6), 0, 0);
            bm.addView(h);
        }
        for (File f : bl) {
            LinearLayout r = rowL();
            r.setPadding(0, dp(10), 0, dp(4));
            r.addView(gi("star", 16, 0xFF8B5CF6));
            TextView t = label("  " + f.getName() + "   " + f.getParent().replace(root.getPath(), ""), 14, TXT, false);
            t.setSingleLine(true);
            r.addView(t);
            r.setOnClickListener(v -> { curDir = f; mode = 1; sel.clear(); query = ""; showFiles(); });
            r.setOnLongClickListener(v -> {
                dlg().setMessage(Lang.t("إزالة ") + f.getName() + Lang.t(" من المفضلة؟"))
                    .setPositiveButton(Lang.t("إزالة"), (d, w) -> { List<File> n = bookmarks(); n.remove(f); saveBookmarks(n); showHome(); })
                    .setNegativeButton(Lang.t("إلغاء"), null).show();
                return true;
            });
            bm.addView(r);
        }
        body.addView(bm);
        body.addView(sig());
        setScreen(page);
    }

    void addNewFiles(LinearLayout host) {
        List<Item> recent = new ArrayList<>();
        for (Item it : all) if (!it.f.getName().startsWith(".")) recent.add(it);
        Collections.sort(recent, (a, b) -> Long.compare(b.mtime, a.mtime));
        Calendar c = Calendar.getInstance();
        c.set(Calendar.HOUR_OF_DAY, 0); c.set(Calendar.MINUTE, 0); c.set(Calendar.SECOND, 0); c.set(Calendar.MILLISECOND, 0);
        long today = c.getTimeInMillis(), yest = today - 86400000L, week = today - 6 * 86400000L;
        String[] names = {Lang.t("اليوم"), Lang.t("أمس"), Lang.t("هذا الأسبوع"), Lang.t("أقدم")};
        List<List<Item>> g = new ArrayList<>();
        for (int i = 0; i < 4; i++) g.add(new ArrayList<>());
        int cnt = 0;
        for (Item it : recent) {
            if (cnt++ > 300) break;
            int k = it.mtime >= today ? 0 : it.mtime >= yest ? 1 : it.mtime >= week ? 2 : 3;
            g.get(k).add(it);
        }
        int shown = 0;
        for (int k = 0; k < 4 && shown < 3; k++) {
            List<Item> l = g.get(k);
            if (l.isEmpty()) continue;
            shown++;
            Map<String, Integer> pc = new HashMap<>();
            String top = ""; int best = 0;
            for (Item it : l) { String n = it.f.getParentFile().getName(); int v = pc.containsKey(n) ? pc.get(n) + 1 : 1; pc.put(n, v); if (v > best) { best = v; top = n; } }
            TextView h = label(names[k] + "  •  " + l.size() + Lang.t(" ملف من ") + top + "  ‹", 13, ACP, true);
            h.setPadding(0, dp(12), 0, dp(6));
            final int kk = k; final String topName = top;
            h.setOnClickListener(v -> showNewGroup(kk, topName));
            host.addView(h);
            LinearLayout line = rowL();
            for (int i = 0; i < 4; i++) {
                FrameLayout cell = new FrameLayout(this);
                if (i < l.size()) {
                    Item it = l.get(i);
                    cell.addView(tile(it), new FrameLayout.LayoutParams(-1, -1));
                    cell.setOnClickListener(v -> { if (ext(it.f).equals("apk")) installApk(it.f); else openFile(it.f); });
                }
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, dp(76), 1);
                lp.setMargins(dp(3), 0, dp(3), 0);
                line.addView(cell, lp);
            }
            host.addView(line);
        }
        if (shown == 0) host.addView(label(Lang.t("ما فيه ملفات"), 12, SUB, false));
    }

    int ngK; String ngTop;
    void showNewGroup(int k, String top) {
        lastSel = 4; trashMode = false; ngK = k; ngTop = top;
        if (scanning) { toast(Lang.t("الفحص شغال، جرّب بعد لحظة")); onScanDone = () -> showNewGroup(ngK, ngTop); return; }
        Calendar c = Calendar.getInstance();
        c.set(Calendar.HOUR_OF_DAY, 0); c.set(Calendar.MINUTE, 0); c.set(Calendar.SECOND, 0); c.set(Calendar.MILLISECOND, 0);
        long today = c.getTimeInMillis(), yest = today - 86400000L, week = today - 6 * 86400000L;
        String[] names = {Lang.t("اليوم"), Lang.t("أمس"), Lang.t("هذا الأسبوع"), Lang.t("أقدم")};
        List<Item> l = new ArrayList<>();
        for (Item it : all) {
            if (it.f.getName().startsWith(".")) continue;
            int kk = it.mtime >= today ? 0 : it.mtime >= yest ? 1 : it.mtime >= week ? 2 : 3;
            File pf = it.f.getParentFile();
            if (kk == k && pf != null && pf.getName().equals(top)) l.add(it);
        }
        Collections.sort(l, (a, b) -> Long.compare(b.mtime, a.mtime));
        long sz = 0; for (Item i : l) sz += i.size;
        List<Row> rows = new ArrayList<>();
        Row h = new Row(); h.header = true; h.group = 1; h.title = names[k] + " • " + top + " • " + l.size() + Lang.t(" ملف • ") + fmt(sz); rows.add(h);
        for (Item i : l) { Row r = new Row(); r.item = i; r.group = 1; rows.add(r); }
        selRows = rows; selTitle = names[k] + " - " + top; selGuard = false;
        sel.clear(); mode = 3;
        renderSelect(l.isEmpty() ? Lang.t("ما فيه ملفات في هذه المجموعة") : Lang.t("اضغط على ملف لفتحه. اضغط مطولاً لتحديد عدة ملفات."));
    }

    /** Folder icon, or a type tile that is replaced by a real content thumbnail once loaded. */
    View tile(Item it) {
        FrameLayout box = new FrameLayout(this);
        if (it.dir) {
            final View fold = new Icons.FolderIcon(this, folderGlyph(it.f.getName()), folderLetter(it.f.getName()));
            box.addView(fold, new FrameLayout.LayoutParams(-1, -1));
            final String pn = pkgOf(it.f);
            Bitmap ib = pn == null ? null : appIcons.get(pn);
            if (ib != null) {
                final ImageView iv = new ImageView(this);
                iv.setScaleType(ImageView.ScaleType.FIT_CENTER);
                iv.setImageBitmap(ib);
                final FrameLayout.LayoutParams blp = new FrameLayout.LayoutParams(dp(28), dp(28));
                blp.gravity = Gravity.CENTER;
                blp.topMargin = dp(6);
                box.addView(iv, blp);
                box.addOnLayoutChangeListener((v, l, t, r, b, ol, ot, or2, ob) -> {
                    int sz = Math.round((r - l) * 0.45f);
                    if (sz > 0 && blp.width != sz) { blp.width = sz; blp.height = sz; blp.topMargin = Math.round((b - t) * 0.08f); iv.setLayoutParams(blp); }
                });
            }
            return box;
        }
        boolean dot = it.f.getName().startsWith(".");
        View base = new Icons.FileIcon(this, dot ? "" : ext(it.f));
        box.addView(base, new FrameLayout.LayoutParams(-1, -1));
        if (dot) {
            View eo = gi("eyeoff", 14, Color.WHITE);
            eo.setBackground(round(0xCC6D28D9, 8));
            FrameLayout.LayoutParams elp = new FrameLayout.LayoutParams(dp(20), dp(20));
            elp.gravity = Gravity.BOTTOM | Gravity.END;
            box.addView(eo, elp);
        }
        if (hasThumb(it)) {
            ImageView iv = new ImageView(this);
            iv.setScaleType(ImageView.ScaleType.CENTER_CROP);
            iv.setClipToOutline(true);
            iv.setOutlineProvider(new android.view.ViewOutlineProvider() {
                @Override public void getOutline(View v, android.graphics.Outline o) { o.setRoundRect(0, 0, v.getWidth(), v.getHeight(), dp(8)); }
            });
            box.addView(iv, new FrameLayout.LayoutParams(-1, -1));
            loadThumb(it, iv, 192, base);
        }
        return box;
    }

    void openCategory(String key) { if (!sortTouched) { sortKey = 2; sortDesc = true; } catKey = key; mode = 2; sel.clear(); query = ""; showFiles(); }
    boolean focusSearch;
    void openSearch() { focusSearch = true; openCategory("all"); }

    void tool(int idx) {
        switch (idx) {
            case 0: showCleanup(); break;
            case 1: showDuplicates(); break;
            case 2: openCategory("archives"); break;
            case 3: showTrash(); break;
            case 4: openCategory("downloads"); break;
            case 5: curDir = root; mode = 1; sel.clear(); query = ""; showFiles(); break;
            case 6:
                if (Sh.granted()) { curDir = new File(root, "Android/data"); mode = 1; sel.clear(); query = ""; showFiles(); }
                else shizukuSetup();
                break;
            case 7: { sortKey = 2; sortDesc = true; openCategory("all"); break; }
            case 8: toast(Lang.t("جارٍ تحديث الفحص")); startScan(); break;
            case 9: showSettings(); break;
        }
    }

    void mainMenu(View anchor) {
        String[] o = {Sh.granted() ? Lang.t("Shizuku: مفعّل ✓") : Lang.t("تفعيل Shizuku (Android/data)"), Lang.t("سلة المحذوفات"), Lang.t("تحديث الفحص"), Lang.t("عن التطبيق")};
        choose(null, o, -1, i -> {
            switch (i) {
                case 0: shizukuSetup(); break;
                case 1: showTrash(); break;
                case 2: startScan(); toast(Lang.t("جارٍ التحديث")); break;
                case 3: about(); break;
            }
        });
    }

    void about() {
        dlg().setTitle(Lang.t("مدير الملفات 3.7"))
            .setMessage(Lang.t("بدون صلاحية إنترنت وبدون خوادم محلية. كل شي يشتغل على جهازك فقط.\n\nShizuku اختياري للوصول إلى Android/data وAndroid/obb.") + "\n\n" + Lang.t("صنع بواسطة") + "\nAbdElrahman\ngithub.com/Abdelrahman1144")
            .setPositiveButton(Lang.t("تمام"), null).setNeutralButton(Lang.t("المظهر"), (d, w) -> themeDialog())
            .setNegativeButton(Lang.t("اللغة"), (d, w) -> langDialog()).show();
    }


    // ---------- drawer ----------
    View drawer;
    final Set<String> expanded = new HashSet<>();
    Set<String> hiddenSet() { return new HashSet<>(prefs().getStringSet("hide", new HashSet<String>())); }

    void closeDrawer() { if (drawer != null) { content.removeView(drawer); drawer = null; } }

    void openDrawer() {
        closeDrawer();
        FrameLayout ov = new FrameLayout(this);
        View scrim = new View(this);
        scrim.setBackgroundColor(0x88000000);
        scrim.setOnClickListener(v -> closeDrawer());
        ov.addView(scrim, new FrameLayout.LayoutParams(-1, -1));
        ScrollView sv = new ScrollView(this);
        sv.setBackgroundColor(DRW);
        sv.setClickable(true);
        FrameLayout.LayoutParams pl = new FrameLayout.LayoutParams(dp(290), -1);
        pl.gravity = Gravity.START;
        ov.addView(sv, pl);
        drawer = ov;
        content.addView(ov, new FrameLayout.LayoutParams(-1, -1));
        fillDrawer(sv);
    }

    void fillDrawer(ScrollView sv) {
        LinearLayout l = col();
        l.setPadding(0, dp(32), 0, dp(20));
        sv.removeAllViews();
        sv.addView(l);
        LinearLayout head = rowL();
        head.setPadding(dp(20), dp(8), dp(20), dp(16));
        head.addView(iconCircle("folder", 40, P, Color.WHITE));
        TextView title = label(Lang.t("  ملفاتي"), 20, ACC, true);
        head.addView(title);
        l.addView(head);
        l.addView(sig());

        section(l, sv, "fav", "star", Lang.t("المفضلة"));
        if (expanded.contains("fav")) {
            for (File f : bookmarks()) sub(l, f.getName(), () -> { curDir = f; mode = 1; sel.clear(); query = ""; showFiles(); });
            sub(l, Lang.t("+  إضافة المجلد الحالي"), () -> {
                if (mode == 1) { List<File> b = bookmarks(); if (!b.contains(curDir)) b.add(curDir); saveBookmarks(b); toast(Lang.t("أُضيف للمفضلة")); }
                else toast(Lang.t("افتح المجلد المطلوب أولاً"));
            });
        }
        section(l, sv, "local", "phone", Lang.t("المحلي"));
        if (expanded.contains("local")) {
            sub(l, Lang.t("الرئيسية"), () -> { mode = 0; showHome(); });
            sub(l, Lang.t("التخزين الداخلي"), () -> { curDir = root; mode = 1; sel.clear(); query = ""; showFiles(); });
            sub(l, Lang.t("التنزيلات"), () -> openCategory("downloads"));
            sub(l, Lang.t("الكاميرا DCIM"), () -> { File d = new File(root, "DCIM"); curDir = d.isDirectory() ? d : root; mode = 1; sel.clear(); query = ""; showFiles(); });
        }
        section(l, sv, "lib", "layers", Lang.t("المكتبة"));
        if (expanded.contains("lib")) {
            String[][] li = {{"images", Lang.t("الصور")}, {"audio", Lang.t("الموسيقى")}, {"videos", Lang.t("الفيديو")}, {"docs", Lang.t("المستندات")}, {"apks", Lang.t("التطبيقات APK")}, {"archives", Lang.t("المضغوطات")}};
            for (String[] x : li) sub(l, x[1], () -> openCategory(x[0]));
        }
        section(l, sv, "tools", "tool", Lang.t("الأدوات"));
        if (expanded.contains("tools")) {
            sub(l, Lang.t("مدير التنزيلات"), () -> openCategory("downloads"));
            sub(l, Lang.t("محلل المساحة"), () -> showAnalyzer());
            sub(l, Lang.t("قائمة الإخفاء"), () -> showHideList());
            sub(l, Lang.t("المنظف"), () -> showCleanup());
            sub(l, Lang.t("الملفات المكررة"), () -> showDuplicates());
            sub(l, Lang.t("محرر الملاحظات"), () -> newNote());
            sub(l, Lang.t("سلة المحذوفات"), () -> showTrash());
            sub(l, Sh.granted() ? Lang.t("Shizuku: مفعّل ✓") : Lang.t("تفعيل Shizuku"), () -> shizukuSetup());
        }
        toggleRow(l, sv, "eye", Lang.t("إظهار الملفات المخفية"), "showHidden");
        toggleRow(l, sv, "back", Lang.t("السحب لليمين للرجوع"), "swipeBack");
        sub0(l, "layers", Lang.t("اللغة: ") + langName(), () -> langDialog());
        sub0(l, "layers", Lang.t("المظهر: ") + (themePref() == 1 ? Lang.t("فاتح") : themePref() == 2 ? Lang.t("داكن") : Lang.t("حسب النظام")), () -> themeDialog());
        sub0(l, "gear", Lang.t("الإعدادات"), () -> showSettings());
        sub0(l, "exit", Lang.t("خروج"), () -> finish());
    }

    void section(LinearLayout l, ScrollView sv, String key, String glyph, String name) {
        LinearLayout r = rowL();
        r.setPadding(dp(20), dp(14), dp(20), dp(14));
        View g = gi(glyph, 22, ACC);
        r.addView(g);
        TextView n = label(name, 16, TXT, false);
        n.setPadding(dp(14), 0, 0, 0);
        r.addView(n, new LinearLayout.LayoutParams(0, -2, 1));
        r.addView(label(expanded.contains(key) ? "▴" : "▾", 14, SUB, false));
        r.setOnClickListener(v -> { if (!expanded.remove(key)) expanded.add(key); fillDrawer(sv); });
        l.addView(r);
    }
    void sub(LinearLayout l, String text, Runnable act) {
        TextView t = label(text, 14, DRT, false);
        t.setPadding(dp(56), dp(12), dp(20), dp(12));
        t.setBackgroundColor(DRR);
        t.setOnClickListener(v -> { closeDrawer(); act.run(); });
        l.addView(t);
    }
    void sub0(LinearLayout l, String glyph, String text, Runnable act) {
        LinearLayout r = rowL();
        r.setPadding(dp(20), dp(14), dp(20), dp(14));
        r.addView(gi(glyph, 22, ACC));
        TextView n = label(text, 16, TXT, false);
        n.setPadding(dp(14), 0, 0, 0);
        r.addView(n);
        r.setOnClickListener(v -> { closeDrawer(); act.run(); });
        l.addView(r);
    }
    void toggleRow(LinearLayout l, ScrollView sv, String glyph, String text, String key) {
        LinearLayout r = rowL();
        r.setPadding(dp(20), dp(10), dp(20), dp(10));
        r.addView(gi(glyph, 22, ACC));
        TextView n = label(text, 16, TXT, false);
        n.setPadding(dp(14), 0, 0, 0);
        r.addView(n, new LinearLayout.LayoutParams(0, -2, 1));
        Switch sw = new Switch(this);
        sw.setChecked(prefs().getBoolean(key, key.equals("swipeBack")));
        sw.setOnCheckedChangeListener((b, on) -> { prefs().edit().putBoolean(key, on).apply(); if (key.equals("showHidden")) startScan(); });
        r.addView(sw);
        l.addView(r);
    }

    void showHideList() {
        Set<String> h = hiddenSet();
        if (h.isEmpty()) { toast(Lang.t("قائمة الإخفاء فاضية. حدّد مجلداً واضغط 🙈 لإخفائه من الفحص والعرض")); return; }
        final List<String> l = new ArrayList<>(h);
        Collections.sort(l);
        dlg().setTitle(Lang.t("المجلدات المخفية (اضغط لإظهار)"))
            .setItems(l.toArray(new String[0]), (d, i) -> { Set<String> n = hiddenSet(); n.remove(l.get(i)); prefs().edit().putStringSet("hide", n).apply(); toast(Lang.t("أُظهر")); startScan(); })
            .setNegativeButton(Lang.t("إغلاق"), null).show();
    }

    void newNote() {
        File dir = new File(root, "Documents");
        dir.mkdirs();
        EditText name = styled(new EditText(this));
        name.setHint(Lang.t("اسم الملاحظة"));
        dlg().setTitle(Lang.t("ملاحظة جديدة")).setView(name)
            .setPositiveButton(Lang.t("فتح"), (d, w) -> {
                String n = name.getText().toString().trim();
                if (n.isEmpty() || n.contains("/")) { toast(Lang.t("اسم غير صالح")); return; }
                editNote(new File(dir, n.endsWith(".txt") ? n : n + ".txt"));
            }).setNegativeButton(Lang.t("إلغاء"), null).show();
    }

    void editNote(File f) {
        EditText e = styled(new EditText(this));
        e.setMinLines(8); e.setGravity(Gravity.TOP | Gravity.START);
        if (f.exists()) {
            try (BufferedReader r = new BufferedReader(new InputStreamReader(new FileInputStream(f), "UTF-8"))) {
                StringBuilder sb = new StringBuilder(); String ln;
                while ((ln = r.readLine()) != null) sb.append(ln).append('\n');
                e.setText(sb);
            } catch (IOException x) { toast(Lang.t("تعذر قراءة الملف")); return; }
        }
        dlg().setTitle(f.getName()).setView(e)
            .setPositiveButton(Lang.t("حفظ"), (d, w) -> {
                try (Writer wr = new OutputStreamWriter(new FileOutputStream(f), "UTF-8")) { wr.write(e.getText().toString()); toast(Lang.t("تم الحفظ")); startScan(); }
                catch (IOException x) { toast(Lang.t("تعذر الحفظ")); }
            }).setNegativeButton(Lang.t("إغلاق"), null).show();
    }

    boolean isText(File f) { return in(ext(f), "txt md log json xml csv ini"); }

    // ---------- Shizuku ----------
    boolean shListener;
    void shizukuSetup() { showShizukuGuide(); }
    void showShizukuGuide() {
        mode = 5; sel.clear();
        LinearLayout page = col();
        page.addView(topBar(Lang.t("الوصول إلى Android/data"), true));
        ScrollView sv = new ScrollView(this);
        LinearLayout l = col();
        l.setPadding(dp(10), dp(10), dp(10), dp(24));
        sv.addView(l);
        TextView st = label(Lang.t("الحالة: ") + Sh.status(this), 13, ACC, true);
        st.setPadding(dp(8), dp(4), dp(8), dp(10));
        l.addView(st);
        String[] t = {Lang.t("١. ثبّت Shizuku وشغّله"), Lang.t("٢. فعّل التصحيح اللاسلكي"), Lang.t("٣. امنح التطبيق الإذن")};
        String[] d = {Lang.t("نزّل تطبيق Shizuku (مجاني) وافتحه. لازم يشتغل كل ما أعدت تشغيل الجوال."),
            Lang.t("من خيارات المطوّر فعّل \"التصحيح اللاسلكي\" وارتبط بالواي فاي. في Shizuku اضغط \"البدء عبر التصحيح اللاسلكي\" وأدخل رمز الاقتران من الإشعار."),
            Lang.t("ارجع هنا واضغط الزر. اختر \"سماح\" في نافذة Shizuku. بعدها تفتح Android/data وobb من الرئيسية.")};
        for (int i = 0; i < 3; i++) {
            LinearLayout c = glassCard();
            c.addView(label(t[i], 16, ACC, true));
            TextView dd = label(d[i], 13, TXT, false);
            dd.setPadding(0, dp(6), 0, dp(8));
            c.addView(dd);
            final int k = i;
            TextView b = button(i == 0 ? Lang.t("فتح Shizuku") : i == 1 ? Lang.t("فتح خيارات المطوّر") : Lang.t("منح الإذن"), P, Color.WHITE);
            b.setOnClickListener(v -> {
                try {
                    if (k == 0) { if (Sh.installed(this)) Sh.openManager(this); else toast(Lang.t("Shizuku غير مثبّت. نزّله من المتجر أو GitHub")); }
                    else if (k == 1) startActivity(new Intent(android.provider.Settings.ACTION_APPLICATION_DEVELOPMENT_SETTINGS));
                    else shizukuGrant();
                } catch (Exception x) { toast(Lang.t("تعذر الفتح")); }
            });
            c.addView(b);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
            lp.setMargins(dp(4), dp(6), dp(4), dp(6));
            l.addView(c, lp);
        }
        TextView note = label(Lang.t("بدون Shizuku ما يقدر التطبيق يفتح Android/data في أندرويد 11 وأعلى. باقي الميزات تشتغل عادي. التطبيق ما عنده صلاحية إنترنت."), 12, SUB, false);
        note.setPadding(dp(8), dp(8), dp(8), 0);
        l.addView(note);
        page.addView(sv, new LinearLayout.LayoutParams(-1, 0, 1));
        setScreen(page);
    }
    void shizukuGrant() {
        if (!Sh.running()) {
            if (Sh.installed(this)) { toast(Lang.t("شغّل Shizuku أولاً ثم ارجع")); Sh.openManager(this); }
            else toast(Lang.t("Shizuku غير مثبّت"));
            return;
        }
        if (Sh.granted()) { Sh.connect(this); toast(Sh.status(this)); return; }
        if (!shListener) {
            shListener = true;
            rikka.shizuku.Shizuku.addRequestPermissionResultListener((code, res) -> runOnUiThread(() -> {
                toast(res == PackageManager.PERMISSION_GRANTED ? Lang.t("تم تفعيل Shizuku ✓") : Lang.t("تم رفض الإذن"));
                if (res == PackageManager.PERMISSION_GRANTED) Sh.connect(this);
            }));
        }
        Sh.request();
    }

    String canonOf(File f) { try { return f.getCanonicalPath(); } catch (IOException e) { return f.getAbsolutePath(); } }
    boolean restricted(File f) {
        // Compare resolved paths (like PathGuard) so a symlink or ".." cannot dodge the Android/data and obb rules.
        String p = canonOf(f);
        String d = canonOf(new File(root, "Android/data")), o = canonOf(new File(root, "Android/obb"));
        return p.equals(d) || p.startsWith(d + "/") || p.equals(o) || p.startsWith(o + "/");
    }

    // ---------- file list (folder grid / category list) ----------
    int folderGlyph(String name) {
        String n = name.toLowerCase(Locale.ROOT);
        if (n.equals("dcim") || n.equals("camera")) return 1;
        if (n.equals("download") || n.equals("downloads")) return 2;
        if (n.equals("android")) return 3;
        if (n.equals("music")) return 4;
        if (n.equals("movies") || n.equals("videos")) return 5;
        if (n.equals("pictures") || n.equals("screenshots")) return 6;
        if (n.equals("documents")) return 8;
        if (n.matches("(com|org|net|io)\\.[a-z0-9_.]+") || n.contains("whatsapp") || n.contains("telegram") || n.contains("facebook") || n.contains("instagram")) return 7;
        return 0;
    }
    String folderLetter(String name) {
        String n = name;
        if (n.matches("(?i)(com|org|net|io)\\.[a-z0-9_.]+")) { String[] p = n.split("\\."); n = p[p.length - 1]; }
        return n.isEmpty() ? "A" : n.substring(0, 1).toUpperCase(Locale.ROOT);
    }

    String bucket(long t) {
        Calendar c = Calendar.getInstance();
        c.set(Calendar.HOUR_OF_DAY, 0); c.set(Calendar.MINUTE, 0); c.set(Calendar.SECOND, 0); c.set(Calendar.MILLISECOND, 0);
        long today = c.getTimeInMillis();
        if (t >= today) return Lang.t("اليوم");
        if (t >= today - 86400000L) return Lang.t("أمس");
        if (t >= today - 6 * 86400000L) return Lang.t("هذا الأسبوع");
        if (t >= today - 29 * 86400000L) return Lang.t("هذا الشهر");
        return new java.text.SimpleDateFormat("MMMM yyyy", Lang.EN ? Locale.ENGLISH : new Locale("ar")).format(new Date(t));
    }
    class FileAdapter extends BaseAdapter {
        List<Item> src = new ArrayList<>(), shown = new ArrayList<>();
        boolean grid; int gridTile = 64;
        void refilter() {
            shown = new ArrayList<>();
            String q = query.toLowerCase(Locale.ROOT);
            for (Item it : src) if (q.isEmpty() || it.f.getName().toLowerCase(Locale.ROOT).contains(q)) shown.add(it);
            Comparator<Item> cmp;
            switch (sortKey) {
                case 1: cmp = (a, b) -> Long.compare(a.size, b.size); break;
                case 2: cmp = (a, b) -> Long.compare(a.mtime, b.mtime); break;
                case 3: cmp = (a, b) -> ext(a.f).compareTo(ext(b.f)); break;
                default: cmp = (a, b) -> a.f.getName().compareToIgnoreCase(b.f.getName());
            }
            final Comparator<Item> c2 = sortDesc ? Collections.reverseOrder(cmp) : cmp;
            final boolean dirsFirst = mode == 1;
            Collections.sort(shown, (a, b) -> {
                if (dirsFirst && a.dir != b.dir) return a.dir ? -1 : 1;
                return c2.compare(a, b);
            });
            notifyDataSetChanged();
        }
        public int getCount() { return shown.size(); }
        public Object getItem(int i) { return shown.get(i); }
        public long getItemId(int i) { return i; }
        class VH {
            LinearLayout wrapL; FrameLayout wrapF; LinearLayout card; FrameLayout host; TextView name, pkg, hdr, install, ck;
            TextView[] chips = new TextView[4]; GradientDrawable bg, bgSel;
        }
        public View getView(int i, View cv, ViewGroup p) {
            Item it = shown.get(i);
            boolean on = sel.contains(it.f.getPath());
            VH h;
            if (cv != null && cv.getTag() instanceof VH) h = (VH) cv.getTag();
            else { h = grid ? makeGrid() : makeList(); cv = grid ? h.wrapF : h.wrapL; cv.setTag(h); }
            h.card.setBackground(on ? h.bgSel : h.bg);
            h.host.removeAllViews();
            h.host.addView(tile(it), new FrameLayout.LayoutParams(-1, -1));
            String pk0 = it.dir ? pkgOf(it.f) : null;
            String al = pk0 != null && pk0.equals(it.f.getName()) ? appLabel(pk0) : null;
            if (grid) {
                h.name.setText(al != null ? al : shownName(it.f));
                h.name.setMaxLines(al != null ? 1 : 2);
                h.name.setTypeface(null, al != null ? android.graphics.Typeface.BOLD : android.graphics.Typeface.NORMAL);
                if (al != null) { h.pkg.setText(it.f.getName()); h.pkg.setVisibility(View.VISIBLE); } else h.pkg.setVisibility(View.GONE);
                return cv;
            }
            String pk = pk0, lab = al;
            h.name.setText(lab != null ? lab : shownName(it.f));
            boolean head = mode == 2 && sortKey == 2 && (i == 0 || !bucket(shown.get(i - 1).mtime).equals(bucket(it.mtime)));
            if (head) { h.hdr.setText(bucket(it.mtime)); h.hdr.setVisibility(View.VISIBLE); } else h.hdr.setVisibility(View.GONE);
            List<String> cl = new ArrayList<>();
            if (lab != null && pk != null && pk.equals(it.f.getName())) cl.add(it.f.getName());
            cl.add(it.dir ? Lang.t("مجلد") : fmt(it.size));
            cl.add(date(it.mtime));
            if (mode == 2 && !catKey.equals("downloads") && it.f.getParentFile() != null) cl.add(it.f.getParentFile().getName());
            for (int k = 0; k < 4; k++) {
                if (k < cl.size()) { h.chips[k].setText(cl.get(k)); h.chips[k].setVisibility(View.VISIBLE); } else h.chips[k].setVisibility(View.GONE);
            }
            boolean apk = !it.dir && ext(it.f).equals("apk");
            h.install.setVisibility(apk ? View.VISIBLE : View.GONE);
            if (apk) h.install.setOnClickListener(v -> installApk(it.f));
            h.ck.setVisibility(sel.isEmpty() ? View.GONE : View.VISIBLE);
            h.ck.setText(on ? "☑" : "☐"); h.ck.setTextColor(on ? ACP : SUB);
            return cv;
        }
        VH makeGrid() {
            VH h = new VH();
            h.wrapF = new FrameLayout(MainActivity.this);
            h.wrapF.setPadding(dp(3), dp(3), dp(3), dp(3));
            h.wrapF.setLayoutParams(new AbsListView.LayoutParams(-1, dp(gridTile + 58)));
            h.card = col();
            h.card.setGravity(Gravity.CENTER_HORIZONTAL);
            h.card.setPadding(dp(2), dp(8), dp(2), dp(8));
            h.bg = glassBg(16); h.bgSel = glassBg(16); h.bgSel.setColor(SELBG); h.bgSel.setStroke(dp(2), P);
            if (Build.VERSION.SDK_INT >= 21) h.card.setElevation(dp(2));
            h.host = new FrameLayout(MainActivity.this);
            h.card.addView(h.host, new LinearLayout.LayoutParams(dp(gridTile), dp(gridTile)));
            h.name = label("", 12, TXT, false);
            h.name.setGravity(Gravity.CENTER);
            h.name.setEllipsize(android.text.TextUtils.TruncateAt.MIDDLE);
            h.name.setTextDirection(View.TEXT_DIRECTION_FIRST_STRONG);
            h.name.setPadding(dp(4), dp(4), dp(4), 0);
            h.card.addView(h.name, new LinearLayout.LayoutParams(-1, -2));
            h.pkg = label("", 10, SUB, false);
            h.pkg.setGravity(Gravity.CENTER); h.pkg.setSingleLine(true);
            h.pkg.setEllipsize(android.text.TextUtils.TruncateAt.MIDDLE);
            h.pkg.setTextDirection(View.TEXT_DIRECTION_LTR);
            h.pkg.setPadding(dp(4), 0, dp(4), 0);
            h.card.addView(h.pkg, new LinearLayout.LayoutParams(-1, -2));
            h.wrapF.addView(h.card, new FrameLayout.LayoutParams(-1, -1));
            return h;
        }
        VH makeList() {
            VH h = new VH();
            h.wrapL = col();
            h.wrapL.setPadding(dp(10), dp(4), dp(10), dp(4));
            h.hdr = label("", 13, ACC, true);
            h.hdr.setPadding(dp(6), dp(8), dp(6), dp(4));
            h.hdr.setVisibility(View.GONE);
            h.wrapL.addView(h.hdr);
            h.card = rowL();
            h.card.setPadding(dp(10), dp(10), dp(12), dp(10));
            h.bg = glassBg(18); h.bgSel = glassBg(18); h.bgSel.setColor(SELBG); h.bgSel.setStroke(dp(2), P);
            if (Build.VERSION.SDK_INT >= 21) h.card.setElevation(dp(2));
            h.host = new FrameLayout(MainActivity.this);
            LinearLayout.LayoutParams ilp = new LinearLayout.LayoutParams(dp(60), dp(60));
            ilp.setMarginEnd(dp(12));
            h.card.addView(h.host, ilp);
            LinearLayout c = col();
            h.name = label("", 15, TXT, true);
            h.name.setSingleLine(true); h.name.setEllipsize(android.text.TextUtils.TruncateAt.MIDDLE);
            h.name.setTextDirection(View.TEXT_DIRECTION_FIRST_STRONG);
            c.addView(h.name);
            LinearLayout chips = rowL();
            chips.setPadding(0, dp(5), 0, 0);
            for (int k = 0; k < 4; k++) {
                h.chips[k] = chip("");
                LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(-2, -2);
                clp.setMarginEnd(dp(6));
                chips.addView(h.chips[k], clp);
            }
            c.addView(chips);
            h.card.addView(c, new LinearLayout.LayoutParams(0, -2, 1));
            h.install = label(Lang.t("تثبيت"), 12, ACP, true);
            h.install.setPadding(dp(10), dp(6), dp(10), dp(6));
            h.install.setBackground(round(PLc, 10));
            h.card.addView(h.install);
            h.ck = label("☐", 22, SUB, false);
            h.ck.setPadding(dp(8), 0, 0, 0);
            h.card.addView(h.ck);
            h.wrapL.addView(h.card, new LinearLayout.LayoutParams(-1, -2));
            return h;
        }
    }
    Context this_() { return this; }
    FileAdapter fa;
    LinearLayout selBar;
    TextView titleView;

    String curTitle() {
        if (mode == 1) return curDir.equals(root) ? Lang.t("الذاكرة الداخلية") : curDir.getName();
        return Lang.t(CN[ci(catKey)]);
    }

    List<Item> loadItems() {
        List<Item> out = new ArrayList<>();
        if (mode == 1) {
            if (restricted(curDir)) {
                loadRestrictedAsync(curDir);
                return out;
            }
            File[] fs = curDir.listFiles();
            if (fs == null) toast(Lang.t("تعذر قراءة المجلد"));
            else for (File f : fs) { if (f.getName().startsWith(".") && !prefs().getBoolean("showHidden", false)) continue; if (hiddenSet().contains(f.getPath())) continue; out.add(new Item(f)); }
        } else {
            boolean sh = prefs().getBoolean("showHidden", false);
            for (Item it : all) {
                String nm = it.f.getName();
                if (nm.startsWith(".trashed-") || nm.startsWith(".pending-")) continue;
                if (nm.startsWith(".") && !sh) continue;
                if (inCat(it, catKey)) out.add(it);
            }
        }
        return out;
    }

    TextView statusTv;
    TextView crumbPct;
    Runnable refreshDone;

    /** Pull-to-refresh: re-read the folder that is open right now (never jumps to the root). */
    void reloadFolder(final Runnable done) {
        if (fa == null) { if (done != null) done.run(); return; }
        refreshDone = done;
        final List<Item> fresh = loadItems();
        if (mode == 1 && restricted(curDir)) return; // loadRestrictedAsync finishes the refresh
        applyReload(fresh);
        finishRefresh();
    }
    void applyReload(List<Item> fresh) {
        if (fa == null) return;
        fa.src = fresh;
        fa.refilter();
        prefetchApps(fresh);
        if (!sel.isEmpty()) {
            Set<String> keep = new HashSet<>();
            for (Item i : fresh) keep.add(i.f.getPath());
            sel.retainAll(keep);
        }
        if (crumbPct != null) crumbPct.setText(usedPct() + Lang.t("% مستخدم"));
        updateBars();
    }
    void finishRefresh() {
        Runnable r = refreshDone;
        refreshDone = null;
        if (r != null) r.run();
    }

    void loadRestrictedAsync(File d) {
        if (!Sh.granted()) { setStatus(Sh.status(this) + Lang.t(". فعّله من القائمة ثم ارجع"), true); finishRefresh(); return; }
        setStatus(Lang.t("جارٍ التحميل عبر Shizuku…"), false);
        Sh.connect(this);
        new Thread(() -> {
            List<String[]> l = Sh.list(this, d);
            final List<Item> items = new ArrayList<>();
            int bad = 0;
            if (l != null) for (String[] e : l) {
                try { items.add(new Item(new File(d, e[0]), e[1].equals("1"), Long.parseLong(e[2]), Long.parseLong(e[3]))); } catch (Exception x) { bad++; }
            }
            final int badF = bad + (l == null ? 0 : Sh.badLines);
            final String err = l == null ? Sh.status(this) + " | " + Sh.lastErr : null;
            runOnUiThread(() -> {
                finishRefresh();
                if (mode != 1 || !d.equals(curDir) || fa == null) return;
                if (err != null) { setStatus(Lang.t("تعذر فتح المجلد: ") + err, true); return; }
                fa.src = items; fa.refilter(); prefetchApps(items);
                String tail = badF > 0 ? "  ⚠ " + badF + Lang.t(" عنصر تعذرت قراءته") : "";
                setStatus((items.isEmpty() ? Lang.t("المجلد فاضي فعلاً (قرأه Shizuku بنجاح وبدون أخطاء)") : Lang.t("عبر Shizuku • ") + items.size() + Lang.t(" عنصر")) + tail, badF > 0);
            });
        }).start();
    }
    void setStatus(String s, boolean bad) {
        if (statusTv == null) return;
        statusTv.setText(s);
        statusTv.setTextColor(bad ? RED : ACC);
        statusTv.setVisibility(View.VISIBLE);
    }

    int usedPct() {
        StatFs sf = new StatFs(root.getPath());
        return (int) ((sf.getTotalBytes() - sf.getAvailableBytes()) * 100 / Math.max(1, sf.getTotalBytes()));
    }

    View breadcrumb() {
        LinearLayout wrap = rowL();
        wrap.setBackgroundColor(CRUMB);
        wrap.setPadding(dp(8), dp(6), dp(8), dp(6));
        HorizontalScrollView hs = new HorizontalScrollView(this);
        hs.setHorizontalScrollBarEnabled(false);
        LinearLayout path = rowL();
        path.setLayoutDirection(View.LAYOUT_DIRECTION_LTR);
        List<File> parts = new ArrayList<>();
        for (File f = curDir; f != null && !f.equals(root.getParentFile()); f = f.getParentFile()) parts.add(0, f);
        for (int i = 0; i < parts.size(); i++) {
            final File f = parts.get(i);
            if (i > 0) path.addView(label(" › ", 14, SUB, false));
            TextView t = label(f.equals(root) ? "0" : f.getName(), 14, i == parts.size() - 1 ? TXT : SUB, i == parts.size() - 1);
            t.setPadding(dp(4), dp(6), dp(4), dp(6));
            t.setOnClickListener(v -> { if (!f.equals(curDir)) { curDir = f; sel.clear(); query = ""; showFiles(); } });
            path.addView(t);
        }
        hs.addView(path);
        hs.post(() -> hs.fullScroll(View.FOCUS_RIGHT));
        wrap.addView(hs, new LinearLayout.LayoutParams(0, -2, 1));
        TextView pc = label(usedPct() + Lang.t("% مستخدم"), 12, PILLTX, true);
        pc.setPadding(dp(10), dp(5), dp(10), dp(5));
        pc.setBackground(round(PILLBG, 8));
        crumbPct = pc;
        wrap.addView(pc);
        return wrap;
    }

    // ---------- tabs ----------
    static class Tab { File dir; int scroll; LinkedHashSet<String> sel = new LinkedHashSet<>(); String query = ""; Tab(File d) { dir = d; } }
    List<Tab> tabs; int curTab; int pendingScroll = -1; AbsListView curLv;
    void ensureTabs() {
        if (tabs != null) return;
        tabs = new ArrayList<>();
        tabs.add(new Tab(null));
        curTab = 0;
    }
    void saveTabs() { /* tabs live only while the app is alive; nothing is stored */ }
    void saveTabState() {
        if (tabs == null || curTab >= tabs.size()) return;
        Tab t = tabs.get(curTab);
        t.dir = mode == 1 ? curDir : null; t.query = query;
        t.sel = new LinkedHashSet<>(sel);
        if (curLv != null) t.scroll = curLv.getFirstVisiblePosition();
    }
    void loadTab(int i) {
        curTab = i;
        Tab n = tabs.get(i);
        query = n.query;
        sel.clear(); sel.addAll(n.sel);
        pendingScroll = n.scroll;
        if (n.dir == null) { mode = 0; showHome(); return; }
        curDir = n.dir; mode = 1;
        showFiles();
    }
    void switchTab(int i) { if (i == curTab) return; saveTabState(); loadTab(i); }
    void newTab(File d) {
        ensureTabs();
        if (tabs.size() >= 20) { toast(Lang.t("الحد الأقصى 20 تبويباً")); return; }
        saveTabState();
        tabs.add(curTab + 1, new Tab(d));
        curTab++;
        query = ""; sel.clear(); pendingScroll = -1;
        if (d == null) { mode = 0; showHome(); return; }
        curDir = d; mode = 1;
        showFiles();
    }
    void closeTab(int i) {
        saveTabState();
        tabs.remove(i);
        if (tabs.isEmpty()) tabs.add(new Tab(null));
        if (i == curTab) loadTab(Math.min(i, tabs.size() - 1));
        else { if (i < curTab) curTab--; pendingScroll = tabs.get(curTab).scroll; saveTabs(); showFiles(); }
    }
    String tabTitle(Tab t) { return t.dir == null ? Lang.t("الرئيسية") : t.dir.equals(root) ? Lang.t("الذاكرة الداخلية") : t.dir.getName(); }
    View tabStrip() {
        HorizontalScrollView hs = new HorizontalScrollView(this);
        hs.setHorizontalScrollBarEnabled(false);
        hs.setBackgroundColor(DARK ? 0x66121533 : 0x66EDE9FE);
        LinearLayout row = rowL();
        row.setPadding(dp(6), dp(6), dp(6), dp(6));
        for (int i = 0; i < tabs.size(); i++) {
            final int k = i;
            boolean act = i == curTab;
            LinearLayout pill = rowL();
            pill.setGravity(Gravity.CENTER_VERTICAL);
            pill.setPadding(dp(12), dp(6), dp(6), dp(6));
            pill.setBackground(ripple(act ? round(P, 16) : glassBg(16)));
            TextView t = label(tabTitle(tabs.get(i)), 13, act ? Color.WHITE : TXT, act);
            t.setSingleLine(true); t.setEllipsize(android.text.TextUtils.TruncateAt.MIDDLE);
            t.setMaxWidth(dp(120));
            pill.addView(t);
            if (tabs.size() > 1) {
                TextView x = label("✕", 12, act ? Color.WHITE : SUB, true);
                x.setPadding(dp(8), dp(2), dp(6), dp(2));
                x.setOnClickListener(v -> closeTab(k));
                pill.addView(x);
            } else pill.setPadding(dp(12), dp(6), dp(12), dp(6));
            pill.setOnClickListener(v -> switchTab(k));
            pill.setOnLongClickListener(v -> { if (tabs.size() > 1) closeTab(k); return true; });
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-2, -2);
            lp.setMargins(dp(3), 0, dp(3), 0);
            row.addView(pill, lp);
        }
        TextView plus = label("+", 18, ACP, true);
        plus.setGravity(Gravity.CENTER);
        plus.setPadding(dp(14), dp(2), dp(14), dp(2));
        plus.setBackground(ripple(glassBg(16)));
        plus.setOnClickListener(v -> newTab(null));
        row.addView(plus, new LinearLayout.LayoutParams(-2, -2));
        hs.addView(row);
        final int cur = curTab;
        hs.post(() -> { View c = row.getChildAt(cur); if (c != null) hs.scrollTo(Math.max(0, c.getLeft() - dp(40)), 0); });
        return hs;
    }

    void showFiles() {
        LinearLayout page = col();
        LinearLayout bar = (LinearLayout) topBar(curTitle(), true);
        titleView = (TextView) bar.getChildAt(1);
        View sortB = gi("sort", 22, Color.WHITE);
        sortB.setOnClickListener(v -> sortMenu(v));
        bar.addView(sortB, new LinearLayout.LayoutParams(dp(40), dp(36)));
        final boolean mediaCat = mode == 2 && (catKey.equals("images") || catKey.equals("videos"));
        final boolean catGrid = mediaCat && prefs().getBoolean("catGrid", true);
        if (mediaCat) {
            View gt = gi(catGrid ? "menu" : "grid", 22, Color.WHITE);
            gt.setOnClickListener(v -> { prefs().edit().putBoolean("catGrid", !catGrid).apply(); showFiles(); });
            bar.addView(gt, new LinearLayout.LayoutParams(dp(40), dp(36)));
        }
        if (mode == 1) {
            View nf = gi("folderplus", 22, Color.WHITE);
            nf.setOnClickListener(v -> newChooser());
            bar.addView(nf, new LinearLayout.LayoutParams(dp(40), dp(36)));
        }
        page.addView(bar);
        if (mode == 1) { ensureTabs(); tabs.get(curTab).dir = curDir; saveTabs(); page.addView(tabStrip()); page.addView(breadcrumb()); }
        statusTv = label("", 12, ACC, true);
        statusTv.setPadding(dp(14), dp(6), dp(14), dp(2));
        statusTv.setVisibility(View.GONE);
        page.addView(statusTv);

        EditText se = styled(new EditText(this));
        se.setHint(Lang.t("🔍  بحث بالاسم")); se.setTextColor(TXT); se.setHintTextColor(SUB);
        se.setSingleLine(true);
        se.setTextSize(14);
        se.setText(query);
        se.setBackground(glassBg(18));
        if (Build.VERSION.SDK_INT >= 21) se.setElevation(dp(2));
        se.setPadding(dp(14), dp(8), dp(14), dp(8));
        LinearLayout.LayoutParams sp = new LinearLayout.LayoutParams(-1, -2);
        sp.setMargins(dp(10), dp(8), dp(10), dp(4));
        page.addView(se, sp);

        fa = new FileAdapter();
        fa.grid = mode == 1 || catGrid;
        fa.gridTile = mode == 1 ? 64 : 88;
        fa.src = loadItems();
        fa.refilter();
        prefetchApps(fa.src);
        se.addTextChangedListener(new TextWatcher() {
            public void beforeTextChanged(CharSequence s, int a, int b, int c) {}
            public void onTextChanged(CharSequence s, int a, int b, int c) {}
            public void afterTextChanged(Editable e) { query = e.toString(); fa.refilter(); }
        });

        AbsListView lv;
        if (fa.grid) {
            GridView gv = new GridView(this);
            gv.setNumColumns(mode == 1 ? 4 : 3);
            gv.setVerticalSpacing(dp(6));
            gv.setPadding(dp(4), dp(6), dp(4), dp(6));
            gv.setClipToPadding(false);
            gv.setPadding(dp(4), dp(6), dp(4), dp(90));
            lv = gv;
        } else {
            ListView l = new ListView(this);
            l.setDivider(null);
            l.setClipToPadding(false); l.setPadding(0, 0, 0, dp(90));
            lv = l;
        }
        lv.setFastScrollEnabled(true);
        lv.setVerticalScrollbarPosition(View.SCROLLBAR_POSITION_RIGHT);
        ((AdapterView<ListAdapter>) lv).setAdapter(fa);
        curLv = lv;
        if (pendingScroll > 0 && mode == 1) { final int ps = pendingScroll; lv.post(() -> lv.setSelection(ps)); }
        pendingScroll = -1;
        lv.setOnItemClickListener((p, v, i, id) -> {
            Item it = fa.shown.get(i);
            if (!sel.isEmpty()) { toggle(it.f.getPath()); return; }
            if (it.dir) { curDir = it.f; mode = 1; query = ""; sel.clear(); showFiles(); }
            else if (it.shell) toast(Lang.t("انسخ الملف لمكان عادي أولاً لفتحه"));
            else if (ext(it.f).equals("apk")) installApk(it.f);
            else if (isText(it.f) && it.size < 512 * 1024) editNote(it.f);
            else openFile(it.f);
        });
        lv.setOnItemLongClickListener((p, v, i, id) -> { toggle(fa.shown.get(i).f.getPath()); return true; });
        PullRefresh lw = new PullRefresh(this, ACP, GL, GLS);
        lw.setList(lv);
        lw.addView(lv, new FrameLayout.LayoutParams(-1, -1));
        TextView emptyTv = label(Lang.t("ما فيه ملفات هنا ✨"), 15, SUB, false);
        emptyTv.setGravity(Gravity.CENTER);
        lw.addView(emptyTv, new FrameLayout.LayoutParams(-1, -1));
        lv.setEmptyView(emptyTv);
        final PullRefresh pull = lw;
        pull.setListener(done -> reloadFolder(done));
        page.addView(lw, new LinearLayout.LayoutParams(-1, 0, 1));

        selBar = col();
        page.addView(selBar);
        setScreen(page);
        updateBars();
        if (focusSearch) { focusSearch = false; se.requestFocus(); getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_VISIBLE | WindowManager.LayoutParams.SOFT_INPUT_ADJUST_PAN); }
    }

    void toggle(String path) {
        if (!sel.remove(path)) sel.add(path);
        fa.notifyDataSetChanged();
        updateBars();
    }

    void updateBars() {
        if (selBar == null) return;
        selBar.removeAllViews();
        if (!sel.isEmpty()) {
            titleView.setText(sel.size() + Lang.t(" محدد"));
            List<Object[]> acts = new ArrayList<>();
            acts.add(new Object[]{"copy", Lang.t("نسخ"), 0, (View.OnClickListener) v -> setClip(false)});
            acts.add(new Object[]{"move", Lang.t("نقل"), 0, (View.OnClickListener) v -> setClip(true)});
            acts.add(new Object[]{"trash", Lang.t("حذف"), 1, (View.OnClickListener) v -> confirmDelete(selFiles())});
            acts.add(new Object[]{"share", Lang.t("مشاركة"), 0, (View.OnClickListener) v -> share(selFiles())});
            if (sel.size() == 1) acts.add(new Object[]{"info", Lang.t("معلومات"), 0, (View.OnClickListener) v -> showInfo(selFiles().get(0))});
            acts.add(new Object[]{"folderplus", Lang.t("ضغط"), 0, (View.OnClickListener) v -> compressDialog(selFiles())});
            if (sel.size() == 1) {
                File one = selFiles().get(0);
                if (Archives.isArchive(one)) acts.add(new Object[]{"archive", Lang.t("فك الضغط"), 0, (View.OnClickListener) v -> extractDialog(one)});
                acts.add(new Object[]{"rename", Lang.t("تسمية"), 0, (View.OnClickListener) v -> rename(one)});
                if (one.isDirectory() && !restricted(one)) acts.add(new Object[]{"eyeoff", Lang.t("إخفاء"), 0, (View.OnClickListener) v -> { Set<String> h = hiddenSet(); h.add(one.getPath()); prefs().edit().putStringSet("hide", h).apply(); sel.clear(); toast(Lang.t("أُخفي. تقدر تظهره من الأدوات ← قائمة الإخفاء")); showFiles(); startScan(); }});
                if (one.isDirectory() && mode == 1) acts.add(new Object[]{"newtab", Lang.t("تبويب"), 0, (View.OnClickListener) v -> { sel.clear(); newTab(one); }});
                if (one.isDirectory() || restricted(one)) acts.add(new Object[]{"star", Lang.t("مفضلة"), 0, (View.OnClickListener) v -> { List<File> bm = bookmarks(); if (!bm.contains(one)) bm.add(one); saveBookmarks(bm); toast(Lang.t("أُضيف للمفضلة")); }});
            }
            boolean allSel = true; for (Item it : fa.shown) if (!sel.contains(it.f.getPath())) { allSel = false; break; }
            final boolean allF = allSel;
            acts.add(new Object[]{"selectall", allF ? Lang.t("لا شيء") : Lang.t("الكل"), 0, (View.OnClickListener) v -> { if (allF) sel.clear(); else for (Item it : fa.shown) sel.add(it.f.getPath()); fa.notifyDataSetChanged(); updateBars(); }});
            acts.add(new Object[]{"close", Lang.t("إغلاق"), 0, (View.OnClickListener) v -> { sel.clear(); fa.notifyDataSetChanged(); updateBars(); }});
            selBar.addView(floatBar(acts, sel.size() + Lang.t(" محدد")));
        } else {
            if (titleView != null) titleView.setText(curTitle());
            if (mode == 1 && !clip.isEmpty()) {
                List<Object[]> acts = new ArrayList<>();
                acts.add(new Object[]{"check", (clipMove ? Lang.t("نقل ") : Lang.t("نسخ ")) + Lang.t(" هنا").trim(), 0, (View.OnClickListener) v -> paste()});
                acts.add(new Object[]{"close", Lang.t("إلغاء"), 0, (View.OnClickListener) v -> { clip.clear(); updateBars(); }});
                selBar.addView(floatBar(acts, clip.size() + (clipMove ? Lang.t(" للنقل") : Lang.t(" للنسخ"))));
            }
        }
    }
    View floatBar(List<Object[]> acts, String info) {
        FrameLayout wrap = new FrameLayout(this);
        wrap.setPadding(dp(10), dp(4), dp(10), dp(10));
        LinearLayout card = col();
        card.setLayoutDirection(Lang.EN ? View.LAYOUT_DIRECTION_LTR : View.LAYOUT_DIRECTION_RTL);
        GradientDrawable g = new GradientDrawable();
        g.setColor(DARK ? 0xF2191D40 : 0xF4FFFFFF); g.setCornerRadius(dp(24)); g.setStroke(dp(1), DARK ? 0x66C9BBFF : 0x55A78BFA);
        card.setBackground(g);
        if (Build.VERSION.SDK_INT >= 21) card.setElevation(dp(8));
        TextView cnt = label(info, 12, SUB, true);
        cnt.setPadding(dp(16), dp(8), dp(16), 0);
        card.addView(cnt);
        HorizontalScrollView hs = new HorizontalScrollView(this);
        hs.setHorizontalScrollBarEnabled(false);
        LinearLayout row = rowL();
        row.setPadding(dp(6), dp(2), dp(6), dp(6));
        int avail = getResources().getDisplayMetrics().widthPixels - dp(20 + 12);
        int w = Math.max(dp(66), avail / acts.size());
        for (Object[] a : acts) {
            LinearLayout cell = col();
            cell.setGravity(Gravity.CENTER_HORIZONTAL);
            cell.setPadding(dp(2), dp(8), dp(2), dp(6));
            cell.setBackground(ripple(null));
            int tint = ((Integer) a[2]) == 1 ? RED : ACC;
            cell.addView(gi((String) a[0], 24, tint), new LinearLayout.LayoutParams(dp(26), dp(26)));
            TextView l = label((String) a[1], 11, ((Integer) a[2]) == 1 ? RED : TXT, false);
            l.setSingleLine(true); l.setGravity(Gravity.CENTER);
            l.setPadding(0, dp(3), 0, 0);
            cell.addView(l, new LinearLayout.LayoutParams(-2, -2));
            cell.setOnClickListener((View.OnClickListener) a[3]);
            row.addView(cell, new LinearLayout.LayoutParams(w, -2));
        }
        hs.addView(row);
        card.addView(hs);
        wrap.addView(card, new FrameLayout.LayoutParams(-1, -2));
        return wrap;
    }
    void addAct(LinearLayout r, String t, View.OnClickListener l) {
        TextView b = label(t, 13, Color.WHITE, true);
        b.setGravity(Gravity.CENTER);
        b.setPadding(dp(6), dp(8), dp(6), dp(8));
        b.setOnClickListener(l);
        r.addView(b, new LinearLayout.LayoutParams(0, -2, 1));
    }
    List<File> selFiles() { List<File> l = new ArrayList<>(); for (String s : sel) l.add(new File(s)); return l; }

    void showInfo(final File f) {
        Item it = null;
        if (fa != null) for (Item i : fa.src) if (i.f.getPath().equals(f.getPath())) { it = i; break; }
        final Item hit = it;
        final boolean shell = hit != null && hit.shell;
        final boolean isDir = hit != null ? hit.dir : f.isDirectory();
        final long sz = shell ? hit.size : (isDir ? 0 : f.length());
        final long mt = shell ? hit.mtime : f.lastModified();
        final String tn = isDir ? Lang.t("مجلد") : typeName(f);
        final List<String[]> rows = new ArrayList<>();
        final String[] err = new String[1];
        runBg(Lang.t("جارٍ القراءة…"), () -> {
            try { rows.addAll(Thumbs.details(this, f, tn, isDir, sz, mt, shell)); }
            catch (Throwable t) { err[0] = String.valueOf(t); }
        }, () -> showDetails(f, tn, isDir, rows, err[0]));
    }

    /** Details sheet: name, type, size, dates, where it came from and the full path. */
    void showDetails(final File f, String tn, boolean isDir, List<String[]> rows, String err) {
        LinearLayout box = col();
        box.setLayoutDirection(Lang.EN ? View.LAYOUT_DIRECTION_LTR : View.LAYOUT_DIRECTION_RTL);
        box.setPadding(dp(2), dp(2), dp(2), dp(2));

        LinearLayout head = rowL();
        head.setPadding(0, 0, 0, dp(4));
        View ic = isDir ? new Icons.FolderIcon(this, folderGlyph(f.getName()), folderLetter(f.getName()))
                        : new Icons.FileIcon(this, ext(f));
        head.addView(ic, new LinearLayout.LayoutParams(dp(36), dp(36)));
        LinearLayout ht = col();
        TextView nm = label(f.getName(), 15, TXT, true);
        TextView tp = label(tn, 11, SUB, false);
        ht.addView(nm); ht.addView(tp);
        LinearLayout.LayoutParams hl = new LinearLayout.LayoutParams(0, -2, 1);
        hl.setMargins(dp(10), 0, 0, 0);
        head.addView(ht, hl);
        box.addView(head, new LinearLayout.LayoutParams(-1, -2));

        if (err != null) box.addView(label(Lang.t("تعذر قراءة بعض التفاصيل: ") + err, 11, RED, false));
        for (int i = 0; i < rows.size(); i++) {
            String[] r = rows.get(i);
            LinearLayout line = col();
            line.setPadding(0, dp(7), 0, dp(7));
            line.addView(label(r[0], 11, SUB, false));
            TextView v = label(r[1], 13, TXT, false);
            v.setTextIsSelectable(true);
            line.addView(v);
            box.addView(line, new LinearLayout.LayoutParams(-1, -2));
            if (i < rows.size() - 1) {
                View dv = new View(this);
                dv.setBackgroundColor(DARK ? 0x22FFFFFF : 0x11000000);
                box.addView(dv, new LinearLayout.LayoutParams(-1, 1));
            }
        }

        ScrollView sv = new ScrollView(this);
        sv.addView(box);
        final AlertDialog d = dlg()
            .setTitle(Lang.t("معلومات"))
            .setView(sv)
            .setPositiveButton(Lang.t("تمام"), null)
            .setNeutralButton(Lang.t("نسخ التفاصيل"), (x, w) -> {
                StringBuilder sb = new StringBuilder();
                for (String[] r : rows) sb.append(r[0]).append(": ").append(r[1]).append("\n");
                android.content.ClipboardManager cb = (android.content.ClipboardManager) getSystemService(CLIPBOARD_SERVICE);
                if (cb != null) cb.setPrimaryClip(ClipData.newPlainText("info", sb.toString()));
                toast(Lang.t("اتنسخت التفاصيل"));
            })
            .create();
        d.show();
        sv.post(() -> {
            int max = (int) (getResources().getDisplayMetrics().heightPixels * 0.58f);
            if (sv.getHeight() > max) {
                ViewGroup.LayoutParams lp = sv.getLayoutParams();
                lp.height = max;
                sv.setLayoutParams(lp);
            }
        });
    }
    String typeName(File f) {
        String e = ext(f);
        if (inCat(new Item(f), "images")) return Lang.t("صورة ") + e.toUpperCase();
        if (inCat(new Item(f), "videos")) return Lang.t("فيديو ") + e.toUpperCase();
        if (inCat(new Item(f), "audio")) return Lang.t("صوت ") + e.toUpperCase();
        if (e.equals("pdf")) return Lang.t("مستند PDF");
        if (e.equals("apk")) return Lang.t("تطبيق أندرويد APK");
        if (inCat(new Item(f), "docs")) return Lang.t("مستند ") + e.toUpperCase();
        if (inCat(new Item(f), "archives")) return Lang.t("ملف مضغوط");
        return e.isEmpty() ? Lang.t("ملف") : Lang.t("ملف ") + e.toUpperCase();
    }

    void sortMenu(View anchor) {
        String[] names = {Lang.t("الاسم"), Lang.t("الحجم"), Lang.t("التاريخ"), Lang.t("النوع"), sortDesc ? Lang.t("الترتيب: تنازلي (اضغط للتبديل)") : Lang.t("الترتيب: تصاعدي (اضغط للتبديل)")};
        choose(Lang.t("ترتيب"), names, sortKey, i -> {
            sortTouched = true;
            if (i == 4) sortDesc = !sortDesc; else sortKey = i;
            fa.refilter();
        });
    }

    float swX, swY; long swT;
    @Override public boolean dispatchTouchEvent(android.view.MotionEvent e) {
        boolean r = super.dispatchTouchEvent(e);
        if (prefs().getBoolean("swipeBack", true)) {
            if (e.getActionMasked() == android.view.MotionEvent.ACTION_DOWN) { swX = e.getX(); swY = e.getY(); swT = e.getEventTime(); }
            else if (e.getActionMasked() == android.view.MotionEvent.ACTION_UP) {
                float dx = e.getX() - swX, dy = Math.abs(e.getY() - swY);
                if (dx > dp(130) && dy < dx * 0.4f && e.getEventTime() - swT < 500 && !(mode == 0 && drawer == null)) onBackPressed();
            }
        }
        return r;
    }

    @Override public void onBackPressed() {
        if (drawer != null) { closeDrawer(); return; }
        if (mode == 5 || mode == 6) { mode = 0; showHome(); return; }
        if (mode == 1 || mode == 2) {
            if (!sel.isEmpty()) { sel.clear(); fa.notifyDataSetChanged(); updateBars(); return; }
            if (mode == 1 && !curDir.equals(root)) { curDir = curDir.getParentFile(); query = ""; showFiles(); return; }
            mode = 0; showHome();
        } else if (mode == 3) { mode = 0; sel.clear(); showHome(); }
        else super.onBackPressed();
    }

    // ---------- file operations ----------
    void runBg(String msg, Runnable work, Runnable done) {
        busy = dlg().setMessage(msg).setCancelable(false).create();
        busy.show();
        new Thread(() -> {
            try { work.run(); } catch (Throwable t) { runOnUiThread(() -> toast(Lang.t("خطأ: ") + t.getMessage())); }
            runOnUiThread(() -> { if (busy != null) busy.dismiss(); busy = null; if (done != null) done.run(); });
        }).start();
    }

    void setClip(boolean move) {
        clip = selFiles(); clipMove = move; sel.clear();
        if (mode != 1) { curDir = root; mode = 1; query = ""; showFiles(); toast(Lang.t("افتح المجلد الهدف واضغط لصق")); }
        else { fa.notifyDataSetChanged(); updateBars(); toast(Lang.t("افتح المجلد الهدف واضغط لصق")); }
    }

    File unique(File dir, String name) {
        boolean rs = restricted(dir);
        File f = new File(dir, name);
        if (!(rs ? Sh.exists(this, f) : f.exists())) return f;
        int dot = name.lastIndexOf('.');
        String base = dot > 0 ? name.substring(0, dot) : name, ex = dot > 0 ? name.substring(dot) : "";
        for (int i = 1; ; i++) { f = new File(dir, base + " (" + i + ")" + ex); if (!(rs ? Sh.exists(this, f) : f.exists())) return f; }
    }

    static void copyRec(File s, File d) throws IOException {
        if (s.isDirectory()) {
            if (!d.mkdirs() && !d.isDirectory()) throw new IOException(Lang.t("تعذر إنشاء المجلد"));
            File[] fs = s.listFiles();
            if (fs != null) for (File f : fs) copyRec(f, new File(d, f.getName()));
        } else {
            try (InputStream in = new FileInputStream(s); OutputStream out = new FileOutputStream(d)) {
                byte[] b = new byte[64 * 1024]; int n;
                while ((n = in.read(b)) > 0) out.write(b, 0, n);
            }
            d.setLastModified(s.lastModified());
        }
    }
    /** All deletes in the app go through PathGuard (same rules as the Shizuku service). */
    static boolean delRec(File f) { return PathGuard.delete(f) == null; }

    void paste() {
        final List<File> items = new ArrayList<>(clip);
        final boolean mv = clipMove;
        final File dest = curDir;
        final int[] fail = {0};
        runBg(mv ? Lang.t("جارٍ النقل…") : Lang.t("جارٍ النسخ…"), () -> {
            for (File s : items) {
                try {
                    if (s.isDirectory() && (dest.getPath() + "/").startsWith(s.getPath() + "/")) { fail[0]++; continue; }
                    File d = unique(dest, s.getName());
                    if (restricted(s) || restricted(dest)) {
                        if (!Sh.granted()) { fail[0]++; continue; }
                        if (!(mv ? Sh.move(this, s, d) : Sh.copy(this, s, d))) fail[0]++;
                    } else if (mv) { if (!s.renameTo(d)) { copyRec(s, d); delRec(s); } }
                    else copyRec(s, d);
                } catch (IOException e) { fail[0]++; }
            }
        }, () -> {
            clip.clear();
            toast(fail[0] == 0 ? Lang.t("تم") : Lang.t("فشل ") + fail[0] + Lang.t(" عنصر"));
            showFiles(); onScanDone = null; startScan();
        });
    }

    // trash (recycle bin) lives in a hidden folder on internal storage
    File trashDir() { File d = new File(root, ".FM_Trash"); d.mkdirs(); return d; }
    File trashIndex() { return new File(trashDir(), "index.tsv"); }
    Map<String, String> trashMap() {
        Map<String, String> m = new LinkedHashMap<>();
        File ix = trashIndex();
        if (!ix.exists()) return m;
        try (BufferedReader r = new BufferedReader(new InputStreamReader(new FileInputStream(ix), "UTF-8"))) {
            String l;
            while ((l = r.readLine()) != null) { int t = l.indexOf('\t'); if (t > 0) m.put(l.substring(0, t), l.substring(t + 1)); }
        } catch (IOException e) { }
        return m;
    }
    void saveTrash(Map<String, String> m) {
        try (Writer w = new OutputStreamWriter(new FileOutputStream(trashIndex()), "UTF-8")) {
            for (Map.Entry<String, String> e : m.entrySet()) {
                if (new File(trashDir(), e.getKey()).exists()) w.write(e.getKey() + "\t" + e.getValue() + "\n");
            }
        } catch (IOException e) { }
    }
    synchronized boolean toTrash(File f) {
        String tn = System.currentTimeMillis() + "_" + f.getName();
        File t = new File(trashDir(), tn);
        if (!f.renameTo(t)) return false;
        Map<String, String> m = trashMap();
        m.put(tn, f.getPath());
        saveTrash(m);
        return true;
    }



    // ---------- create ZIP ----------
    void compressDialog(List<File> items) {
        for (File f : items) if (restricted(f)) { toast(Lang.t("الضغط داخل Android/data غير مدعوم")); return; }
        final File parent = mode == 1 && curDir != null && !restricted(curDir) ? curDir : items.get(0).getParentFile();
        String def = items.size() == 1 ? Archives.baseName(items.get(0)) : (parent.getName().isEmpty() ? "Archive" : parent.getName());
        if (items.size() == 1 && items.get(0).isDirectory()) def = items.get(0).getName();
        final EditText e = styled(new EditText(this));
        e.setText(def); e.setSelectAllOnFocus(true); e.setSingleLine(true);
        dlg().setTitle(Lang.t("ضغط ") + items.size() + Lang.t(" عنصر إلى ZIP")).setView(e)
            .setMessage(Lang.t("اسم الملف (بدون .zip)، في: ") + parent.getPath())
            .setPositiveButton(Lang.t("ضغط"), (d, w) -> {
                String nm = e.getText().toString().trim().replace("/", "_").replace("\\", "_");
                if (nm.isEmpty() || nm.equals(".") || nm.equals("..")) { toast(Lang.t("الاسم غير صالح")); return; }
                if (nm.toLowerCase(java.util.Locale.ROOT).endsWith(".zip")) nm = nm.substring(0, nm.length() - 4);
                File out = new File(parent, nm + ".zip");
                for (int i = 1; out.exists(); i++) out = new File(parent, nm + " (" + i + ").zip");
                runCompress(items, out);
            })
            .setNegativeButton(Lang.t("إلغاء"), null).show();
    }

    void runCompress(List<File> items, File out) {
        final java.util.concurrent.atomic.AtomicBoolean cancel = new java.util.concurrent.atomic.AtomicBoolean(false);
        final AlertDialog pd = dlg().setTitle(Lang.t("جارٍ الضغط…")).setMessage(out.getName()).setCancelable(false)
            .setNegativeButton(Lang.t("إلغاء"), (d, w) -> cancel.set(true)).create();
        pd.show();
        final long[] last = {0};
        new Thread(() -> {
            final Archives.Result r = Archives.zipCreate(items, out, (done, total, name) -> {
                long now = System.currentTimeMillis();
                if (now - last[0] < 200) return;
                last[0] = now;
                final String msg = out.getName() + "\n" + (total > 0 ? (int) (done * 100 / total) + "%  " : "") + fmtL(done) + (total > 0 ? " / " + fmtL(total) : "") + "\n" + name;
                runOnUiThread(() -> { if (pd.isShowing()) pd.setMessage(msg); });
            }, cancel);
            runOnUiThread(() -> {
                if (pd.isShowing()) pd.dismiss();
                String res;
                if (r.cancelled) res = Lang.t("أُلغي الضغط ولم يُنشأ ملف.");
                else if (r.error != null) res = r.error.equals("no space") ? Lang.t("المساحة ما تكفي.") : r.error.equals("too big") ? Lang.t("الحجم أكبر من 3.9 جيجابايت، ما يدعمه ZIP هنا.") : r.error.equals("empty") ? Lang.t("ما فيه ملفات للضغط.") : Lang.t("تعذر الضغط: ") + r.error;
                else res = Lang.t("تم الضغط: ") + out.getName() + "\n" + r.files + Lang.t(" ملف") + (r.folders > 0 ? Lang.t(" و") + r.folders + Lang.t(" مجلد") : "") + " • " + fmtL(out.length()) + (r.failed > 0 ? "\n" + Lang.t("فشل ") + r.failed + Lang.t(" عنصر") : "");
                dlg().setTitle(Lang.t("ضغط")).setMessage(res)
                    .setNegativeButton(Lang.t("تمام"), (d, w) -> { sel.clear(); refreshScreen(); startScan(); }).show();
                sel.clear(); startScan();
            });
        }).start();
    }

    // ---------- extract ZIP / RAR ----------
    void extractDialog(File a) {
        if (restricted(a)) { toast(Lang.t("فك الضغط داخل Android/data غير مدعوم")); return; }
        File parent = a.getParentFile();
        String note = !a.getName().toLowerCase(java.util.Locale.ROOT).endsWith(".zip") ? Lang.t("RAR (بما فيه RAR 5) و7z وtar: المحمية بكلمة سر غير مدعومة.") : Lang.t("ZIP: الملفات المحمية بكلمة سر غير مدعومة.");
        dlg().setTitle(Lang.t("فك الضغط: ") + a.getName())
            .setMessage(Lang.t("الحجم: ") + fmtL(a.length()) + "\n\n" + note)
            .setPositiveButton(Lang.t("لمجلد جديد"), (d, w) -> runExtract(a, Archives.uniqueDir(parent, Archives.baseName(a))))
            .setNeutralButton(Lang.t("هنا"), (d, w) -> runExtract(a, parent))
            .setNegativeButton(Lang.t("إلغاء"), null).show();
    }

    void runExtract(File a, File dest) {
        final java.util.concurrent.atomic.AtomicBoolean cancel = new java.util.concurrent.atomic.AtomicBoolean(false);
        final AlertDialog pd = dlg().setTitle(Lang.t("جارٍ فك الضغط…")).setMessage(a.getName()).setCancelable(false)
            .setNegativeButton(Lang.t("إلغاء"), (d, w) -> cancel.set(true)).create();
        pd.show();
        final long[] last = {0};
        new Thread(() -> {
            final Archives.Result r = Archives.extract(a, dest, (done, total, name) -> {
                long now = System.currentTimeMillis();
                if (now - last[0] < 200) return;
                last[0] = now;
                final String msg = a.getName() + "\n" + (total > 0 ? (int) (done * 100 / total) + "%  " : "") + fmtL(done) + (total > 0 ? " / " + fmtL(total) : "") + "\n" + name;
                runOnUiThread(() -> { if (pd.isShowing()) pd.setMessage(msg); });
            }, cancel);
            runOnUiThread(() -> {
                if (pd.isShowing()) pd.dismiss();
                String res;
                if (r.cancelled) res = Lang.t("أُلغي فك الضغط. الملفات اللي اتفكت بقيت في: ") + dest.getPath();
                else if (r.error != null) res = errText(r.error);
                else res = Lang.t("تم فك ") + r.files + Lang.t(" ملف") + (r.folders > 0 ? Lang.t(" و") + r.folders + Lang.t(" مجلد") : "") + " (" + fmtL(r.bytes) + ")\n" + dest.getPath();
                if (!r.cancelled && r.error == null && r.skipped() > 0)
                    res += "\n\n" + Lang.t("تم تخطي ") + r.skipped() + Lang.t(" عنصر: ") + (r.skippedUnsafe > 0 ? r.skippedUnsafe + Lang.t(" بمسار غير آمن، ") : "") + (r.skippedEncrypted > 0 ? r.skippedEncrypted + Lang.t(" محمي بكلمة سر، ") : "") + (r.failed > 0 ? r.failed + Lang.t(" فشل") : "");
                dlg().setTitle(Lang.t("فك الضغط")).setMessage(res)
                    .setPositiveButton(Lang.t("افتح المجلد"), (d, w) -> { sel.clear(); curDir = dest; mode = 1; query = ""; showFiles(); startScan(); })
                    .setNegativeButton(Lang.t("تمام"), (d, w) -> { sel.clear(); refreshScreen(); startScan(); }).show();
                startScan();
            });
        }).start();
    }
    String errText(String e) {
        switch (e) {
            case "rar-old": return Lang.t("فك RAR يحتاج أندرويد 8.0 أو أحدث. ZIP يشتغل على كل الإصدارات.");
            case "rar5": return Lang.t("ملفات RAR 5 غير مدعومة في هذا الجهاز.");
            case "native": return Lang.t("مكتبة فك 7z/tar ما اشتغلت على هذا الجهاز.");
            case "encrypted": return Lang.t("الأرشيف محمي بكلمة سر وهذا غير مدعوم.");
            case "corrupt": return Lang.t("الأرشيف تالف أو مو بصيغة RAR/ZIP صحيحة.");
            case "no space": return Lang.t("المساحة ما تكفي لفك الضغط.");
            default: return Lang.t("تعذر فك الضغط: ") + e;
        }
    }

    void confirmDelete(List<File> files) {
        boolean anyRestricted = false;
        for (File f : files) if (restricted(f)) anyRestricted = true;
        final boolean noTrash = anyRestricted;
        AlertDialog.Builder b = dlg().setTitle(Lang.t("حذف ") + files.size() + Lang.t(" عنصر؟"));
        String base;
        if (noTrash) {
            base = Lang.t("عناصر Android/data تُحذف نهائياً.");
            b.setPositiveButton(Lang.t("حذف نهائي"), (d, w) -> doDelete(files, true));
        } else {
            base = Lang.t("تنتقل لسلة المحذوفات وتقدر ترجعها. أو احذفها نهائياً.");
            b.setPositiveButton(Lang.t("للسلة"), (d, w) -> doDelete(files, false));
            b.setNeutralButton(Lang.t("حذف نهائي"), (d, w) -> doDelete(files, true));
        }
        b.setNegativeButton(Lang.t("إلغاء"), null);
        showWithSize(b, base, files);
    }

    void doDelete(List<File> files, boolean permanent) {
        final int[] fail = {0};
        final List<File> noBin = new ArrayList<>();   // could not be moved to the bin: never deleted silently
        runBg(Lang.t("جارٍ الحذف…"), () -> {
            for (File f : files) {
                if (restricted(f)) { if (!Sh.granted() || !Sh.rm(this, f)) fail[0]++; }
                else if (permanent) { if (!delRec(f)) fail[0]++; }
                else if (!toTrash(f)) noBin.add(f);
            }
        }, () -> {
            sel.clear(); toast(fail[0] == 0 ? Lang.t("تم") : Lang.t("فشل ") + fail[0] + Lang.t(" عنصر"));
            if (!noBin.isEmpty()) {
                showWithSize(dlg().setTitle(Lang.t("تعذر النقل للسلة لـ ") + noBin.size() + Lang.t(" عنصر"))
                    .setPositiveButton(Lang.t("حذف نهائي"), (d2, w2) -> doDelete(noBin, true))
                    .setNegativeButton(Lang.t("إلغاء"), null), Lang.t("ما اتحذفوا. تحب تحذفهم نهائياً؟ ما تقدر ترجعهم بعدها."), noBin);
            }
            if (mode == 3) showDuplicatesOrCleanupAgain(); else showFiles();
            startScan();
        });
    }

    void rename(File f) {
        EditText e = styled(new EditText(this));
        e.setText(f.getName());
        e.setSelectAllOnFocus(true);
        dlg().setTitle(Lang.t("إعادة تسمية")).setView(e)
            .setPositiveButton(Lang.t("حفظ"), (d, w) -> {
                String n = e.getText().toString().trim();
                if (n.isEmpty() || n.contains("/")) { toast(Lang.t("اسم غير صالح")); return; }
                File t = new File(f.getParentFile(), n);
                if (restricted(f)) {
                    final boolean[] ok = {false};
                    runBg(Lang.t("جارٍ التنفيذ…"), () -> ok[0] = Sh.granted() && !Sh.exists(this, t) && Sh.move(this, f, t), () -> { if (ok[0]) { sel.clear(); showFiles(); } else toast(Lang.t("فشلت إعادة التسمية")); });
                    return;
                }
                if (t.exists()) { toast(Lang.t("الاسم موجود مسبقاً")); return; }
                if (f.renameTo(t)) { sel.clear(); showFiles(); startScan(); } else toast(Lang.t("فشلت إعادة التسمية"));
            }).setNegativeButton(Lang.t("إلغاء"), null).show();
    }

    static final String[][] NEWT = {{"folder", "مجلد", ""}, {"docx", "وورد", "docx"}, {"xlsx", "إكسل", "xlsx"}, {"pptx", "باوربوينت", "pptx"}, {"txt", "نص", "txt"}, {"file", "ملف", ""}};
    static class NewIcon extends View {
        final String k; final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        NewIcon(Context c, String k) { super(c); this.k = k; }
        @Override protected void onDraw(Canvas cv) {
            float w = getWidth(), h = getHeight(), s = Math.min(w, h);
            float ox = (w - s) / 2, oy = (h - s) / 2;
            if (k.equals("folder")) {
                p.setColor(0xFFF59E0B); cv.drawRoundRect(ox + s * .08f, oy + s * .2f, ox + s * .45f, oy + s * .45f, s * .06f, s * .06f, p);
                p.setColor(0xFFFBBF24); cv.drawRoundRect(ox + s * .08f, oy + s * .3f, ox + s * .92f, oy + s * .8f, s * .08f, s * .08f, p);
                return;
            }
            int col = k.equals("docx") ? 0xFF2B6CB0 : k.equals("xlsx") ? 0xFF1E8E4E : k.equals("pptx") ? 0xFFD9531E : k.equals("txt") ? 0xFF64748B : 0xFF6D28D9;
            p.setColor(0xFFFFFFFF); p.setStyle(Paint.Style.FILL);
            cv.drawRoundRect(ox + s * .2f, oy + s * .08f, ox + s * .8f, oy + s * .92f, s * .08f, s * .08f, p);
            p.setColor(col); p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(s * .05f);
            cv.drawRoundRect(ox + s * .2f, oy + s * .08f, ox + s * .8f, oy + s * .92f, s * .08f, s * .08f, p);
            p.setStyle(Paint.Style.FILL);
            cv.drawRoundRect(ox + s * .2f, oy + s * .3f, ox + s * .8f, oy + s * .62f, 0, 0, p);
            p.setColor(0xFFFFFFFF); p.setTextAlign(Paint.Align.CENTER); p.setFakeBoldText(true); p.setTextSize(s * .24f);
            String t = k.equals("docx") ? "W" : k.equals("xlsx") ? "X" : k.equals("pptx") ? "P" : k.equals("txt") ? "T" : "?";
            cv.drawText(t, ox + s * .5f, oy + s * .54f, p);
            p.setColor(col);
            cv.drawRect(ox + s * .3f, oy + s * .72f, ox + s * .7f, oy + s * .76f, p);
            cv.drawRect(ox + s * .3f, oy + s * .8f, ox + s * .58f, oy + s * .84f, p);
        }
    }

    android.app.Dialog sheet(String title, View body, boolean cancel) {
        android.app.Dialog d = new android.app.Dialog(this);
        d.requestWindowFeature(android.view.Window.FEATURE_NO_TITLE);
        LinearLayout card = col();
        card.setLayoutDirection(Lang.EN ? View.LAYOUT_DIRECTION_LTR : View.LAYOUT_DIRECTION_RTL);
        GradientDrawable g = new GradientDrawable();
        g.setColor(DARK ? 0xF2191D40 : 0xF4FFFFFF); g.setCornerRadius(dp(28)); g.setStroke(dp(1), DARK ? 0x66C9BBFF : 0x55A78BFA);
        card.setBackground(g);
        card.setPadding(dp(18), dp(18), dp(18), dp(10));
        if (title != null) {
            TextView t = label(title, 18, TXT, true);
            t.setGravity(Gravity.CENTER);
            t.setPadding(0, 0, 0, dp(14));
            card.addView(t, new LinearLayout.LayoutParams(-1, -2));
        }
        card.addView(body, new LinearLayout.LayoutParams(-1, -2));
        if (cancel) {
            TextView c = label(Lang.t("إلغاء"), 14, SUB, true);
            c.setGravity(Gravity.CENTER);
            c.setPadding(dp(20), dp(12), dp(20), dp(8));
            c.setOnClickListener(v -> d.dismiss());
            card.addView(c, new LinearLayout.LayoutParams(-1, -2));
        }
        FrameLayout wrap = new FrameLayout(this);
        wrap.setPadding(dp(10), 0, dp(10), dp(10));
        wrap.addView(card, new FrameLayout.LayoutParams(-1, -2));
        d.setContentView(wrap);
        android.view.Window w = d.getWindow();
        if (w != null) {
            w.setBackgroundDrawable(new android.graphics.drawable.ColorDrawable(Color.TRANSPARENT));
            w.setGravity(Gravity.BOTTOM);
            w.setLayout(-1, -2);
            w.setDimAmount(0.55f);
        }
        d.show();
        return d;
    }
    android.graphics.drawable.Drawable ripple(android.graphics.drawable.Drawable bg) {
        return new android.graphics.drawable.RippleDrawable(android.content.res.ColorStateList.valueOf(DARK ? 0x44C9BBFF : 0x336D28D9), bg, null);
    }
    void choose(String title, String[] o, int cur, java.util.function.IntConsumer pick) {
        LinearLayout box = col();
        android.app.Dialog[] dd = new android.app.Dialog[1];
        for (int i = 0; i < o.length; i++) {
            final int k = i;
            LinearLayout r = rowL();
            r.setGravity(Gravity.CENTER_VERTICAL);
            r.setPadding(dp(14), dp(13), dp(14), dp(13));
            r.setBackground(ripple(i == cur ? round(DARK ? 0x442C3166 : 0x33C4B5FD, 14) : null));
            TextView l = label(o[i], 16, TXT, i == cur);
            r.addView(l, new LinearLayout.LayoutParams(0, -2, 1));
            if (i == cur) r.addView(label("✓", 18, ACP, true));
            r.setOnClickListener(v -> { dd[0].dismiss(); pick.accept(k); });
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
            lp.bottomMargin = dp(4);
            box.addView(r, lp);
        }
        dd[0] = sheet(title, box, true);
    }

    void newChooser() {
        LinearLayout box = col();
        android.app.Dialog[] dd = new android.app.Dialog[1];
        int[] tint = {0xFFF59E0B, 0xFF2B6CB0, 0xFF1E8E4E, 0xFFD9531E, 0xFF64748B, 0xFF6D28D9};
        LinearLayout row = null;
        for (int i = 0; i < NEWT.length; i++) {
            final String[] t = NEWT[i];
            if (i % 2 == 0) { row = rowL(); LinearLayout.LayoutParams rp = new LinearLayout.LayoutParams(-1, -2); rp.bottomMargin = dp(10); box.addView(row, rp); }
            LinearLayout tile = col();
            tile.setGravity(Gravity.CENTER_HORIZONTAL);
            tile.setPadding(dp(8), dp(14), dp(8), dp(12));
            tile.setBackground(ripple(round(DARK ? 0x552C3166 : 0x66EDE9FE, 20)));
            FrameLayout ic = new FrameLayout(this);
            ic.setBackground(round((tint[i] & 0xFFFFFF) | 0x33000000, 18));
            FrameLayout.LayoutParams ip = new FrameLayout.LayoutParams(dp(46), dp(46));
            ip.gravity = Gravity.CENTER;
            ic.addView(new NewIcon(this, t[0]), ip);
            tile.addView(ic, new LinearLayout.LayoutParams(dp(68), dp(68)));
            TextView l = label(Lang.t(t[1]), 14, TXT, true);
            l.setGravity(Gravity.CENTER);
            l.setPadding(0, dp(8), 0, 0);
            tile.addView(l, new LinearLayout.LayoutParams(-1, -2));
            tile.setOnClickListener(v -> { dd[0].dismiss(); if (t[0].equals("folder")) newFolder(); else newDoc(t); });
            LinearLayout.LayoutParams tp = new LinearLayout.LayoutParams(0, -2, 1);
            tp.leftMargin = dp(5); tp.rightMargin = dp(5);
            row.addView(tile, tp);
        }
        dd[0] = sheet(Lang.t("جديد"), box, true);
    }

    void newDoc(String[] t) {
        EditText e = styled(new EditText(this));
        boolean any = t[0].equals("file");
        e.setText(any ? "" : Lang.t("مستند جديد"));
        e.setHint(any ? Lang.t("الاسم مع الامتداد") : "");
        dlg().setTitle(Lang.t(t[1])).setView(e)
            .setPositiveButton(Lang.t("إنشاء"), (d, w) -> {
                String n = e.getText().toString().trim();
                if (n.isEmpty() || n.contains("/")) { toast(Lang.t("اسم غير صالح")); return; }
                String kind = t[2];
                if (any) { int i = n.lastIndexOf('.'); kind = i > 0 ? n.substring(i + 1).toLowerCase(Locale.ROOT) : ""; }
                else if (!n.toLowerCase(Locale.ROOT).endsWith("." + kind)) n += "." + kind;
                final String fk = kind, fn = n;
                final boolean rs = restricted(curDir);
                final File dir = curDir;
                final File[] made = {null};
                runBg(Lang.t("جارٍ التنفيذ…"), () -> {
                    try {
                        String base = fn, ex = "";
                        int i = fn.lastIndexOf('.');
                        if (i > 0) { base = fn.substring(0, i); ex = fn.substring(i); }
                        File t2 = new File(dir, fn); int k = 1;
                        while (rs ? (Sh.granted() && Sh.exists(this, t2)) : t2.exists()) t2 = new File(dir, base + " (" + (k++) + ")" + ex);
                        File tmp = rs ? new File(getExternalCacheDir() != null ? getExternalCacheDir() : getCacheDir(), "new_" + System.nanoTime() + ex) : t2;
                        if (fk.equals("docx") || fk.equals("xlsx") || fk.equals("pptx")) Office.write(fk, tmp);
                        else if (!tmp.createNewFile()) return;
                        if (rs) { boolean ok = Sh.granted() && Sh.copy(this, tmp, t2); tmp.delete(); if (!ok) return; }
                        made[0] = t2;
                    } catch (Exception ex) { made[0] = null; }
                }, () -> { if (made[0] != null) { showFiles(); toast(made[0].getName()); } else toast(Lang.t("تعذر الإنشاء")); });
            }).setNegativeButton(Lang.t("إلغاء"), null).show();
    }

    void newFolder() {
        EditText e = styled(new EditText(this));
        dlg().setTitle(Lang.t("مجلد جديد")).setView(e)
            .setPositiveButton(Lang.t("إنشاء"), (d, w) -> {
                String n = e.getText().toString().trim();
                if (n.isEmpty() || n.contains("/")) { toast(Lang.t("اسم غير صالح")); return; }
                File t = new File(curDir, n);
                if (restricted(curDir)) {
                    final boolean[] ok = {false};
                    runBg(Lang.t("جارٍ التنفيذ…"), () -> ok[0] = Sh.granted() && !Sh.exists(this, t) && Sh.mkdir(this, t), () -> { if (ok[0]) showFiles(); else toast(Lang.t("تعذر الإنشاء")); });
                    return;
                }
                if (t.exists() || !t.mkdirs()) toast(Lang.t("تعذر الإنشاء")); else showFiles();
            }).setNegativeButton(Lang.t("إلغاء"), null).show();
    }

    void share(List<File> files) {
        List<File> fs = new ArrayList<>();
        for (File f : files) if (f.isFile() && !restricted(f)) fs.add(f);
        if (fs.isEmpty()) { toast(Lang.t("المشاركة للملفات العادية فقط (لا مجلدات ولا Android/data)")); return; }
        Intent i;
        ArrayList<Uri> uris = new ArrayList<>();
        for (File f : fs) uris.add(ShareProvider.uriFor(f));
        if (uris.size() == 1) {
            i = new Intent(Intent.ACTION_SEND);
            i.putExtra(Intent.EXTRA_STREAM, uris.get(0));
            i.setType(ShareProvider.mimeOf(fs.get(0)));
        } else {
            i = new Intent(Intent.ACTION_SEND_MULTIPLE);
            i.putParcelableArrayListExtra(Intent.EXTRA_STREAM, uris);
            i.setType("*/*");
        }
        ClipData cd = ClipData.newUri(getContentResolver(), "files", uris.get(0));
        for (int k = 1; k < uris.size(); k++) cd.addItem(new ClipData.Item(uris.get(k)));
        i.setClipData(cd);
        i.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        startActivity(Intent.createChooser(i, Lang.t("مشاركة")));
    }

    /** Tapping an archive offers the built-in extractor first, with the system chooser as the second choice. */
    void openFile(File f) {
        if (Archives.isArchive(f) && !restricted(f)) {
            dlg().setTitle(f.getName()).setMessage(Lang.t("الحجم: ") + fmtL(f.length()))
                .setPositiveButton(Lang.t("فك الضغط"), (d, w) -> extractDialog(f))
                .setNeutralButton(Lang.t("فتح بتطبيق آخر"), (d, w) -> openExternal(f))
                .setNegativeButton(Lang.t("إلغاء"), null).show();
            return;
        }
        openExternal(f);
    }
    void openExternal(File f) {
        Uri u = ShareProvider.uriFor(f);
        Intent i = new Intent(Intent.ACTION_VIEW);
        i.setDataAndType(u, ShareProvider.mimeOf(f));
        i.setClipData(ClipData.newUri(getContentResolver(), "f", u));
        i.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        try { startActivity(i); } catch (Exception e) { toast(Lang.t("ما فيه تطبيق يفتح هذا الملف")); }
    }

    void installApk(File f) {
        if (Build.VERSION.SDK_INT >= 26 && !getPackageManager().canRequestPackageInstalls()) {
            toast(Lang.t("اسمح للتطبيق بتثبيت التطبيقات ثم ارجع"));
            startActivity(new Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES, Uri.parse("package:" + getPackageName())));
            return;
        }
        Uri u = ShareProvider.uriFor(f);
        Intent i = new Intent(Intent.ACTION_VIEW);
        i.setDataAndType(u, "application/vnd.android.package-archive");
        i.setClipData(ClipData.newUri(getContentResolver(), "apk", u));
        i.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        try { startActivity(i); } catch (Exception e) { toast(Lang.t("تعذر فتح المثبّت")); }
    }

    // ---------- analyzer + trash screens ----------
    int lastSel; // 0 cleanup, 1 dup, 2 analyzer, 3 trash

    void showAnalyzer() {
        lastSel = 2; trashMode = false;
        if (scanning) { toast(Lang.t("الفحص شغال، جرّب بعد لحظة")); onScanDone = this::showAnalyzer; return; }
        List<Item> big = new ArrayList<>(all);
        Collections.sort(big, (a, b) -> Long.compare(b.size, a.size));
        List<Row> rows = new ArrayList<>();
        List<Item> top = big.subList(0, Math.min(100, big.size()));
        addSection(rows, Lang.t("أكبر ") + top.size() + Lang.t(" ملف"), top, 1);
        selRows = rows; selTitle = Lang.t("محلل المساحة"); selGuard = false;
        sel.clear(); mode = 3;
        renderSelect(Lang.t("اضغط للتحديد، واضغط مطوّلاً لفتح الملف."));
    }

    void showTrash() {
        lastSel = 3;
        Map<String, String> m = trashMap();
        List<Row> rows = new ArrayList<>();
        long s = 0;
        Row h = new Row(); h.header = true; h.group = 1; rows.add(h);
        for (Map.Entry<String, String> e : m.entrySet()) {
            File tf = new File(trashDir(), e.getKey());
            if (!tf.exists()) continue;
            Item it = new Item(tf);
            if (it.dir) it.size = dirSize(tf);
            s += it.size;
            Row r = new Row(); r.item = it; r.group = 1; rows.add(r);
        }
        h.title = Lang.t("سلة المحذوفات • ") + (rows.size() - 1) + Lang.t(" عنصر • ") + fmt(s);
        trashMode = true;
        selRows = rows; selTitle = Lang.t("سلة المحذوفات"); selGuard = false;
        sel.clear(); mode = 3;
        renderSelect(rows.size() == 1 ? Lang.t("السلة فاضية") : Lang.t("اختر عناصر للاستعادة أو الحذف النهائي."));
    }
    boolean trashMode;
    static long dirSize(File d) {
        long s = 0; File[] fs = d.listFiles();
        if (fs != null) for (File f : fs) s += f.isDirectory() ? dirSize(f) : f.length();
        return s;
    }
    void restoreSelected() {
        Map<String, String> m = trashMap();
        int ok = 0;
        for (String p : new ArrayList<>(sel)) {
            File tf = new File(p);
            String orig = m.get(tf.getName());
            if (orig == null) continue;
            File of = new File(orig);
            File dir = of.getParentFile();
            dir.mkdirs();
            File dst = unique(dir, of.getName());
            if (tf.renameTo(dst)) { ok++; m.remove(tf.getName()); }
        }
        saveTrash(m);
        toast(Lang.t("تمت استعادة ") + ok);
        sel.clear(); startScan(); showTrash();
    }
    void purge(List<File> files) {
        final int[] pf = {0};
        AlertDialog.Builder pb = dlg().setTitle(Lang.t("حذف نهائي لـ ") + files.size() + Lang.t(" عنصر؟"))
            .setPositiveButton(Lang.t("حذف نهائي"), (d, w) -> runBg(Lang.t("جارٍ الحذف…"), () -> { for (File f : files) { if (!delRec(f) && f.exists()) pf[0]++; } Map<String, String> m = trashMap(); saveTrash(m); }, () -> { sel.clear(); if (pf[0] > 0) toast(Lang.t("فشل حذف ") + pf[0] + Lang.t(" عنصر، بقوا في السلة")); showTrash(); }))
            .setNegativeButton(Lang.t("إلغاء"), null);
        showWithSize(pb, Lang.t("ما تقدر ترجعها بعدها."), files);
    }

    // ---------- select lists: cleanup + duplicates ----------
    void showDuplicatesOrCleanupAgain() { switch (lastSel) { case 1: showDuplicates(); break; case 2: showAnalyzer(); break; case 3: showTrash(); break; case 4: showNewGroup(ngK, ngTop); break; default: showCleanup(); } }

    void showCleanup() {
        lastSel = 0; trashMode = false;
        if (scanning) { toast(Lang.t("الفحص شغال، جرّب بعد لحظة")); onScanDone = this::showCleanup; return; }
        if (all.isEmpty()) { toast(Lang.t("الفحص ما لقى ملفات، أعيد الفحص")); onScanDone = this::showCleanup; startScan(); return; }
        final List<Row>[] res = new List[1];
        runBg(Lang.t("جارٍ البحث عن اقتراحات…"), () -> res[0] = buildSuggestions(), () -> {
            List<Row> rows = res[0] == null ? new ArrayList<Row>() : res[0];
            selRows = rows; selTitle = Lang.t("اقتراحات التنظيف"); selGuard = false;
            sel.clear(); mode = 3;
            String hint = rows.isEmpty()
                ? Lang.t("ما لقيت شي زيادة بعد فحص ") + sugScanned + Lang.t(" ملف.") + (sugErr.isEmpty() ? "" : Lang.t(" أخطاء:") + sugErr)
                : Lang.t("كل شي يروح لسلة المحذوفات أولاً وتقدر ترجعه. ما يتحدد شي تلقائياً.");
            renderSelect(hint);
        });
    }

    static final Set<String> STD_DIRS = new HashSet<>(Arrays.asList("Alarms", "DCIM", "Documents", "Download", "Movies", "Music", "Notifications", "Pictures", "Podcasts", "Ringtones", "Audiobooks", "Recordings"));
    boolean junkDirName(String n) {
        String l = n.toLowerCase(Locale.ROOT);
        return l.equals(".thumbnails") || l.equals(".cache") || l.equals("cache") || l.equals(".tmp") || l.equals("tmp") || l.equals(".temp") || l.equals("temp") || l.equals("thumbnails") || l.equals("thumbs") || l.equals(".thumbs");
    }
    void walkJunk(File d, int depth, List<Item> empties, List<Item> tmpDirs) {
        File[] fs = d.listFiles();
        if (fs == null || depth > 6) return;
        int shownKids = 0;
        for (File f : fs) {
            shownKids++;
            if (!f.isDirectory()) continue;
            String n = f.getName();
            if (d.equals(root) && n.equals("Android")) continue;
            if (junkDirName(n)) { Item it = new Item(f); it.size = dirSize(f); if (it.size > 0 && tmpDirs.size() < 60) tmpDirs.add(it); else if (it.size == 0 && empties.size() < 200) empties.add(it); continue; }
            if (n.startsWith(".")) continue;
            File[] kids = f.listFiles();
            if (kids != null && kids.length == 0) {
                if (!(d.equals(root) && STD_DIRS.contains(n)) && empties.size() < 200) empties.add(new Item(f));
            } else walkJunk(f, depth + 1, empties, tmpDirs);
        }
    }
    void collectOld(File d, long cutoff, List<Item> out, int depth) {
        File[] fs = d.listFiles();
        if (fs == null || depth > 4) return;
        for (File f : fs) {
            if (f.isDirectory()) collectOld(f, cutoff, out, depth + 1);
            else if (f.lastModified() < cutoff && out.size() < 400) out.add(new Item(f));
        }
    }
    void step(String m) { runOnUiThread(() -> { if (busy != null) busy.setMessage(m); }); }
    String sugErr = "";
    int sugScanned;
    List<Row> buildSuggestions() {
        sugErr = "";
        final Set<String> seen = new HashSet<>();
        List<Row> rows = new ArrayList<>();
        long now = System.currentTimeMillis();
        sugScanned = all.size();
        List<Item> g1 = new ArrayList<>(), g2 = new ArrayList<>(), g3 = new ArrayList<>(), g4 = new ArrayList<>(), g5 = new ArrayList<>(),
            g6 = new ArrayList<>(), g7 = new ArrayList<>(), g8 = new ArrayList<>(), g9 = new ArrayList<>();
        final List<Item> snap = new ArrayList<>(all);
        try { // 1 system trash files
            step(Lang.t("ملفات سلة النظام…"));
            for (Item it : snap) { String n = it.f.getName(); if (n.startsWith(".trashed-") || n.startsWith(".pending-")) g1.add(it); }
        } catch (Throwable t) { sugErr += " 1:" + t; }
        try { // 2 recycler folders in the storage root
            step(Lang.t("مجلدات السلة…"));
            File[] rf = root.listFiles();
            if (rf != null) for (File f : rf) {
                String n = f.getName().toLowerCase(Locale.ROOT);
                if (f.isDirectory() && f.getName().startsWith(".") && (n.contains("trash") || n.contains("recycl")) && !f.equals(trashDir())) {
                    Item it = new Item(f); it.size = dirSize(f); if (it.size > 0) g2.add(it);
                }
            }
        } catch (Throwable t) { sugErr += " 2:" + t; }
        try { // 3 empty folders and 4 temp folders
            step(Lang.t("مجلدات فاضية ومؤقتة…"));
            List<Item> g4d = new ArrayList<>();
            walkJunk(root, 0, g3, g4d);
            g4.addAll(g4d);
            for (Item it : snap) { String e = ext(it.f); if (e.equals("tmp") || e.equals("temp") || e.equals("log") || e.equals("cache")) g4.add(it); }
        } catch (Throwable t) { sugErr += " 3:" + t; }
        try { // 5 leftover APKs of installed apps
            step(Lang.t("ملفات APK…"));
            PackageManager pm = getPackageManager();
            for (Item it : snap) {
                if (!ext(it.f).equals("apk")) continue;
                try {
                    PackageInfo pi = pm.getPackageArchiveInfo(it.f.getPath(), 0);
                    if (pi == null) continue;
                    pm.getPackageInfo(pi.packageName, 0);
                    g5.add(it);
                } catch (Exception e) { }
            }
        } catch (Throwable t) { sugErr += " 5:" + t; }
        try { // 6 duplicate downloads
            step(Lang.t("تنزيلات مكررة…"));
            java.util.regex.Pattern pat = java.util.regex.Pattern.compile("^(.*) \\((\\d+)\\)(\\.[^.]*)?$");
            for (Item it : snap) {
                java.util.regex.Matcher m = pat.matcher(it.f.getName());
                if (m.matches()) {
                    File orig = new File(it.f.getParentFile(), m.group(1) + (m.group(3) == null ? "" : m.group(3)));
                    if (orig.isFile() && orig.length() == it.size && it.size > 0) g6.add(it);
                }
            }
        } catch (Throwable t) { sugErr += " 6:" + t; }
        try { // 7 old messenger sent/status caches
            step(Lang.t("كاش واتساب…"));
            String[] apps = {"WhatsApp", "GBWhatsApp", "WhatsApp Business"};
            String[] pk = {"com.whatsapp", "com.gbwhatsapp", "com.whatsapp.w4b"};
            for (int ai = 0; ai < apps.length; ai++) {
                String[] bases = {apps[ai], "Android/media/" + pk[ai] + "/" + apps[ai]};
                for (String b : bases) {
                    File media = new File(root, b + "/Media");
                    File[] kinds = media.listFiles();
                    if (kinds != null) for (File k : kinds) {
                        File sent = new File(k, "Sent");
                        if (sent.isDirectory()) collectOld(sent, now - 60L * 86400000L, g7, 0);
                    }
                    File st = new File(media, ".Statuses");
                    if (st.isDirectory()) collectOld(st, now - 7L * 86400000L, g7, 0);
                }
            }
        } catch (Throwable t) { sugErr += " 7:" + t; }
        try { // 8 partial downloads
            for (Item it : snap) { String e = ext(it.f); if (e.equals("crdownload") || e.equals("part") || e.equals("partial") || e.equals("opdownload") || e.equals("download")) g8.add(it); }
        } catch (Throwable t) { sugErr += " 8:" + t; }
        try { // 9 huge files (review only): 1 GB+ any age, or 200 MB+ untouched for 90 days
            step(Lang.t("ملفات ضخمة…"));
            for (Item it : snap) {
                if (it.f.getName().startsWith(".")) continue;
                if (it.size >= 1024L * 1024 * 1024 || (it.size >= 200L * 1024 * 1024 && it.mtime < now - 90L * 86400000L)) g9.add(it);
            }
        } catch (Throwable t) { sugErr += " 9:" + t; }
        Comparator<Item> bySize = (x, y) -> Long.compare(y.size, x.size);
        String[] titles = {Lang.t("ملفات سلة النظام (.trashed)"), Lang.t("مجلدات سلة تطبيقات"), Lang.t("مجلدات فاضية"), Lang.t("ملفات ومجلدات مؤقتة"), Lang.t("ملفات APK لتطبيقات منصّبة"), Lang.t("تنزيلات مكررة"), Lang.t("كاش واتساب القديم"), Lang.t("تنزيلات ما اكتملت"), Lang.t("ملفات ضخمة (للمراجعة فقط، راجعها بنفسك)")};
        String[] why = {Lang.t("محذوفات مؤقتة من النظام، الأندرويد يمسحها لحاله بعد فترة."), Lang.t("بقايا سلة تطبيقات ثانية، غالباً ما تحتاجها."), Lang.t("ما فيها أي ملف."), Lang.t("كاش ومصغرات وسجلات تتولد من جديد."), Lang.t("التطبيق منصّب أصلاً، الملف زيادة."), Lang.t("نفس الملف تنزّل مرتين (نفس الاسم والحجم)."), Lang.t("المرسَل أكثر من 60 يوم والحالات أكثر من 7 أيام. الأصل عندك."), Lang.t("تنزيل انقطع نصه، ما يشتغل."), Lang.t("أكبر من 1 GB، أو أكبر من 200 MB وما تغيّر من 3 شهور.")};
        List<List<Item>> gs = Arrays.asList(g1, g2, g3, g4, g5, g6, g7, g8, g9);
        long safe = 0; int safeN = 0;
        List<Row> body = new ArrayList<>();
        for (int i = 0; i < gs.size(); i++) {
            List<Item> src = gs.get(i), l = new ArrayList<>();
            for (Item it : src) if (seen.add(it.f.getPath())) l.add(it);
            Collections.sort(l, bySize);
            if (l.isEmpty()) continue;
            if (i < 8) { for (Item it : l) safe += it.size; safeN += l.size(); }
            if (l.size() > 300) l = new ArrayList<>(l.subList(0, 300));
            addSection(body, titles[i] + "\n" + why[i], l, i + 1);
        }
        if (!body.isEmpty()) {
            Row h = new Row(); h.header = true; h.group = 0;
            h.title = Lang.t("ملخص: ") + safeN + Lang.t(" عنصر يمكن تنظيفه • ") + fmt(safe) + Lang.t("\n(بدون الملفات الضخمة. كل شي يروح لسلة المحذوفات أولاً)");
            rows.add(h);
            rows.addAll(body);
        }
        return rows;
    }
    void addSection(List<Row> rows, String title, List<Item> items, int g) {
        if (items.isEmpty()) return;
        long s = 0; for (Item i : items) s += i.size;
        Row h = new Row(); h.header = true; h.title = title + " • " + items.size() + " • " + fmt(s); h.group = g; rows.add(h);
        for (Item i : items) { Row r = new Row(); r.item = i; r.group = g; rows.add(r); }
    }

    void showDuplicates() {
        lastSel = 1; trashMode = false;
        if (scanning) { toast(Lang.t("الفحص شغال، جرّب بعد لحظة")); onScanDone = this::showDuplicates; return; }
        final List<Item> snapshot = new ArrayList<>(all);
        final List<Row> rows = new ArrayList<>();
        runBg(Lang.t("جارٍ البحث عن المكرر… قد ياخذ دقائق لو الملفات كبيرة"), () -> {
            Map<Long, List<Item>> bySize = new HashMap<>();
            for (Item it : snapshot) if (it.size >= 4096) {
                List<Item> l = bySize.get(it.size);
                if (l == null) { l = new ArrayList<>(); bySize.put(it.size, l); }
                l.add(it);
            }
            List<List<Item>> groups = new ArrayList<>();
            for (List<Item> l : bySize.values()) {
                if (l.size() < 2) continue;
                Map<String, List<Item>> byHash = new HashMap<>();
                for (Item it : l) {
                    String h = hash(it.f, true);
                    if (h == null) continue;
                    List<Item> g = byHash.get(h);
                    if (g == null) { g = new ArrayList<>(); byHash.put(h, g); }
                    g.add(it);
                }
                for (List<Item> g : byHash.values()) {
                    if (g.size() < 2) continue;
                    Map<String, List<Item>> full = new HashMap<>();
                    for (Item it : g) {
                        String h = hash(it.f, false);
                        if (h == null) continue;
                        List<Item> x = full.get(h);
                        if (x == null) { x = new ArrayList<>(); full.put(h, x); }
                        x.add(it);
                    }
                    for (List<Item> x : full.values()) if (x.size() > 1) groups.add(x);
                }
            }
            Collections.sort(groups, (a, b) -> Long.compare(b.get(0).size * (b.size() - 1), a.get(0).size * (a.size() - 1)));
            int gi = 0;
            for (List<Item> g : groups) {
                Collections.sort(g, (a, b) -> Long.compare(a.mtime, b.mtime));
                gi++;
                Row h = new Row(); h.header = true; h.group = gi;
                h.title = Lang.t("مجموعة ") + gi + " • " + g.size() + Lang.t(" نسخ • ") + fmt(g.get(0).size) + Lang.t(" للنسخة");
                rows.add(h);
                for (Item it : g) { Row r = new Row(); r.item = it; r.group = gi; rows.add(r); }
            }
        }, () -> {
            selRows = rows; selTitle = Lang.t("الملفات المكررة"); selGuard = true;
            sel.clear(); mode = 3;
            // preselect all but the oldest copy in each group
            Set<Integer> seen = new HashSet<>();
            for (Row r : rows) if (!r.header) { if (!seen.add(r.group)) sel.add(r.item.f.getPath()); }
            renderSelect(rows.isEmpty() ? Lang.t("ما لقيت ملفات مكررة 👌") : Lang.t("تم تحديد النسخ الأحدث، والنسخة الأقدم في كل مجموعة محفوظة. راجع قبل الحذف."));
        });
    }

    static String hash(File f, boolean partial) {
        try (InputStream in = new FileInputStream(f)) {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] b = new byte[64 * 1024]; int n;
            if (partial) { n = in.read(b); if (n > 0) md.update(b, 0, n); }
            else while ((n = in.read(b)) > 0) md.update(b, 0, n);
            StringBuilder sb = new StringBuilder();
            for (byte x : md.digest()) sb.append(String.format("%02x", x));
            return sb.toString();
        } catch (Exception e) { return null; }
    }

    TextView selSummary, selDeleteBtn;
    BaseAdapter selAdapter;

    void renderSelect(String hint) {
        LinearLayout page = col();
        LinearLayout tb = (LinearLayout) topBar(selTitle, true);
        TextView allB = label("", 13, Color.WHITE, true);
        allB.setPadding(dp(10), dp(6), dp(10), dp(6));
        allB.setOnClickListener(v -> { toggleRange(0, selRows.size()); });
        selAllBtn = allB;
        tb.addView(allB);
        page.addView(tb);
        TextView h = label(hint, 13, SUB, false);
        h.setPadding(dp(14), dp(10), dp(14), dp(6));
        page.addView(h);
        ListView lv = new ListView(this);
        lv.setDivider(null);
        selAdapter = new BaseAdapter() {
            public int getCount() { return selRows.size(); }
            public Object getItem(int i) { return selRows.get(i); }
            public long getItemId(int i) { return i; }
            public View getView(int i, View cv, ViewGroup p) {
                Row r = selRows.get(i);
                if (r.header) {
                    LinearLayout hr = rowL();
                    hr.setBackgroundColor(PLc);
                    hr.setPadding(dp(14), dp(10), dp(10), dp(6));
                    TextView t = label(r.title, 13, ACC, true);
                    hr.addView(t, new LinearLayout.LayoutParams(0, -2, 1));
                    int hi = i;
                    TextView chip = label(Lang.t("تحديد المجموعة"), 12, ACP, true);
                    chip.setPadding(dp(10), dp(4), dp(10), dp(4));
                    chip.setOnClickListener(v -> { int e2 = hi + 1; while (e2 < selRows.size() && !selRows.get(e2).header) e2++; toggleRange(hi + 1, e2); });
                    hr.addView(chip);
                    return hr;
                }
                boolean on = sel.contains(r.item.f.getPath());
                LinearLayout l = rowL();
                l.setPadding(dp(12), dp(8), dp(12), dp(8));
                l.setBackgroundColor(on ? ROWSEL : Color.TRANSPARENT);
                TextView ck = label(on ? "☑" : "☐", 22, on ? RED : SUB, false);
                ck.setPadding(0, 0, dp(10), 0);
                l.addView(ck);
                LinearLayout.LayoutParams tlp = new LinearLayout.LayoutParams(dp(52), dp(52));
                tlp.setMargins(dp(2), 0, dp(10), 0);
                l.addView(tile(r.item), tlp);
                LinearLayout c = col();
                String dn = r.item.f.getName();
                if (trashMode) { int u = dn.indexOf('_'); if (u > 0) dn = dn.substring(u + 1); }
                if (!trashMode) dn = shownName(r.item.f);
                TextView n = label(dn, 14, TXT, false);
                n.setSingleLine(true); n.setEllipsize(android.text.TextUtils.TruncateAt.MIDDLE);
                c.addView(n);
                String parent = r.item.f.getParent().replace(root.getPath(), "");
                TextView s = label(fmt(r.item.size) + " • " + date(r.item.mtime) + " • " + (parent.isEmpty() ? "/" : parent), 11, SUB, false);
                s.setSingleLine(true); s.setEllipsize(android.text.TextUtils.TruncateAt.START);
                c.addView(s);
                l.addView(c, new LinearLayout.LayoutParams(0, -2, 1));
                return l;
            }
        };
        lv.setAdapter(selAdapter);
        lv.setOnItemClickListener((p, v, i, id) -> {
            Row r = selRows.get(i);
            if (r.header) return;
            String path = r.item.f.getPath();
            if (lastSel == 4 && sel.isEmpty()) { if (ext(r.item.f).equals("apk")) installApk(r.item.f); else openFile(r.item.f); return; }
            if (sel.contains(path)) sel.remove(path);
            else {
                if (selGuard) {
                    int total = 0, chosen = 0;
                    for (Row x : selRows) if (!x.header && x.group == r.group) { total++; if (sel.contains(x.item.f.getPath())) chosen++; }
                    if (chosen + 1 >= total) { toast(Lang.t("لازم تترك نسخة وحدة على الأقل من كل مجموعة")); return; }
                }
                sel.add(path);
            }
            selAdapter.notifyDataSetChanged();
            updateSelBar();
        });
        lv.setOnItemLongClickListener((p, v, i, id) -> {
            Row r = selRows.get(i);
            if (r.header) return true;
            if (lastSel == 4) { String q = r.item.f.getPath(); if (sel.contains(q)) sel.remove(q); else sel.add(q); selAdapter.notifyDataSetChanged(); updateSelBar(); }
            else openFile(r.item.f);
            return true;
        });
        page.addView(lv, new LinearLayout.LayoutParams(-1, 0, 1));
        LinearLayout bottom = rowL();
        bottom.setBackgroundColor(PD);
        bottom.setPadding(dp(12), dp(8), dp(12), dp(8));
        selSummary = label("", 13, Color.WHITE, true);
        bottom.addView(selSummary, new LinearLayout.LayoutParams(0, -2, 1));
        if (trashMode) {
            TextView rs = button(Lang.t("استعادة"), P, Color.WHITE);
            rs.setOnClickListener(v -> { if (sel.isEmpty()) toast(Lang.t("ما حددت شي")); else restoreSelected(); });
            bottom.addView(rs);
            TextView em = button(Lang.t("حذف نهائي"), RED, Color.WHITE);
            em.setOnClickListener(v -> {
                List<File> l = new ArrayList<>();
                if (sel.isEmpty()) { for (Row r : selRows) if (!r.header) l.add(r.item.f); } else l = selFiles();
                if (l.isEmpty()) toast(Lang.t("السلة فاضية")); else purge(l);
            });
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-2, -2);
            lp.leftMargin = dp(8);
            bottom.addView(em, lp);
            selDeleteBtn = rs;
        } else {
        selDeleteBtn = button(Lang.t("حذف المحدد"), RED, Color.WHITE);
        selDeleteBtn.setOnClickListener(v -> {
            if (sel.isEmpty()) { toast(Lang.t("ما حددت شي")); return; }
            confirmDelete(selFiles());
        });
        bottom.addView(selDeleteBtn);
        }
        page.addView(bottom);
        setScreen(page);
        updateSelBar();
    }
    TextView selAllBtn;
    void toggleRange(int from, int to) {
        boolean all = true;
        for (int k = from; k < to; k++) { Row r = selRows.get(k); if (!r.header && !sel.contains(r.item.f.getPath())) { all = false; break; } }
        for (int k = from; k < to; k++) {
            Row r = selRows.get(k); if (r.header) continue;
            String q = r.item.f.getPath();
            if (all) sel.remove(q);
            else if (selGuard) {
                int total = 0, chosen = 0;
                for (Row x : selRows) if (!x.header && x.group == r.group) { total++; if (sel.contains(x.item.f.getPath())) chosen++; }
                if (chosen + 1 < total) sel.add(q);
            } else sel.add(q);
        }
        selAdapter.notifyDataSetChanged(); updateSelBar();
    }
    void updateSelBar() {
        if (selAllBtn != null) { boolean all = !selRows.isEmpty(); int cnt = 0; for (Row r : selRows) if (!r.header) { cnt++; if (!sel.contains(r.item.f.getPath())) all = false; } selAllBtn.setText(all && cnt > 0 ? Lang.t("إلغاء التحديد") : Lang.t("تحديد الكل")); }
        long s = 0;
        for (Row r : selRows) if (!r.header && sel.contains(r.item.f.getPath())) s += r.item.size;
        selSummary.setText(sel.isEmpty() ? (trashMode ? Lang.t("حدد أو احذف الكل") : Lang.t("لا شي محدد")) : sel.size() + Lang.t(" ملف • ") + fmt(s));
        selDeleteBtn.setAlpha(sel.isEmpty() && !trashMode ? 0.4f : 1f);
    }
}
