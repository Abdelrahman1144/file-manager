package com.abdelrahman.filemanager;

import android.content.Context;
import android.content.pm.PackageInfo;
import android.graphics.*;
import android.graphics.pdf.PdfRenderer;
import android.media.MediaMetadataRetriever;
import android.media.ThumbnailUtils;
import android.os.ParcelFileDescriptor;
import android.provider.MediaStore;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

/** Content thumbnails and short summaries. Everything is local and computed lazily by the caller. */
class Thumbs {
    static boolean has(String e) {
        return " jpg jpeg png gif webp bmp heic mp4 mkv avi mov 3gp webm m4v ts mp3 m4a wav ogg flac aac opus amr apk pdf docx xlsx pptx txt md log csv json xml ini ".contains(" " + e + " ");
    }

    static Bitmap make(Context c, File f, String e, int px) {
        try {
            switch (e) {
                case "jpg": case "jpeg": case "png": case "gif": case "webp": case "bmp": case "heic": return image(c, f, px);
                case "mp4": case "mkv": case "avi": case "mov": case "3gp": case "webm": case "m4v": case "ts": return video(f, px);
                case "mp3": case "m4a": case "wav": case "ogg": case "flac": case "aac": case "opus": case "amr": return audio(f, px);
                case "apk": return apk(c, f, px);
                case "pdf": return pdf(f, px);
                case "docx": return docx(f, px);
                case "xlsx": return xlsx(f, px);
                case "pptx": return pptx(f, px);
                case "txt": case "md": case "log": case "csv": case "json": case "xml": case "ini": return text(f, px);
            }
        } catch (Throwable t) { }
        return null;
    }

    // ----- media -----
    static Bitmap image(Context c, File f, int px) {
        BitmapFactory.Options o = new BitmapFactory.Options();
        o.inJustDecodeBounds = true;
        BitmapFactory.decodeFile(f.getPath(), o);
        int ss = 1;
        while (o.outWidth / (ss * 2) >= px && o.outHeight / (ss * 2) >= px) ss *= 2;
        o = new BitmapFactory.Options(); o.inSampleSize = ss;
        Bitmap b = BitmapFactory.decodeFile(f.getPath(), o);
        if (b == null) return null;
        Bitmap sq = ThumbnailUtils.extractThumbnail(b, px, px);
        if (sq != b) b.recycle();
        Bitmap out = sq.copy(Bitmap.Config.ARGB_8888, true);
        Canvas cv = new Canvas(out);
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        float s = px * 0.07f;
        p.setColor(0xAA000000);
        cv.drawRoundRect(px * 0.05f, px * 0.05f, px * 0.05f + s * 2.8f, px * 0.05f + s * 2.2f, s * 0.5f, s * 0.5f, p);
        Icons.drawGlyph(cv, "image", px * 0.05f + s * 1.4f, px * 0.05f + s * 1.1f, s * 0.8f, 0xFFFFFFFF);
        return out;
    }

    static String dur(long ms) {
        long s = ms / 1000, h = s / 3600, m = (s % 3600) / 60;
        s %= 60;
        return h > 0 ? String.format(Locale.US, "%d:%02d:%02d", h, m, s) : String.format(Locale.US, "%d:%02d", m, s);
    }

    static Bitmap video(File f, int px) {
        Bitmap b = ThumbnailUtils.createVideoThumbnail(f.getPath(), MediaStore.Images.Thumbnails.MINI_KIND);
        long d = 0;
        MediaMetadataRetriever r = new MediaMetadataRetriever();
        try {
            r.setDataSource(f.getPath());
            String ds = r.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION);
            if (ds != null) d = Long.parseLong(ds);
            if (b == null) b = r.getFrameAtTime(1000000);
        } catch (Throwable t) { } finally { try { r.release(); } catch (Throwable t) { } }
        if (b == null) return null;
        Bitmap out = ThumbnailUtils.extractThumbnail(b, px, px).copy(Bitmap.Config.ARGB_8888, true);
        Canvas cv = new Canvas(out);
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        float h = px * 0.2f;
        p.setColor(0xAA000000);
        cv.drawRect(0, px - h, px, px, p);
        p.setColor(Color.WHITE);
        Path tri = new Path();
        float tx = px * 0.06f, ty = px - h / 2;
        tri.moveTo(tx, ty - h * 0.28f); tri.lineTo(tx + h * 0.45f, ty); tri.lineTo(tx, ty + h * 0.28f); tri.close();
        cv.drawPath(tri, p);
        if (d > 0) {
            p.setTextSize(h * 0.6f); p.setTextAlign(Paint.Align.RIGHT); p.setTypeface(Typeface.DEFAULT_BOLD);
            cv.drawText(dur(d), px - px * 0.05f, px - h * 0.27f, p);
        }
        return out;
    }

    static Bitmap audio(File f, int px) {
        MediaMetadataRetriever r = new MediaMetadataRetriever();
        try {
            r.setDataSource(f.getPath());
            byte[] pic = r.getEmbeddedPicture();
            if (pic == null) return null;
            BitmapFactory.Options o = new BitmapFactory.Options();
            o.inJustDecodeBounds = true;
            BitmapFactory.decodeByteArray(pic, 0, pic.length, o);
            int ss = 1;
            while (o.outWidth / (ss * 2) >= px && o.outHeight / (ss * 2) >= px) ss *= 2;
            o = new BitmapFactory.Options(); o.inSampleSize = ss;
            Bitmap b = BitmapFactory.decodeByteArray(pic, 0, pic.length, o);
            if (b == null) return null;
            Bitmap out = ThumbnailUtils.extractThumbnail(b, px, px).copy(Bitmap.Config.ARGB_8888, true);
            Canvas cv = new Canvas(out);
            Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
            float s = px * 0.07f;
            p.setColor(0xAA000000);
            cv.drawRoundRect(px * 0.05f, px * 0.05f, px * 0.05f + s * 2.4f, px * 0.05f + s * 2.4f, s * 0.5f, s * 0.5f, p);
            Icons.drawGlyph(cv, "music", px * 0.05f + s * 1.2f, px * 0.05f + s * 1.2f, s * 0.8f, 0xFFFFFFFF);
            return out;
        } catch (Throwable t) { return null; } finally { try { r.release(); } catch (Throwable t) { } }
    }

    static Bitmap apk(Context c, File f, int px) {
        PackageInfo pi = c.getPackageManager().getPackageArchiveInfo(f.getPath(), 0);
        if (pi == null || pi.applicationInfo == null) return null;
        pi.applicationInfo.sourceDir = f.getPath(); pi.applicationInfo.publicSourceDir = f.getPath();
        android.graphics.drawable.Drawable d = pi.applicationInfo.loadIcon(c.getPackageManager());
        Bitmap bm = Bitmap.createBitmap(px, px, Bitmap.Config.ARGB_8888);
        Canvas cv = new Canvas(bm);
        int pad = (int) (px * 0.06f);
        d.setBounds(pad, pad, px - pad, px - pad); d.draw(cv);
        Paint bp = new Paint(Paint.ANTI_ALIAS_FLAG);
        float bw = px * 0.46f, bh = px * 0.2f, bx = px - bw - px * 0.02f, by = px - bh - px * 0.02f;
        bp.setColor(0xFF22C55E);
        cv.drawRoundRect(bx, by, bx + bw, by + bh, bh * 0.4f, bh * 0.4f, bp);
        bp.setColor(Color.WHITE); bp.setTextAlign(Paint.Align.CENTER); bp.setTypeface(Typeface.DEFAULT_BOLD); bp.setTextSize(bh * 0.62f);
        cv.drawText("APK", bx + bw / 2, by + bh * 0.72f, bp);
        return bm;
    }

    // ----- documents -----
    static Bitmap pdf(File f, int px) throws IOException {
        ParcelFileDescriptor fd = ParcelFileDescriptor.open(f, ParcelFileDescriptor.MODE_READ_ONLY);
        PdfRenderer r = null;
        try {
            r = new PdfRenderer(fd);
            if (r.getPageCount() == 0) return null;
            PdfRenderer.Page pg = r.openPage(0);
            try {
                float sc = Math.min((float) px / pg.getWidth(), (float) px / pg.getHeight());
                int w = Math.max(1, (int) (pg.getWidth() * sc)), h = Math.max(1, (int) (pg.getHeight() * sc));
                Bitmap page = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
                page.eraseColor(Color.WHITE);
                pg.render(page, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY);
                Bitmap out = Bitmap.createBitmap(px, px, Bitmap.Config.ARGB_8888);
                Canvas cv = new Canvas(out);
                Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
                float l = (px - w) / 2f, t = (px - h) / 2f;
                p.setColor(0x33000000);
                cv.drawRect(l + 2, t + 2, l + w + 2, t + h + 2, p);
                cv.drawBitmap(page, l, t, null);
                p.setColor(0xFFEF6B6B);
                float bw = px * 0.28f, bh = px * 0.14f;
                cv.drawRoundRect(l + w - bw - 2, t + h - bh - 2, l + w - 2, t + h - 2, 4, 4, p);
                p.setColor(Color.WHITE); p.setTextAlign(Paint.Align.CENTER); p.setTypeface(Typeface.DEFAULT_BOLD); p.setTextSize(bh * 0.6f);
                cv.drawText("PDF", l + w - bw / 2 - 2, t + h - bh * 0.28f - 2, p);
                page.recycle();
                return out;
            } finally { pg.close(); }
        } finally { try { if (r != null) r.close(); } catch (Throwable t) { } try { fd.close(); } catch (Throwable t) { } }
    }

    static String unxml(String s) {
        return s.replace("&amp;", "&").replace("&lt;", "<").replace("&gt;", ">").replace("&quot;", "\"").replace("&apos;", "'");
    }
    static String zipText(File f, String entry, int max) throws IOException {
        try (ZipFile z = new ZipFile(f)) {
            ZipEntry e = z.getEntry(entry);
            if (e == null) return null;
            try (InputStream in = z.getInputStream(e)) {
                byte[] b = new byte[max]; int n = 0, k;
                while (n < max && (k = in.read(b, n, max - n)) > 0) n += k;
                return new String(b, 0, n, StandardCharsets.UTF_8);
            }
        }
    }
    static List<String> findAll(String xml, String regex, int maxItems) {
        List<String> out = new ArrayList<>();
        Matcher m = Pattern.compile(regex, Pattern.DOTALL).matcher(xml);
        while (m.find() && out.size() < maxItems) { String s = unxml(m.group(1)).trim(); if (!s.isEmpty()) out.add(s); }
        return out;
    }

    static List<String> docxLines(File f, int n) throws IOException {
        String xml = zipText(f, "word/document.xml", 300000);
        if (xml == null) return null;
        List<String> lines = new ArrayList<>();
        for (String para : xml.split("</w:p>")) {
            List<String> ts = findAll(para, "<w:t[^>]*>([^<]*)</w:t>", 50);
            if (ts.isEmpty()) continue;
            StringBuilder sb = new StringBuilder();
            for (String t : ts) sb.append(t);
            lines.add(sb.toString());
            if (lines.size() >= n) break;
        }
        return lines;
    }

    static Bitmap paper(int px, int accent, List<String> lines, boolean rtlHint) {
        Bitmap out = Bitmap.createBitmap(px, px, Bitmap.Config.ARGB_8888);
        Canvas cv = new Canvas(out);
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        float w = px * 0.78f, h = px * 0.98f, l = (px - w) / 2f, t = (px - h) / 2f;
        p.setColor(0x33000000); cv.drawRect(l + 2, t + 2, l + w + 2, t + h + 2, p);
        p.setColor(Color.WHITE); cv.drawRect(l, t, l + w, t + h, p);
        p.setColor(accent); cv.drawRect(l, t, l + w, t + px * 0.05f, p);
        p.setColor(0xFF333333); p.setTextSize(px * 0.062f);
        float y = t + px * 0.15f, lh = px * 0.085f, mx = px * 0.04f;
        for (String s : lines) {
            if (y > t + h - lh * 0.5f) break;
            int cnt = p.breakText(s, true, w - 2 * mx, null);
            cv.drawText(s, 0, Math.max(1, cnt), l + mx, y, p);
            y += lh;
        }
        return out;
    }

    static Bitmap docx(File f, int px) throws IOException {
        List<String> ls = docxLines(f, 14);
        if (ls == null) return null;
        return paper(px, 0xFF2B579A, ls, false);
    }

    static Bitmap text(File f, int px) throws IOException {
        List<String> lines = firstLines(f, 12, 2048);
        if (lines == null) return null;
        return paper(px, 0xFFE5C158, lines, false);
    }
    static List<String> firstLines(File f, int n, int maxBytes) throws IOException {
        byte[] b = new byte[maxBytes]; int len;
        try (InputStream in = new FileInputStream(f)) { len = Math.max(0, in.read(b)); }
        for (int i = 0; i < Math.min(len, 512); i++) if (b[i] == 0) return null; // binary
        String s = new String(b, 0, len, StandardCharsets.UTF_8);
        List<String> out = new ArrayList<>();
        for (String l : s.split("\r?\n")) { if (!l.trim().isEmpty()) out.add(l.trim()); if (out.size() >= n) break; }
        return out;
    }

    static Bitmap xlsx(File f, int px) throws IOException {
        String xml = zipText(f, "xl/sharedStrings.xml", 200000);
        if (xml == null) return null;
        List<String> cells = findAll(xml, "<t[^>]*>([^<]*)</t>", 15);
        Bitmap out = Bitmap.createBitmap(px, px, Bitmap.Config.ARGB_8888);
        Canvas cv = new Canvas(out);
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        float w = px * 0.94f, h = px * 0.86f, l = (px - w) / 2f, t = (px - h) / 2f;
        p.setColor(0x33000000); cv.drawRect(l + 2, t + 2, l + w + 2, t + h + 2, p);
        p.setColor(Color.WHITE); cv.drawRect(l, t, l + w, t + h, p);
        p.setColor(0xFF107C41); cv.drawRect(l, t, l + w, t + px * 0.1f, p);
        int cols = 3, rows = 5;
        float cw = w / cols, rh = (h - px * 0.1f) / rows;
        p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(1); p.setColor(0xFFC9D3CC);
        for (int r = 0; r < rows; r++) for (int c = 0; c < cols; c++)
            cv.drawRect(l + c * cw, t + px * 0.1f + r * rh, l + (c + 1) * cw, t + px * 0.1f + (r + 1) * rh, p);
        p.setStyle(Paint.Style.FILL); p.setColor(0xFF222222); p.setTextSize(px * 0.07f);
        for (int i = 0; i < cells.size() && i < cols * rows; i++) {
            int r = i / cols, c = i % cols;
            String s = cells.get(i);
            int cnt = p.breakText(s, true, cw - 6, null);
            cv.drawText(s, 0, Math.max(1, cnt), l + c * cw + 3, t + px * 0.1f + r * rh + rh * 0.68f, p);
        }
        return out;
    }

    static Bitmap pptx(File f, int px) throws IOException {
        String xml = zipText(f, "ppt/slides/slide1.xml", 200000);
        if (xml == null) return null;
        List<String> ts = findAll(xml, "<a:t>([^<]*)</a:t>", 8);
        Bitmap out = Bitmap.createBitmap(px, px, Bitmap.Config.ARGB_8888);
        Canvas cv = new Canvas(out);
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        float w = px * 0.96f, h = px * 0.62f, l = (px - w) / 2f, t = (px - h) / 2f;
        p.setColor(0x33000000); cv.drawRect(l + 2, t + 2, l + w + 2, t + h + 2, p);
        p.setColor(Color.WHITE); cv.drawRect(l, t, l + w, t + h, p);
        p.setColor(0xFFD24726); cv.drawRect(l, t, l + px * 0.03f, t + h, p);
        float y = t + h * 0.28f;
        for (int i = 0; i < ts.size(); i++) {
            p.setColor(i == 0 ? 0xFF222222 : 0xFF555555);
            p.setTypeface(i == 0 ? Typeface.DEFAULT_BOLD : Typeface.DEFAULT);
            p.setTextSize(i == 0 ? px * 0.085f : px * 0.06f);
            String s = ts.get(i);
            int cnt = p.breakText(s, true, w - px * 0.1f, null);
            cv.drawText(s, 0, Math.max(1, cnt), l + px * 0.06f, y, p);
            y += i == 0 ? px * 0.11f : px * 0.08f;
            if (y > t + h - 4) break;
        }
        return out;
    }

    // ----- info summary -----
    static String info(Context c, File f, long size, long mtime, String typeName) {
        StringBuilder sb = new StringBuilder();
        String e = Main2.ext(f);
        sb.append(Lang.t("الاسم: ")).append(f.getName()).append("\n");
        sb.append(Lang.t("النوع: ")).append(typeName).append("\n");
        sb.append(Lang.t("الحجم: ")).append(Main2.fmt(size)).append(" (").append(size).append(Lang.t(" بايت)\n"));
        sb.append(Lang.t("التاريخ: ")).append(new Date(mtime)).append("\n");
        sb.append(Lang.t("المسار: ")).append(f.getParent()).append("\n");
        try {
            if (e.equals("pdf")) {
                ParcelFileDescriptor fd = ParcelFileDescriptor.open(f, ParcelFileDescriptor.MODE_READ_ONLY);
                try { PdfRenderer r = new PdfRenderer(fd); sb.append(Lang.t("الصفحات: ")).append(r.getPageCount()).append("\n"); r.close(); } finally { fd.close(); }
            } else if (" jpg jpeg png gif webp bmp heic ".contains(" " + e + " ")) {
                BitmapFactory.Options o = new BitmapFactory.Options(); o.inJustDecodeBounds = true;
                BitmapFactory.decodeFile(f.getPath(), o);
                if (o.outWidth > 0) sb.append(Lang.t("الأبعاد: ")).append(o.outWidth).append(" × ").append(o.outHeight).append("\n");
            } else if (" mp4 mkv avi mov 3gp webm m4v ts mp3 m4a wav ogg flac aac opus amr ".contains(" " + e + " ")) {
                MediaMetadataRetriever r = new MediaMetadataRetriever();
                try {
                    r.setDataSource(f.getPath());
                    String d = r.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION);
                    if (d != null) sb.append(Lang.t("المدة: ")).append(dur(Long.parseLong(d))).append("\n");
                    String w = r.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_WIDTH), h = r.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_HEIGHT);
                    if (w != null && h != null) sb.append(Lang.t("الدقة: ")).append(w).append(" × ").append(h).append("\n");
                    String ti = r.extractMetadata(MediaMetadataRetriever.METADATA_KEY_TITLE), ar = r.extractMetadata(MediaMetadataRetriever.METADATA_KEY_ARTIST);
                    if (ti != null) sb.append(Lang.t("العنوان: ")).append(ti).append("\n");
                    if (ar != null) sb.append(Lang.t("الفنان: ")).append(ar).append("\n");
                } finally { try { r.release(); } catch (Throwable t) { } }
            } else if (e.equals("apk")) {
                PackageInfo pi = c.getPackageManager().getPackageArchiveInfo(f.getPath(), 0);
                if (pi != null) {
                    pi.applicationInfo.sourceDir = f.getPath(); pi.applicationInfo.publicSourceDir = f.getPath();
                    sb.append(Lang.t("التطبيق: ")).append(pi.applicationInfo.loadLabel(c.getPackageManager())).append("\n");
                    sb.append(Lang.t("الحزمة: ")).append(pi.packageName).append(Lang.t("\nالإصدار: ")).append(pi.versionName).append("\n");
                }
            } else if (e.equals("docx")) {
                List<String> l = docxLines(f, 5);
                if (l != null && !l.isEmpty()) { sb.append(Lang.t("\nأول الأسطر:\n")); for (String s : l) sb.append(cut(s)).append("\n"); }
            } else if (e.equals("xlsx")) {
                String xml = zipText(f, "xl/sharedStrings.xml", 100000);
                if (xml != null) { List<String> l = findAll(xml, "<t[^>]*>([^<]*)</t>", 8); if (!l.isEmpty()) { sb.append(Lang.t("\nأول الخلايا:\n")); for (String s : l) sb.append(cut(s)).append("\n"); } }
            } else if (e.equals("pptx")) {
                String xml = zipText(f, "ppt/slides/slide1.xml", 100000);
                if (xml != null) { List<String> l = findAll(xml, "<a:t>([^<]*)</a:t>", 5); if (!l.isEmpty()) { sb.append(Lang.t("\nالشريحة 1:\n")); for (String s : l) sb.append(cut(s)).append("\n"); } }
            } else if (" txt md log csv json xml ini ".contains(" " + e + " ")) {
                List<String> l = firstLines(f, 6, 4096);
                if (l != null && !l.isEmpty()) { sb.append(Lang.t("\nأول الأسطر:\n")); for (String s : l) sb.append(cut(s)).append("\n"); }
            }
        } catch (Throwable t) { sb.append(Lang.t("(تعذر قراءة التفاصيل)\n")); }
        return sb.toString();
    }
    static String cut(String s) { return s.length() > 120 ? s.substring(0, 120) + "…" : s; }

    // ---------- details sheet ----------
    static String when(long ms) {
        if (ms <= 0) return Lang.t("غير معروف");
        return new java.text.SimpleDateFormat("yyyy/MM/dd  HH:mm", Locale.US).format(new Date(ms));
    }

    static String created(File f) {
        if (android.os.Build.VERSION.SDK_INT < 26) return null;
        try {
            java.nio.file.attribute.BasicFileAttributes a = java.nio.file.Files.readAttributes(
                    f.toPath(), java.nio.file.attribute.BasicFileAttributes.class);
            long t = a.creationTime().toMillis();
            return t > 0 ? when(t) : null;
        } catch (Throwable t) { return null; }
    }

    /** {items, bytes, truncated} with a hard cap so a huge tree cannot hang the sheet. */
    static long[] dirStats(File d) {
        long n = 0, b = 0, t0 = System.currentTimeMillis();
        boolean cut = false;
        ArrayDeque<File> q = new ArrayDeque<>();
        q.add(d);
        while (!q.isEmpty()) {
            File cur = q.poll();
            File[] fs = cur.listFiles();
            if (fs != null) for (File x : fs) {
                if (x.isDirectory()) q.add(x);
                else { n++; b += x.length(); }
                if (n >= 20000) { cut = true; break; }
            }
            if (cut || System.currentTimeMillis() - t0 > 1500) break;
        }
        return new long[]{n, b, cut ? 1 : 0};
    }

    static String sha256(File f) {
        InputStream in = null;
        try {
            java.security.MessageDigest md = java.security.MessageDigest.getInstance("SHA-256");
            in = new BufferedInputStream(new FileInputStream(f), 1 << 16);
            byte[] buf = new byte[1 << 16];
            int r;
            while ((r = in.read(buf)) > 0) md.update(buf, 0, r);
            StringBuilder sb = new StringBuilder();
            for (byte x : md.digest()) sb.append(String.format(Locale.US, "%02x", x));
            return sb.toString();
        } catch (Throwable t) { return null; }
        finally { try { if (in != null) in.close(); } catch (Throwable t) { } }
    }

    /** When Android indexed the file (close to when it was downloaded) and which app put it there. */
    static void sourceRows(Context c, File f, List<String[]> rows) {
        long added = 0;
        String owner = null, ref = null;
        android.database.Cursor cu = null;
        try {
            List<String> proj = new ArrayList<>();
            proj.add(MediaStore.MediaColumns._ID);
            proj.add(MediaStore.MediaColumns.DATE_ADDED);
            if (android.os.Build.VERSION.SDK_INT >= 29) proj.add("owner_package_name");
            if (android.os.Build.VERSION.SDK_INT >= 30) proj.add("referer_uri");
            cu = c.getContentResolver().query(MediaStore.Files.getContentUri("external"),
                    proj.toArray(new String[0]), MediaStore.MediaColumns.DATA + "=?",
                    new String[]{f.getPath()}, null);
            if (cu != null && cu.moveToFirst()) {
                int ia = cu.getColumnIndex(MediaStore.MediaColumns.DATE_ADDED);
                if (ia >= 0 && !cu.isNull(ia)) added = cu.getLong(ia) * 1000L;
                int io = cu.getColumnIndex("owner_package_name");
                if (io >= 0 && !cu.isNull(io)) owner = cu.getString(io);
                int ir = cu.getColumnIndex("referer_uri");
                if (ir >= 0 && !cu.isNull(ir)) ref = cu.getString(ir);
            }
        } catch (Throwable t) { }
        finally { if (cu != null) try { cu.close(); } catch (Throwable t) { } }

        if (added > 0) rows.add(new String[]{Lang.t("نزل / اتضاف للمكتبة"), when(added)});
        if (owner != null && !owner.isEmpty()) {
            String label = owner;
            try {
                android.content.pm.ApplicationInfo ai = c.getPackageManager().getApplicationInfo(owner, 0);
                label = c.getPackageManager().getApplicationLabel(ai) + "  (" + owner + ")";
            } catch (Throwable t) { }
            rows.add(new String[]{Lang.t("المصدر (التطبيق)"), label});
        }
        if (ref != null && !ref.isEmpty()) rows.add(new String[]{Lang.t("رابط المصدر"), ref});
        if (added == 0 && (owner == null || owner.isEmpty()))
            rows.add(new String[]{Lang.t("المصدر"), Lang.t("أندرويد مش مسجّل مصدر للملف ده، فمفيش تطبيق أو رابط معروف")});
    }

    static void extraRows(Context c, File f, String e, List<String[]> rows) {
        try {
            if (e.equals("pdf")) {
                ParcelFileDescriptor fd = ParcelFileDescriptor.open(f, ParcelFileDescriptor.MODE_READ_ONLY);
                try { PdfRenderer r = new PdfRenderer(fd); rows.add(new String[]{Lang.t("الصفحات"), String.valueOf(r.getPageCount())}); r.close(); } finally { fd.close(); }
            } else if (" jpg jpeg png gif webp bmp heic ".contains(" " + e + " ")) {
                BitmapFactory.Options o = new BitmapFactory.Options(); o.inJustDecodeBounds = true;
                BitmapFactory.decodeFile(f.getPath(), o);
                if (o.outWidth > 0) rows.add(new String[]{Lang.t("الأبعاد"), o.outWidth + " × " + o.outHeight});
            } else if (" mp4 mkv avi mov 3gp webm m4v ts mp3 m4a wav ogg flac aac opus amr ".contains(" " + e + " ")) {
                MediaMetadataRetriever r = new MediaMetadataRetriever();
                try {
                    r.setDataSource(f.getPath());
                    String d = r.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION);
                    if (d != null) rows.add(new String[]{Lang.t("المدة"), dur(Long.parseLong(d))});
                    String w = r.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_WIDTH), h = r.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_HEIGHT);
                    if (w != null && h != null) rows.add(new String[]{Lang.t("الدقة"), w + " × " + h});
                    String ti = r.extractMetadata(MediaMetadataRetriever.METADATA_KEY_TITLE), ar = r.extractMetadata(MediaMetadataRetriever.METADATA_KEY_ARTIST);
                    if (ti != null && !ti.isEmpty()) rows.add(new String[]{Lang.t("العنوان"), ti});
                    if (ar != null && !ar.isEmpty()) rows.add(new String[]{Lang.t("الفنان"), ar});
                } finally { try { r.release(); } catch (Throwable t) { } }
            } else if (e.equals("apk")) {
                PackageInfo pi = c.getPackageManager().getPackageArchiveInfo(f.getPath(), 0);
                if (pi != null) {
                    pi.applicationInfo.sourceDir = f.getPath(); pi.applicationInfo.publicSourceDir = f.getPath();
                    rows.add(new String[]{Lang.t("التطبيق"), String.valueOf(pi.applicationInfo.loadLabel(c.getPackageManager()))});
                    rows.add(new String[]{Lang.t("الحزمة"), pi.packageName});
                    rows.add(new String[]{Lang.t("إصدار التطبيق"), String.valueOf(pi.versionName)});
                }
            }
        } catch (Throwable t) { }
    }

    /**
     * Label/value rows for the details sheet. Works for every file type; the type extras and the
     * MediaStore source are best effort and are simply left out when Android does not know them.
     */
    static List<String[]> details(Context c, File f, String typeName, boolean isDir, long size, long mtime, boolean shell) {
        List<String[]> rows = new ArrayList<>();
        String e = Main2.ext(f);
        rows.add(new String[]{Lang.t("الاسم"), f.getName()});
        rows.add(new String[]{Lang.t("النوع"), typeName});
        if (isDir) {
            long[] st = dirStats(f);
            rows.add(new String[]{Lang.t("الحجم الكلي"), MainActivity.fmtL(st[1]) + "  ·  " + st[1] + Lang.t(" بايت")});
            rows.add(new String[]{Lang.t("عدد العناصر"), st[0] + (st[2] == 1 ? Lang.t("  (العدّ وقف عند 20 ألف)") : "")});
        } else {
            rows.add(new String[]{Lang.t("الحجم"), MainActivity.fmtL(size) + "  ·  " + size + Lang.t(" بايت")});
        }
        rows.add(new String[]{Lang.t("آخر تعديل"), when(mtime)});
        if (!shell) {
            String cr = created(f);
            if (cr != null) rows.add(new String[]{Lang.t("تاريخ الإنشاء"), cr});
            if (!isDir) sourceRows(c, f, rows);
        }
        rows.add(new String[]{Lang.t("المسار"), f.getPath()});
        if (shell) rows.add(new String[]{Lang.t("ملاحظة"), Lang.t("الملف جوه مجلد محمي، فالمعلومات مقروءة من قايمة Shizuku")});
        if (!isDir && !shell) extraRows(c, f, e, rows);
        if (!isDir && !shell && size > 0 && size <= 256L * 1024 * 1024) {
            String h = sha256(f);
            if (h != null) rows.add(new String[]{Lang.t("بصمة SHA-256"), h});
        }
        return rows;
    }

    // ----- Shizuku-only files: bytes come through a ParcelFileDescriptor opened by the shell service -----
    static Bitmap makeShell(android.app.Activity a, File f, String e, int px, long size) {
        try {
            switch (e) {
                case "jpg": case "jpeg": case "png": case "gif": case "webp": case "bmp": case "heic": return shellImage(a, f, px);
                case "mp4": case "mkv": case "avi": case "mov": case "3gp": case "webm": case "m4v": case "ts": return shellVideo(a, f, px);
                case "mp3": case "m4a": case "wav": case "ogg": case "flac": case "aac": case "opus": case "amr": return shellAudio(a, f, px);
                case "pdf": return shellPdf(a, f, px);
                default: {
                    long cap = e.equals("apk") ? 60L << 20 : 20L << 20;
                    if (size > cap) return null;
                    File tmp = new File(a.getCacheDir(), "sh_" + System.nanoTime() + "." + e);
                    try (ParcelFileDescriptor pfd = Sh.open(a, f)) {
                        if (pfd == null) return null;
                        try (InputStream in = new ParcelFileDescriptor.AutoCloseInputStream(pfd); OutputStream out = new FileOutputStream(tmp)) {
                            byte[] b = new byte[64 * 1024]; int n; while ((n = in.read(b)) > 0) out.write(b, 0, n);
                        }
                        return make(a, tmp, e, px);
                    } finally { tmp.delete(); }
                }
            }
        } catch (Throwable t) { Sh.lastErr = "thumb: " + t; }
        return null;
    }

    static Bitmap shellImage(android.app.Activity a, File f, int px) throws IOException {
        BitmapFactory.Options o = new BitmapFactory.Options();
        o.inJustDecodeBounds = true;
        try (ParcelFileDescriptor p = Sh.open(a, f)) { if (p == null) return null; BitmapFactory.decodeFileDescriptor(p.getFileDescriptor(), null, o); }
        int ss = 1;
        while (o.outWidth / (ss * 2) >= px && o.outHeight / (ss * 2) >= px) ss *= 2;
        o = new BitmapFactory.Options(); o.inSampleSize = ss;
        Bitmap b;
        try (ParcelFileDescriptor p = Sh.open(a, f)) { if (p == null) return null; b = BitmapFactory.decodeFileDescriptor(p.getFileDescriptor(), null, o); }
        if (b == null) return null;
        Bitmap sq = ThumbnailUtils.extractThumbnail(b, px, px);
        if (sq != b) b.recycle();
        Bitmap out = sq.copy(Bitmap.Config.ARGB_8888, true);
        Canvas cv = new Canvas(out);
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        float s = px * 0.07f;
        p.setColor(0xAA000000);
        cv.drawRoundRect(px * 0.05f, px * 0.05f, px * 0.05f + s * 2.8f, px * 0.05f + s * 2.2f, s * 0.5f, s * 0.5f, p);
        Icons.drawGlyph(cv, "image", px * 0.05f + s * 1.4f, px * 0.05f + s * 1.1f, s * 0.8f, 0xFFFFFFFF);
        return out;
    }

    static Bitmap shellVideo(android.app.Activity a, File f, int px) throws IOException {
        Bitmap b = null; long d = 0;
        MediaMetadataRetriever r = new MediaMetadataRetriever();
        try (ParcelFileDescriptor p = Sh.open(a, f)) {
            if (p == null) return null;
            r.setDataSource(p.getFileDescriptor());
            String ds = r.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION);
            if (ds != null) d = Long.parseLong(ds);
            b = r.getFrameAtTime(1000000);
            if (b == null) b = r.getFrameAtTime(0);
        } catch (Throwable t) { Sh.lastErr = "video: " + t; } finally { try { r.release(); } catch (Throwable t) { } }
        if (b == null) return null;
        Bitmap out = ThumbnailUtils.extractThumbnail(b, px, px).copy(Bitmap.Config.ARGB_8888, true);
        Canvas cv = new Canvas(out);
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        float h = px * 0.2f;
        p.setColor(0xAA000000);
        cv.drawRect(0, px - h, px, px, p);
        p.setColor(Color.WHITE);
        Path tri = new Path();
        float tx = px * 0.06f, ty = px - h / 2;
        tri.moveTo(tx, ty - h * 0.28f); tri.lineTo(tx + h * 0.45f, ty); tri.lineTo(tx, ty + h * 0.28f); tri.close();
        cv.drawPath(tri, p);
        if (d > 0) { p.setTextSize(h * 0.6f); p.setTextAlign(Paint.Align.RIGHT); p.setTypeface(Typeface.DEFAULT_BOLD); cv.drawText(dur(d), px - px * 0.05f, px - h * 0.27f, p); }
        return out;
    }

    static Bitmap shellAudio(android.app.Activity a, File f, int px) throws IOException {
        MediaMetadataRetriever r = new MediaMetadataRetriever();
        try (ParcelFileDescriptor p = Sh.open(a, f)) {
            if (p == null) return null;
            r.setDataSource(p.getFileDescriptor());
            byte[] pic = r.getEmbeddedPicture();
            if (pic == null) return null;
            BitmapFactory.Options o = new BitmapFactory.Options();
            o.inJustDecodeBounds = true;
            BitmapFactory.decodeByteArray(pic, 0, pic.length, o);
            int ss = 1;
            while (o.outWidth / (ss * 2) >= px && o.outHeight / (ss * 2) >= px) ss *= 2;
            o = new BitmapFactory.Options(); o.inSampleSize = ss;
            Bitmap b = BitmapFactory.decodeByteArray(pic, 0, pic.length, o);
            if (b == null) return null;
            Bitmap out = ThumbnailUtils.extractThumbnail(b, px, px).copy(Bitmap.Config.ARGB_8888, true);
            Canvas cv = new Canvas(out);
            Paint pt = new Paint(Paint.ANTI_ALIAS_FLAG);
            float s = px * 0.07f;
            pt.setColor(0xAA000000);
            cv.drawRoundRect(px * 0.05f, px * 0.05f, px * 0.05f + s * 2.4f, px * 0.05f + s * 2.4f, s * 0.5f, s * 0.5f, pt);
            Icons.drawGlyph(cv, "music", px * 0.05f + s * 1.2f, px * 0.05f + s * 1.2f, s * 0.8f, 0xFFFFFFFF);
            return out;
        } catch (Throwable t) { Sh.lastErr = "audio: " + t; return null; } finally { try { r.release(); } catch (Throwable t) { } }
    }

    static Bitmap shellPdf(android.app.Activity a, File f, int px) throws IOException {
        ParcelFileDescriptor fd = Sh.open(a, f);
        if (fd == null) return null;
        PdfRenderer r = null;
        try {
            r = new PdfRenderer(fd);
            if (r.getPageCount() == 0) return null;
            PdfRenderer.Page pg = r.openPage(0);
            try {
                float sc = Math.min((float) px / pg.getWidth(), (float) px / pg.getHeight());
                int w = Math.max(1, (int) (pg.getWidth() * sc)), h = Math.max(1, (int) (pg.getHeight() * sc));
                Bitmap page = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
                page.eraseColor(Color.WHITE);
                pg.render(page, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY);
                Bitmap out = Bitmap.createBitmap(px, px, Bitmap.Config.ARGB_8888);
                out.eraseColor(Color.WHITE);
                new Canvas(out).drawBitmap(page, (px - w) / 2f, 0, null);
                return out;
            } finally { pg.close(); }
        } catch (Throwable t) { Sh.lastErr = "pdf: " + t; return null; }
        finally { try { if (r != null) r.close(); } catch (Throwable t) { } try { fd.close(); } catch (Throwable t) { } }
    }
}
