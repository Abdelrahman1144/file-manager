package com.abdelrahman.filemanager;

import java.io.*;
import java.nio.charset.Charset;
import java.util.*;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.zip.*;

/** Offline ZIP and RAR (up to RAR 4.x) extraction. Every entry name is checked so nothing can be written outside the target folder (zip-slip). */
final class Archives {
    interface Progress { void on(long done, long total, String name); }

    static final class Result {
        int files, folders, skippedUnsafe, skippedEncrypted, failed;
        long bytes; boolean cancelled; String error;
        int skipped() { return skippedUnsafe + skippedEncrypted + failed; }
    }

    static boolean isArchive(File f) { String n = f.getName().toLowerCase(Locale.ROOT); return f.isFile() && (n.endsWith(".zip") || n.endsWith(".rar")); }
    static boolean isRar(File f) { return f.getName().toLowerCase(Locale.ROOT).endsWith(".rar"); }

    /** Name of the folder used for "extract to folder": the archive name without its extension. */
    static String baseName(File a) { String n = a.getName(); int i = n.lastIndexOf('.'); return i > 0 ? n.substring(0, i) : n; }

    static File uniqueDir(File parent, String name) {
        File d = new File(parent, name);
        for (int i = 1; d.exists(); i++) d = new File(parent, name + " (" + i + ")");
        return d;
    }

    static Result extract(File archive, File dest, Progress cb, AtomicBoolean cancel) {
        Result r = new Result();
        try {
            if (!dest.isDirectory() && !dest.mkdirs()) { r.error = "mkdir"; return r; }
            if (isRar(archive) && android.os.Build.VERSION.SDK_INT < 26) { r.error = "rar-old"; return r; }   // the RAR library needs java.nio.file (Android 8.0+)
            if (isRar(archive)) rar(archive, dest, r, cb, cancel); else zip(archive, dest, r, cb, cancel);
        } catch (CancelException c) {
            r.cancelled = true;
        } catch (Throwable t) {
            String m = t.getClass().getSimpleName();
            r.error = m.contains("V5") ? "rar5" : m.contains("Encrypted") || m.contains("Password") ? "encrypted" : m.contains("NotRar") || m.contains("BadRar") ? "corrupt" : m + (t.getMessage() == null ? "" : ": " + t.getMessage());
        }
        return r;
    }

    static final class CancelException extends RuntimeException {}

    /** Returns the safe target file for an entry name, or null if the name could escape the target folder. */
    static File safeTarget(File dest, String raw) {
        if (raw == null || raw.isEmpty() || raw.indexOf('\0') >= 0) return null;
        String n = raw.replace('\\', '/');
        if (n.startsWith("/") || (n.length() > 1 && n.charAt(1) == ':')) return null;       // absolute or drive letter
        for (String seg : n.split("/")) if (seg.equals("..")) return null;
        try {
            File base = dest.getCanonicalFile();
            File t = new File(base, n).getCanonicalFile();
            String bp = base.getPath(), tp = t.getPath();
            if (!tp.equals(bp) && !tp.startsWith(bp + File.separator)) return null;
            return t;
        } catch (IOException e) { return null; }
    }

    static File freeName(File f) {
        if (!f.exists()) return f;
        String n = f.getName(); int i = n.lastIndexOf('.');
        String stem = i > 0 ? n.substring(0, i) : n, ext = i > 0 ? n.substring(i) : "";
        for (int k = 1; ; k++) { File c = new File(f.getParentFile(), stem + " (" + k + ")" + ext); if (!c.exists()) return c; }
    }

    static boolean ensureDir(File d) { return d.isDirectory() || d.mkdirs(); }

    // ---------- ZIP ----------
    static void zip(File archive, File dest, Result r, Progress cb, AtomicBoolean cancel) throws IOException {
        ZipFile z;
        try { z = new ZipFile(archive, Charset.forName("UTF-8")); }
        catch (IllegalArgumentException | ZipException e) { z = new ZipFile(archive, Charset.forName("windows-1256")); }
        try {
            long total = 0; int n = 0;
            for (Enumeration<? extends ZipEntry> en = z.entries(); en.hasMoreElements(); ) {
                ZipEntry e = en.nextElement(); if (!e.isDirectory() && e.getSize() > 0) total += e.getSize();
                if (++n > 500000) throw new IOException("too many entries");
            }
            if (total > dest.getUsableSpace()) throw new IOException("no space");
            long done = 0;
            byte[] buf = new byte[64 * 1024];
            for (Enumeration<? extends ZipEntry> en = z.entries(); en.hasMoreElements(); ) {
                if (cancel.get()) throw new CancelException();
                ZipEntry e = en.nextElement();
                File t = safeTarget(dest, e.getName());
                if (t == null) { r.skippedUnsafe++; continue; }
                if (e.isDirectory()) { if (ensureDir(t)) r.folders++; else r.failed++; continue; }
                if (!ensureDir(t.getParentFile())) { r.failed++; continue; }
                File out = freeName(t);
                try (InputStream in = z.getInputStream(e); OutputStream os = new FileOutputStream(out)) {
                    int k;
                    while ((k = in.read(buf)) > 0) {
                        if (cancel.get()) { os.close(); out.delete(); throw new CancelException(); }
                        os.write(buf, 0, k); done += k; r.bytes += k;
                        cb.on(done, total, e.getName());
                    }
                    r.files++;
                    if (e.getTime() > 0) out.setLastModified(e.getTime());
                } catch (CancelException c) { throw c;
                } catch (ZipException ze) {
                    out.delete();
                    String m = String.valueOf(ze.getMessage()).toLowerCase(Locale.ROOT);
                    if (m.contains("encrypt") || m.contains("password")) r.skippedEncrypted++; else r.failed++;
                } catch (IOException io) { out.delete(); r.failed++; }
            }
        } finally { z.close(); }
    }

    // ---------- RAR (RAR 1.x to 4.x; RAR 5 is not supported by the library) ----------
    static void rar(File archive, File dest, Result r, Progress cb, AtomicBoolean cancel) throws Exception {
        com.github.junrar.Archive a = new com.github.junrar.Archive(archive);
        try {
            long total = 0; int n = 0;
            for (com.github.junrar.rarfile.FileHeader h : a.getFileHeaders()) { if (!h.isDirectory()) total += h.getFullUnpackSize(); if (++n > 500000) throw new IOException("too many entries"); }
            if (total > dest.getUsableSpace()) throw new IOException("no space");
            final long tot = total; final long[] done = {0};
            com.github.junrar.rarfile.FileHeader h;
            while ((h = a.nextFileHeader()) != null) {
                if (cancel.get()) throw new CancelException();
                String name = h.getFileName();
                File t = safeTarget(dest, name);
                if (t == null) { r.skippedUnsafe++; continue; }
                if (h.isDirectory()) { if (ensureDir(t)) r.folders++; else r.failed++; continue; }
                if (h.isEncrypted()) { r.skippedEncrypted++; continue; }
                if (!ensureDir(t.getParentFile())) { r.failed++; continue; }
                final File out = freeName(t); final String shown = name;
                boolean ok = false;
                try (final OutputStream os = new FileOutputStream(out)) {
                    a.extractFile(h, new OutputStream() {
                        @Override public void write(int b) throws IOException { write(new byte[]{(byte) b}, 0, 1); }
                        @Override public void write(byte[] b, int off, int len) throws IOException {
                            if (cancel.get()) throw new IOException("cancelled");
                            os.write(b, off, len); done[0] += len; r.bytes += len; cb.on(done[0], tot, shown);
                        }
                    });
                    ok = true;
                } catch (Exception e) {
                    if (cancel.get()) { out.delete(); throw new CancelException(); }
                    String m = e.getClass().getSimpleName();
                    if (m.contains("Encrypted") || m.contains("Decipherer")) r.skippedEncrypted++; else r.failed++;
                }
                if (ok) { r.files++; if (h.getMTime() != null) out.setLastModified(h.getMTime().getTime()); } else out.delete();
            }
        } finally { try { a.close(); } catch (IOException ignored) { } }
    }
}
