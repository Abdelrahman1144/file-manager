package com.abdelrahman.filemanager;

import android.content.Context;
import android.graphics.*;
import android.view.View;

/** Own drawn icons: violet folders with glyphs, file tiles, usage ring. */
class Icons {
    static final int P = 0xFF6D28D9, PD = 0xFF4C1D95, PL = 0xFFEDE9FE, FOLDER_BACK = 0xFF8B5CF6, FOLDER_FRONT = 0xFFA78BFA;

    static abstract class Base extends View {
        final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        final float d;
        Base(Context c) { super(c); d = c.getResources().getDisplayMetrics().density; }
        @Override protected void onMeasure(int w, int h) {
            int s = (int) (64 * d);
            setMeasuredDimension(resolveSize(s, w), resolveSize(s, h));
        }
    }

    static class FolderIcon extends Base {
        final int glyph; final String letter;
        FolderIcon(Context c, int glyph, String letter) { super(c); this.glyph = glyph; this.letter = letter; }
        @Override protected void onDraw(Canvas cv) {
            float w = getWidth(), h = getHeight();
            float l = w * 0.08f, r = w * 0.92f, top = h * 0.2f, bot = h * 0.82f;
            p.setStyle(Paint.Style.FILL);
            p.setColor(FOLDER_BACK);
            cv.drawRoundRect(l, top - h * 0.08f, l + w * 0.4f, top + h * 0.2f, d * 5, d * 5, p);
            cv.drawRoundRect(l, top, r, bot, d * 7, d * 7, p);
            p.setColor(FOLDER_FRONT);
            cv.drawRoundRect(l, top + h * 0.09f, r, bot, d * 7, d * 7, p);
            glyph(cv, w / 2, top + (bot - top) * 0.58f, w * 0.17f);
        }
        void glyph(Canvas cv, float cx, float cy, float s) {
            p.setColor(Color.WHITE); p.setStyle(Paint.Style.FILL);
            switch (glyph) {
                case 1: // camera
                    cv.drawRoundRect(cx - s * 1.3f, cy - s * 0.8f, cx + s * 1.3f, cy + s, s * 0.3f, s * 0.3f, p);
                    cv.drawRect(cx - s * 0.5f, cy - s * 1.1f, cx + s * 0.5f, cy - s * 0.7f, p);
                    p.setColor(FOLDER_FRONT); cv.drawCircle(cx, cy + s * 0.1f, s * 0.55f, p);
                    p.setColor(Color.WHITE); cv.drawCircle(cx, cy + s * 0.1f, s * 0.3f, p);
                    break;
                case 2: { // download arrow
                    p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(s * 0.35f); p.setStrokeCap(Paint.Cap.ROUND); p.setStrokeJoin(Paint.Join.ROUND);
                    cv.drawLine(cx, cy - s, cx, cy + s * 0.5f, p);
                    Path a = new Path(); a.moveTo(cx - s * 0.7f, cy - s * 0.2f); a.lineTo(cx, cy + s * 0.6f); a.lineTo(cx + s * 0.7f, cy - s * 0.2f);
                    cv.drawPath(a, p);
                    cv.drawLine(cx - s, cy + s * 1.1f, cx + s, cy + s * 1.1f, p);
                    break; }
                case 3: { // gear
                    p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(s * 0.5f);
                    cv.drawCircle(cx, cy, s * 0.8f, p);
                    p.setStrokeWidth(s * 0.35f); p.setStrokeCap(Paint.Cap.ROUND);
                    for (int i = 0; i < 8; i++) {
                        double a = i * Math.PI / 4;
                        cv.drawLine(cx + (float) Math.cos(a) * s * 1.1f, cy + (float) Math.sin(a) * s * 1.1f, cx + (float) Math.cos(a) * s * 1.4f, cy + (float) Math.sin(a) * s * 1.4f, p);
                    }
                    break; }
                case 4: { // music note
                    cv.drawCircle(cx - s * 0.5f, cy + s * 0.7f, s * 0.5f, p);
                    p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(s * 0.3f);
                    cv.drawLine(cx, cy + s * 0.6f, cx, cy - s * 1.1f, p);
                    cv.drawLine(cx, cy - s * 1.1f, cx + s * 0.9f, cy - s * 0.6f, p);
                    break; }
                case 5: { // play
                    Path t = new Path(); t.moveTo(cx - s * 0.6f, cy - s); t.lineTo(cx + s, cy); t.lineTo(cx - s * 0.6f, cy + s); t.close();
                    cv.drawPath(t, p);
                    break; }
                case 6: { // picture
                    cv.drawRoundRect(cx - s * 1.3f, cy - s * 1.0f, cx + s * 1.3f, cy + s, s * 0.25f, s * 0.25f, p);
                    p.setColor(FOLDER_FRONT);
                    Path m = new Path(); m.moveTo(cx - s * 1.0f, cy + s * 0.8f); m.lineTo(cx - s * 0.3f, cy - s * 0.1f); m.lineTo(cx + s * 0.2f, cy + s * 0.5f); m.lineTo(cx + s * 0.6f, cy); m.lineTo(cx + s * 1.1f, cy + s * 0.8f); m.close();
                    cv.drawPath(m, p);
                    break; }
                case 7: { // app tile with letter
                    p.setColor(PD);
                    cv.drawRoundRect(cx - s * 1.2f, cy - s * 1.1f, cx + s * 1.2f, cy + s * 1.1f, s * 0.5f, s * 0.5f, p);
                    p.setColor(Color.WHITE); p.setTextSize(s * 1.6f); p.setTextAlign(Paint.Align.CENTER); p.setTypeface(Typeface.DEFAULT_BOLD);
                    cv.drawText(letter == null ? "A" : letter, cx, cy + s * 0.55f, p);
                    break; }
                case 8: { // page
                    cv.drawRoundRect(cx - s * 0.9f, cy - s * 1.2f, cx + s * 0.9f, cy + s * 1.2f, s * 0.2f, s * 0.2f, p);
                    p.setColor(FOLDER_FRONT);
                    for (int i = 0; i < 3; i++) cv.drawRect(cx - s * 0.55f, cy - s * 0.6f + i * s * 0.55f, cx + s * 0.55f, cy - s * 0.4f + i * s * 0.55f, p);
                    break; }
            }
        }
    }

    static class FileIcon extends Base {
        final String ext; final int color; final String label;
        FileIcon(Context c, String ext) {
            super(c); this.ext = ext;
            String e = ext;
            if (e.equals("xls") || e.equals("xlsx") || e.equals("csv")) { color = 0xFF107C41; label = "X"; }
            else if (e.equals("pdf")) { color = 0xFFEF6B6B; label = "PDF"; }
            else if (e.equals("doc") || e.equals("docx") || e.equals("odt") || e.equals("rtf")) { color = 0xFF2B579A; label = "W"; }
            else if (e.equals("ppt") || e.equals("pptx")) { color = 0xFFD24726; label = "P"; }
            else if (e.equals("txt") || e.equals("md") || e.equals("log")) { color = 0xFFE5C158; label = "Aa"; }
            else if (e.equals("zip") || e.equals("rar") || e.equals("7z") || e.equals("tar") || e.equals("gz")) { color = 0xFF8D6E63; label = "ZIP"; }
            else if (e.equals("mp3") || e.equals("m4a") || e.equals("wav") || e.equals("ogg") || e.equals("flac") || e.equals("aac") || e.equals("opus")) { color = 0xFFA855F7; label = "♪"; }
            else if (e.equals("mp4") || e.equals("mkv") || e.equals("avi") || e.equals("mov") || e.equals("3gp") || e.equals("webm")) { color = 0xFF5B21B6; label = "▶"; }
            else if (e.equals("apk")) { color = 0xFF3DDC84; label = "APK"; }
            else if (e.equals("jpg") || e.equals("jpeg") || e.equals("png") || e.equals("gif") || e.equals("webp")) { color = 0xFF7C3AED; label = "IMG"; }
            else if (e.isEmpty()) { color = 0xFF8B8AA8; label = "FILE"; }
            else { color = P; label = e.length() > 4 ? e.substring(0, 4).toUpperCase() : e.toUpperCase(); }
        }
        @Override protected void onDraw(Canvas cv) {
            float w = getWidth(), h = getHeight();
            float l = w * 0.14f, r = w * 0.86f, t = h * 0.04f, b = h * 0.96f, f = w * 0.22f;
            boolean sheet = label.equals("PDF") || label.equals("Aa") || label.equals("ZIP") || label.length() > 3 && !label.equals("APK");
            p.setStyle(Paint.Style.FILL); p.setColor(color);
            if (sheet) {
                Path pg = new Path();
                pg.moveTo(l, t + d * 3); pg.lineTo(r - f, t); pg.lineTo(r, t + f); pg.lineTo(r, b - d * 3); pg.lineTo(l, b); pg.close();
                cv.drawPath(pg, p);
                p.setColor(0x55FFFFFF);
                Path fold = new Path(); fold.moveTo(r - f, t); fold.lineTo(r - f, t + f); fold.lineTo(r, t + f); fold.close();
                cv.drawPath(fold, p);
            } else cv.drawRoundRect(l - w * 0.04f, t + h * 0.04f, r + w * 0.04f, b - h * 0.04f, d * 8, d * 8, p);
            p.setColor(Color.WHITE); p.setTextAlign(Paint.Align.CENTER); p.setTypeface(Typeface.DEFAULT_BOLD);
            p.setTextSize(label.length() <= 2 ? d * 24 : d * 13);
            cv.drawText(label, w / 2, h * 0.5f + (label.length() <= 2 ? d * 8 : d * 5), p);
        }
    }

    static class Ring extends Base {
        int pct;
        Ring(Context c, int pct) { super(c); this.pct = pct; }
        @Override protected void onDraw(Canvas cv) {
            float w = getWidth(), h = getHeight(), s = Math.min(w, h), m = d * 5;
            RectF rc = new RectF((w - s) / 2 + m, (h - s) / 2 + m, (w + s) / 2 - m, (h + s) / 2 - m);
            p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(d * 5); p.setStrokeCap(Paint.Cap.ROUND);
            p.setColor(MainActivity.DARK ? 0x44FFFFFF : PL); cv.drawArc(rc, 0, 360, false, p);
            p.setColor(pct > 90 ? 0xFFEF4444 : MainActivity.DARK ? 0xFFA78BFA : P); cv.drawArc(rc, -90, 360f * pct / 100f, false, p);
            p.setStyle(Paint.Style.FILL); p.setColor(MainActivity.TXT); p.setTextAlign(Paint.Align.CENTER); p.setTextSize(d * 13); p.setTypeface(Typeface.DEFAULT_BOLD);
            cv.drawText(pct + "%", w / 2, h / 2 + d * 5, p);
        }
    }

    /** Vector glyphs drawn with strokes. s = half size. */
    static void drawGlyph(Canvas cv, String name, float cx, float cy, float s, int color) {
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        p.setColor(color); p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(s * 0.16f);
        p.setStrokeCap(Paint.Cap.ROUND); p.setStrokeJoin(Paint.Join.ROUND);
        Paint f = new Paint(Paint.ANTI_ALIAS_FLAG); f.setColor(color); f.setStyle(Paint.Style.FILL);
        cv.save(); cv.translate(cx, cy); cv.scale(s, s);
        p.setStrokeWidth(0.16f);
        switch (name) {
            case "move": {
                cv.drawLine(-0.9f, 0f, 0.7f, 0f, p);
                Path m = new Path(); m.moveTo(0.15f, -0.55f); m.lineTo(0.8f, 0f); m.lineTo(0.15f, 0.55f); cv.drawPath(m, p);
                cv.drawLine(0.95f, -0.8f, 0.95f, 0.8f, p); break; }
            case "share": {
                cv.drawLine(-0.6f, 0f, 0.6f, -0.6f, p); cv.drawLine(-0.6f, 0f, 0.6f, 0.6f, p);
                cv.drawCircle(-0.6f, 0f, 0.26f, f); cv.drawCircle(0.6f, -0.6f, 0.26f, f); cv.drawCircle(0.6f, 0.6f, 0.26f, f); break; }
            case "rename": {
                cv.drawLine(-0.65f, 0.55f, 0.6f, -0.7f, p);
                cv.drawLine(-0.85f, 0.75f, -0.65f, 0.25f, p); cv.drawLine(-0.85f, 0.75f, -0.35f, 0.55f, p);
                cv.drawLine(-0.1f, 0.9f, 0.9f, 0.9f, p); break; }
            case "selectall": {
                cv.drawRoundRect(new RectF(-0.85f, -0.85f, 0.85f, 0.85f), 0.25f, 0.25f, p);
                Path m = new Path(); m.moveTo(-0.45f, 0f); m.lineTo(-0.1f, 0.38f); m.lineTo(0.5f, -0.4f); cv.drawPath(m, p); break; }
            case "newtab": {
                cv.drawRoundRect(new RectF(-0.9f, -0.7f, 0.9f, 0.75f), 0.25f, 0.25f, p);
                cv.drawLine(-0.9f, -0.3f, 0.9f, -0.3f, p);
                cv.drawLine(0f, 0f, 0f, 0.55f, p); cv.drawLine(-0.27f, 0.28f, 0.27f, 0.28f, p); break; }
            case "image": {
                cv.drawRoundRect(new RectF(-0.95f, -0.75f, 0.95f, 0.75f), 0.2f, 0.2f, p);
                cv.drawCircle(0.45f, -0.25f, 0.18f, f);
                Path m = new Path(); m.moveTo(-0.9f, 0.6f); m.lineTo(-0.3f, -0.05f); m.lineTo(0.15f, 0.4f); m.lineTo(0.45f, 0.1f); m.lineTo(0.9f, 0.6f);
                cv.drawPath(m, p); break; }
            case "video": {
                cv.drawRoundRect(new RectF(-0.95f, -0.7f, 0.95f, 0.7f), 0.2f, 0.2f, p);
                Path t = new Path(); t.moveTo(-0.2f, -0.35f); t.lineTo(0.4f, 0f); t.lineTo(-0.2f, 0.35f); t.close();
                cv.drawPath(t, f); break; }
            case "doc": {
                Path d = new Path(); d.moveTo(-0.6f, -0.95f); d.lineTo(0.2f, -0.95f); d.lineTo(0.6f, -0.55f); d.lineTo(0.6f, 0.95f); d.lineTo(-0.6f, 0.95f); d.close();
                cv.drawPath(d, p);
                cv.drawLine(0.2f, -0.95f, 0.2f, -0.55f, p); cv.drawLine(0.2f, -0.55f, 0.6f, -0.55f, p);
                cv.drawLine(-0.3f, 0f, 0.3f, 0f, p); cv.drawLine(-0.3f, 0.35f, 0.3f, 0.35f, p); cv.drawLine(-0.3f, 0.7f, 0.1f, 0.7f, p);
                break; }
            case "music": {
                cv.drawCircle(-0.4f, 0.6f, 0.3f, f);
                cv.drawLine(-0.1f, 0.6f, -0.1f, -0.8f, p);
                Path fl = new Path(); fl.moveTo(-0.1f, -0.8f); fl.quadTo(0.4f, -0.7f, 0.5f, -0.1f); cv.drawPath(fl, p);
                break; }
            case "apk": {
                Path b = new Path(); b.moveTo(0, -0.95f); b.lineTo(0.85f, -0.5f); b.lineTo(0.85f, 0.5f); b.lineTo(0, 0.95f); b.lineTo(-0.85f, 0.5f); b.lineTo(-0.85f, -0.5f); b.close();
                cv.drawPath(b, p);
                cv.drawLine(-0.85f, -0.5f, 0, 0f, p); cv.drawLine(0.85f, -0.5f, 0, 0f, p); cv.drawLine(0, 0f, 0, 0.95f, p);
                break; }
            case "excel": {
                cv.drawRoundRect(new RectF(-0.85f, -0.85f, 0.85f, 0.85f), 0.16f, 0.16f, p);
                cv.drawLine(-0.85f, -0.3f, 0.85f, -0.3f, p); cv.drawLine(-0.85f, 0.25f, 0.85f, 0.25f, p);
                cv.drawLine(-0.15f, -0.85f, -0.15f, 0.85f, p); break; }
            case "word": {
                Path d = new Path(); d.moveTo(-0.6f, -0.95f); d.lineTo(0.2f, -0.95f); d.lineTo(0.6f, -0.55f); d.lineTo(0.6f, 0.95f); d.lineTo(-0.6f, 0.95f); d.close();
                cv.drawPath(d, p);
                Path w = new Path(); w.moveTo(-0.38f, -0.05f); w.lineTo(-0.2f, 0.65f); w.lineTo(0f, 0.15f); w.lineTo(0.2f, 0.65f); w.lineTo(0.38f, -0.05f);
                cv.drawPath(w, p); break; }
            case "text": {
                cv.drawRoundRect(new RectF(-0.8f, -0.85f, 0.8f, 0.85f), 0.16f, 0.16f, p);
                cv.drawLine(-0.4f, -0.4f, 0.4f, -0.4f, p); cv.drawLine(0f, -0.4f, 0f, 0.6f, p); break; }
            case "pkg": {
                cv.drawRoundRect(new RectF(-0.9f, -0.5f, 0.9f, 0.9f), 0.14f, 0.14f, p);
                cv.drawLine(-0.9f, -0.05f, 0.9f, -0.05f, p);
                Path l = new Path(); l.moveTo(-0.9f, -0.5f); l.lineTo(-0.55f, -0.95f); l.lineTo(0.55f, -0.95f); l.lineTo(0.9f, -0.5f); cv.drawPath(l, p);
                cv.drawLine(0f, -0.95f, 0f, -0.05f, p); cv.drawLine(-0.25f, 0.4f, 0.25f, 0.4f, p); break; }
            case "archive": {
                cv.drawRoundRect(new RectF(-0.8f, -0.9f, 0.8f, 0.9f), 0.15f, 0.15f, p);
                for (int i = 0; i < 5; i++) cv.drawLine(0, -0.9f + i * 0.3f, 0, -0.75f + i * 0.3f, p);
                cv.drawRoundRect(new RectF(-0.2f, 0.25f, 0.2f, 0.65f), 0.08f, 0.08f, p);
                break; }
            case "download": {
                cv.drawLine(0, -0.8f, 0, 0.35f, p);
                Path a = new Path(); a.moveTo(-0.5f, -0.15f); a.lineTo(0, 0.4f); a.lineTo(0.5f, -0.15f); cv.drawPath(a, p);
                cv.drawLine(-0.8f, 0.8f, 0.8f, 0.8f, p); break; }
            case "trash": {
                cv.drawLine(-0.8f, -0.55f, 0.8f, -0.55f, p); cv.drawLine(-0.25f, -0.55f, -0.2f, -0.85f, p); cv.drawLine(0.25f, -0.55f, 0.2f, -0.85f, p);
                cv.drawLine(-0.2f, -0.85f, 0.2f, -0.85f, p);
                Path b = new Path(); b.moveTo(-0.6f, -0.55f); b.lineTo(-0.5f, 0.9f); b.lineTo(0.5f, 0.9f); b.lineTo(0.6f, -0.55f); cv.drawPath(b, p);
                cv.drawLine(-0.2f, -0.2f, -0.2f, 0.55f, p); cv.drawLine(0.2f, -0.2f, 0.2f, 0.55f, p); break; }
            case "broom": {
                cv.drawLine(0.8f, -0.8f, 0.05f, 0f, p);
                Path b = new Path(); b.moveTo(0.05f, 0f); b.lineTo(-0.75f, 0.3f); b.lineTo(-0.35f, 0.85f); b.lineTo(0.35f, 0.4f); b.close(); cv.drawPath(b, p);
                cv.drawLine(-0.4f, 0.3f, -0.15f, 0.65f, p); break; }
            case "copy": {
                cv.drawRoundRect(new RectF(-0.8f, -0.4f, 0.3f, 0.85f), 0.15f, 0.15f, p);
                cv.drawRoundRect(new RectF(-0.3f, -0.85f, 0.8f, 0.4f), 0.15f, 0.15f, p); break; }
            case "chart": {
                cv.drawRect(-0.8f, 0.1f, -0.4f, 0.85f, f); cv.drawRect(-0.2f, -0.35f, 0.2f, 0.85f, f); cv.drawRect(0.4f, -0.8f, 0.8f, 0.85f, f); break; }
            case "folder": {
                Path d = new Path(); d.moveTo(-0.9f, -0.5f); d.lineTo(-0.3f, -0.5f); d.lineTo(-0.1f, -0.3f); d.lineTo(0.9f, -0.3f); d.lineTo(0.9f, 0.7f); d.lineTo(-0.9f, 0.7f); d.close();
                cv.drawPath(d, p); break; }
            case "folderplus": {
                Path d = new Path(); d.moveTo(-0.9f, -0.5f); d.lineTo(-0.3f, -0.5f); d.lineTo(-0.1f, -0.3f); d.lineTo(0.9f, -0.3f); d.lineTo(0.9f, 0.7f); d.lineTo(-0.9f, 0.7f); d.close();
                cv.drawPath(d, p); cv.drawLine(0, 0f, 0, 0.5f, p); cv.drawLine(-0.25f, 0.25f, 0.25f, 0.25f, p); break; }
            case "lock": {
                cv.drawRoundRect(new RectF(-0.65f, -0.1f, 0.65f, 0.85f), 0.15f, 0.15f, p);
                cv.drawArc(new RectF(-0.4f, -0.85f, 0.4f, 0.1f), 180, 180, false, p);
                cv.drawCircle(0, 0.35f, 0.1f, f); break; }
            case "clock": {
                cv.drawCircle(0, 0, 0.85f, p); cv.drawLine(0, 0, 0, -0.5f, p); cv.drawLine(0, 0, 0.35f, 0.2f, p); break; }
            case "refresh": {
                cv.drawArc(new RectF(-0.7f, -0.7f, 0.7f, 0.7f), -60, 280, false, p);
                Path a = new Path(); a.moveTo(0.5f, -0.9f); a.lineTo(0.55f, -0.4f); a.lineTo(0.1f, -0.55f); cv.drawPath(a, p); break; }
            case "info": {
                cv.drawCircle(0, 0, 0.85f, p); cv.drawLine(0, -0.05f, 0, 0.45f, p); cv.drawCircle(0, -0.4f, 0.09f, f); break; }
            case "search": {
                cv.drawCircle(-0.15f, -0.15f, 0.6f, p); cv.drawLine(0.3f, 0.3f, 0.85f, 0.85f, p); break; }
            case "menu": {
                cv.drawLine(-0.8f, -0.55f, 0.8f, -0.55f, p); cv.drawLine(-0.8f, 0f, 0.8f, 0f, p); cv.drawLine(-0.8f, 0.55f, 0.8f, 0.55f, p); break; }
            case "more": {
                cv.drawCircle(0, -0.6f, 0.12f, f); cv.drawCircle(0, 0, 0.12f, f); cv.drawCircle(0, 0.6f, 0.12f, f); break; }
            case "back": {
                cv.drawLine(-0.8f, 0, 0.8f, 0, p);
                Path a = new Path(); a.moveTo(0.3f, -0.5f); a.lineTo(0.8f, 0); a.lineTo(0.3f, 0.5f); cv.drawPath(a, p); break; }
            case "star": {
                Path st = new Path();
                for (int i = 0; i < 10; i++) { double a = -Math.PI / 2 + i * Math.PI / 5; float r = i % 2 == 0 ? 0.9f : 0.4f; float x = (float) Math.cos(a) * r, y = (float) Math.sin(a) * r; if (i == 0) st.moveTo(x, y); else st.lineTo(x, y); }
                st.close(); cv.drawPath(st, f); break; }
            case "grid": {
                cv.drawRoundRect(new RectF(-0.8f, -0.8f, -0.1f, -0.1f), 0.12f, 0.12f, p); cv.drawRoundRect(new RectF(0.1f, -0.8f, 0.8f, -0.1f), 0.12f, 0.12f, p);
                cv.drawRoundRect(new RectF(-0.8f, 0.1f, -0.1f, 0.8f), 0.12f, 0.12f, p); cv.drawRoundRect(new RectF(0.1f, 0.1f, 0.8f, 0.8f), 0.12f, 0.12f, p); break; }
            case "sort": {
                cv.drawLine(-0.4f, 0.7f, -0.4f, -0.7f, p); Path u = new Path(); u.moveTo(-0.7f, -0.35f); u.lineTo(-0.4f, -0.7f); u.lineTo(-0.1f, -0.35f); cv.drawPath(u, p);
                cv.drawLine(0.4f, -0.7f, 0.4f, 0.7f, p); Path d = new Path(); d.moveTo(0.1f, 0.35f); d.lineTo(0.4f, 0.7f); d.lineTo(0.7f, 0.35f); cv.drawPath(d, p); break; }
            case "note": {
                cv.drawRoundRect(new RectF(-0.7f, -0.85f, 0.7f, 0.85f), 0.15f, 0.15f, p);
                cv.drawLine(-0.4f, -0.4f, 0.4f, -0.4f, p); cv.drawLine(-0.4f, 0f, 0.4f, 0f, p); cv.drawLine(-0.4f, 0.4f, 0.1f, 0.4f, p); break; }
            case "eye": {
                Path e = new Path(); e.moveTo(-0.9f, 0); e.quadTo(0, -0.9f, 0.9f, 0); e.quadTo(0, 0.9f, -0.9f, 0); cv.drawPath(e, p); cv.drawCircle(0, 0, 0.25f, f); break; }
            case "eyeoff": {
                Path e = new Path(); e.moveTo(-0.9f, 0); e.quadTo(0, -0.9f, 0.9f, 0); e.quadTo(0, 0.9f, -0.9f, 0); cv.drawPath(e, p); cv.drawLine(-0.7f, 0.7f, 0.7f, -0.7f, p); break; }
            case "gear": {
                cv.drawCircle(0, 0, 0.4f, p);
                for (int i = 0; i < 8; i++) { double a = i * Math.PI / 4; cv.drawLine((float) Math.cos(a) * 0.65f, (float) Math.sin(a) * 0.65f, (float) Math.cos(a) * 0.9f, (float) Math.sin(a) * 0.9f, p); }
                break; }
            case "exit": {
                Path d = new Path(); d.moveTo(0.1f, -0.8f); d.lineTo(-0.8f, -0.8f); d.lineTo(-0.8f, 0.8f); d.lineTo(0.1f, 0.8f); cv.drawPath(d, p);
                cv.drawLine(-0.1f, 0, 0.85f, 0, p); Path a = new Path(); a.moveTo(0.5f, -0.35f); a.lineTo(0.85f, 0); a.lineTo(0.5f, 0.35f); cv.drawPath(a, p); break; }
            case "phone": {
                cv.drawRoundRect(new RectF(-0.45f, -0.9f, 0.45f, 0.9f), 0.15f, 0.15f, p); cv.drawLine(-0.15f, 0.7f, 0.15f, 0.7f, p); break; }
            case "layers": {
                Path a = new Path(); a.moveTo(0, -0.8f); a.lineTo(0.85f, -0.35f); a.lineTo(0, 0.1f); a.lineTo(-0.85f, -0.35f); a.close(); cv.drawPath(a, p);
                Path b = new Path(); b.moveTo(-0.85f, 0.1f); b.lineTo(0, 0.55f); b.lineTo(0.85f, 0.1f); cv.drawPath(b, p);
                Path c2 = new Path(); c2.moveTo(-0.85f, 0.5f); c2.lineTo(0, 0.95f); c2.lineTo(0.85f, 0.5f); cv.drawPath(c2, p); break; }
            case "tool": {
                cv.drawLine(-0.7f, 0.7f, 0.25f, -0.25f, p); cv.drawCircle(0.4f, -0.4f, 0.4f, p); break; }
            case "home": {
                Path h = new Path(); h.moveTo(-0.85f, 0.05f); h.lineTo(0, -0.8f); h.lineTo(0.85f, 0.05f); cv.drawPath(h, p);
                cv.drawRect(-0.55f, 0.05f, 0.55f, 0.85f, p); break; }
            case "close": {
                cv.drawLine(-0.6f, -0.6f, 0.6f, 0.6f, p); cv.drawLine(0.6f, -0.6f, -0.6f, 0.6f, p); break; }
            case "check": {
                Path c3 = new Path(); c3.moveTo(-0.7f, 0f); c3.lineTo(-0.2f, 0.5f); c3.lineTo(0.7f, -0.5f); cv.drawPath(c3, p); break; }
            default: cv.drawCircle(0, 0, 0.6f, p);
        }
        cv.restore();
    }

    static class Glyph extends View {
        String name; int color; final float d;
        Glyph(Context c, String name, int color) { super(c); this.name = name; this.color = color; d = c.getResources().getDisplayMetrics().density; }
        @Override protected void onMeasure(int w, int h) { int s = (int) (24 * d); setMeasuredDimension(resolveSize(s, w), resolveSize(s, h)); }
        @Override protected void onDraw(Canvas cv) { float s = Math.min(getWidth(), getHeight()) / 2f * 0.8f; drawGlyph(cv, name, getWidth() / 2f, getHeight() / 2f, s, color); }
    }

    /** Soft violet gradient with blurred colour blobs behind translucent "glass" cards. */
    static class Bg extends View {
        final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        final boolean blur = false; // RenderEffect blur re-renders on scroll; radial gradients are cheap
        Bg(Context c) {
            super(c);
            if (blur) setRenderEffect(android.graphics.RenderEffect.createBlurEffect(90f, 90f, Shader.TileMode.CLAMP));
        }
        @Override protected void onDraw(Canvas cv) {
            float w = getWidth(), h = getHeight();
            if (blur) {
                // blurred as a whole by RenderEffect; paint on top of gradient inside the same layer
                p.setShader(new LinearGradient(0, 0, w * 0.4f, h, (MainActivity.DARK ? new int[]{0xFF090B19, 0xFF12163A, 0xFF070914} : new int[]{0xFFE9DFFF, 0xFFF4EFFF, 0xFFDCCEFF}), null, Shader.TileMode.CLAMP));
                cv.drawRect(-200, -200, w + 200, h + 200, p);
                p.setShader(null);
                blob(cv, w * 0.85f, h * 0.12f, w * 0.45f, MainActivity.DARK ? 0xFF2B2C73 : 0xFFB794F6);
                blob(cv, w * 0.1f, h * 0.45f, w * 0.5f, MainActivity.DARK ? 0xFF1F2A66 : 0xFFA78BFA);
                blob(cv, w * 0.9f, h * 0.8f, w * 0.5f, MainActivity.DARK ? 0xFF34277A : 0xFFC4B5FD);
            } else {
                p.setShader(new LinearGradient(0, 0, w * 0.4f, h, (MainActivity.DARK ? new int[]{0xFF090B19, 0xFF12163A, 0xFF070914} : new int[]{0xFFE9DFFF, 0xFFF4EFFF, 0xFFDCCEFF}), null, Shader.TileMode.CLAMP));
                cv.drawRect(0, 0, w, h, p);
                radial(cv, w * 0.85f, h * 0.12f, w * 0.6f, MainActivity.DARK ? 0xFF2B2C73 : 0xFFB794F6);
                radial(cv, w * 0.1f, h * 0.45f, w * 0.65f, MainActivity.DARK ? 0xFF1F2A66 : 0xFFA78BFA);
                radial(cv, w * 0.9f, h * 0.8f, w * 0.65f, MainActivity.DARK ? 0xFF34277A : 0xFFC4B5FD);
            }
        }
        void blob(Canvas cv, float x, float y, float r, int col) { p.setShader(null); p.setColor(col); p.setAlpha(150); cv.drawCircle(x, y, r, p); }
        void radial(Canvas cv, float x, float y, float r, int col) {
            p.setShader(new RadialGradient(x, y, r, (col & 0x00FFFFFF) | 0x88000000, col & 0x00FFFFFF, Shader.TileMode.CLAMP));
            cv.drawCircle(x, y, r, p); p.setShader(null);
        }
    }
}
