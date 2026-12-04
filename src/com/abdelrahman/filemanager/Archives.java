/*
 * Copyright (c) 2026 Abdelrahman A. Saeed. All rights reserved.
 * Ownership marker: ABDO-OWN-file-manager-2026
 * Copying, modification or redistribution without the owner's personal
 * permission, marked with the ownership marker above, is not permitted.
 */
package com.abdelrahman.filemanager;

import java.io.*;
import java.nio.charset.Charset;
import java.util.*;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.zip.*;

/** Offline ZIP and RAR (up to RAR 4.x) extraction. Every entry name is checked so nothing can be written outside the target folder (zip-slip). */
final class Archives {

    /** Ownership marker: ABDO-OWN-file-manager-2026 */
    public static final String OWNER_MARK = "ABDO-OWN-file-manager-2026";

    interface Progress { void on(long done, long total, String name); }

    static final class Result {
        int files, folders, skippedUnsafe, skippedEncrypted, failed;
        long bytes; boolean cancelled; String error;
        int skipped() { return skippedUnsafe + skippedEncrypted + failed; }
    }

    static boolean isArchive(File f) { String n = f.getName().toLowerCase(Locale.ROOT); return f.isFile() && (n.endsWith(".zip") || n.endsWith(".rar") || n.endsWith(".7z") || n.endsWith(".tar")); }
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
            String ln = archive.getName().toLowerCase(Locale.ROOT);
            if (ln.endsWith(".zip")) zip(archive, dest, r, cb, cancel);
            else if (initNative()) sevenZip(archive, dest, r, cb, cancel);          // RAR 1 to 5, 7z, tar through the 7-Zip native library
            else if (isRar(archive)) {
                if (android.os.Build.VERSION.SDK_INT < 26) { r.error = "rar-old"; return r; }   // junrar needs java.nio.file (Android 8.0+)
                rar(archive, dest, r, cb, cancel);                                    // fallback: pure Java, RAR up to 4
            } else { r.error = "native"; return r; }
        } catch (CancelException c) {
            r.cancelled = true;
        } catch (Throwable t) {
            String m = t.getClass().getSimpleName();
            r.error = m.contains("V5") ? "rar5" : m.contains("Encrypted") || m.contains("Password") ? "encrypted" : m.contains("NotRar") || m.contains("BadRar") ? "corrupt" : m + (t.getMessage() == null ? "" : ": " + t.getMessage());
        }
        return r;
    }

    static final class CancelException extends RuntimeException {}

    // ---------- 7-Zip native library: RAR (including RAR 5), 7z, tar ----------
    private static boolean nativeTried, nativeOk;
    static synchronized boolean initNative() {
        if (nativeTried) return nativeOk;
        nativeTried = true;
        try {
            try { System.loadLibrary("7-Zip-JBinding"); net.sf.sevenzipjbinding.SevenZip.initLoadedLibraries(); }
            catch (Throwable t) { net.sf.sevenzipjbinding.SevenZip.initSevenZipFromPlatformJAR(); }
            nativeOk = true;
        } catch (Throwable t) { nativeOk = false; }
        return nativeOk;
    }

    static void sevenZip(File archive, File dest, final Result r, final Progress cb, final AtomicBoolean cancel) throws Exception {
        final RandomAccessFile raf = new RandomAccessFile(archive, "r");
        net.sf.sevenzipjbinding.IInArchive ar = null;
        try {
            ar = net.sf.sevenzipjbinding.SevenZip.openInArchive(null, new net.sf.sevenzipjbinding.impl.RandomAccessFileInStream(raf));
            final int n = ar.getNumberOfItems();
            if (n > 500000) throw new IOException("too many entries");
            final String[] names = new String[n]; final boolean[] dir = new boolean[n], enc = new boolean[n]; final Date[] mt = new Date[n];
            long total = 0;
            for (int i = 0; i < n; i++) {
                Object p = ar.getProperty(i, net.sf.sevenzipjbinding.PropID.PATH); names[i] = p == null ? "" : p.toString();
                Object d = ar.getProperty(i, net.sf.sevenzipjbinding.PropID.IS_FOLDER); dir[i] = d instanceof Boolean && (Boolean) d;
                try { Object e = ar.getProperty(i, net.sf.sevenzipjbinding.PropID.ENCRYPTED); enc[i] = e instanceof Boolean && (Boolean) e; } catch (Throwable ignored) { }
                try { Object m = ar.getProperty(i, net.sf.sevenzipjbinding.PropID.LAST_MODIFICATION_TIME); if (m instanceof Date) mt[i] = (Date) m; } catch (Throwable ignored) { }
                Object sz = ar.getProperty(i, net.sf.sevenzipjbinding.PropID.SIZE); if (!dir[i] && sz instanceof Number) total += ((Number) sz).longValue();
            }
            if (total > dest.getUsableSpace()) throw new IOException("no space");
            final long tot = total; final long[] done = {0};
            final int[] cur = {-1}; final OutputStream[] os = {null}; final File[] outf = {null};
            int[] all = new int[n]; for (int i = 0; i < n; i++) all[i] = i;
            final net.sf.sevenzipjbinding.IInArchive ar2 = ar;
            try {
                ar.extract(all, false, new net.sf.sevenzipjbinding.IArchiveExtractCallback() {
                    @Override public void setTotal(long t) { }
                    @Override public void setCompleted(long c) { }
                    @Override public void prepareOperation(net.sf.sevenzipjbinding.ExtractAskMode m) { }
                    @Override public net.sf.sevenzipjbinding.ISequentialOutStream getStream(int idx, net.sf.sevenzipjbinding.ExtractAskMode mode) throws net.sf.sevenzipjbinding.SevenZipException {
                        cur[0] = -1;
                        if (mode != net.sf.sevenzipjbinding.ExtractAskMode.EXTRACT) return null;
                        if (cancel.get()) throw new net.sf.sevenzipjbinding.SevenZipException("cancelled");
                        File t = safeTarget(dest, names[idx]);
                        if (t == null) { r.skippedUnsafe++; return null; }
                        if (dir[idx]) { if (ensureDir(t)) r.folders++; else r.failed++; return null; }
                        if (enc[idx]) { r.skippedEncrypted++; return null; }
                        if (!ensureDir(t.getParentFile())) { r.failed++; return null; }
                        final File out = freeName(t); final String shown = names[idx];
                        try { os[0] = new FileOutputStream(out); } catch (IOException e) { r.failed++; return null; }
                        outf[0] = out; cur[0] = idx;
                        return new net.sf.sevenzipjbinding.ISequentialOutStream() {
                            @Override public int write(byte[] data) throws net.sf.sevenzipjbinding.SevenZipException {
                                if (cancel.get()) throw new net.sf.sevenzipjbinding.SevenZipException("cancelled");
                                try { os[0].write(data); } catch (IOException e) { throw new net.sf.sevenzipjbinding.SevenZipException(e); }
                                done[0] += data.length; r.bytes += data.length; cb.on(done[0], tot, shown);
                                return data.length;
                            }
                        };
                    }
                    @Override public void setOperationResult(net.sf.sevenzipjbinding.ExtractOperationResult res) {
                        int idx = cur[0]; if (idx < 0) return;
                        try { if (os[0] != null) os[0].close(); } catch (IOException ignored) { }
                        os[0] = null;
                        if (res == net.sf.sevenzipjbinding.ExtractOperationResult.OK) { r.files++; if (mt[idx] != null) outf[0].setLastModified(mt[idx].getTime()); }
                        else { outf[0].delete(); if (res == net.sf.sevenzipjbinding.ExtractOperationResult.WRONG_PASSWORD) r.skippedEncrypted++; else r.failed++; }
                        cur[0] = -1;
                    }
                });
            } catch (net.sf.sevenzipjbinding.SevenZipException e) {
                try { if (os[0] != null) os[0].close(); } catch (IOException ignored) { }
                if (cancel.get()) { if (outf[0] != null) outf[0].delete(); throw new CancelException(); }
                throw e;
            }
        } finally {
            try { if (ar != null) ar.close(); } catch (Throwable ignored) { }
            try { raf.close(); } catch (IOException ignored) { }
        }
    }

    // ---------- create ZIP ----------
    /** Zips files and folders into out. Entry names are relative to each item's parent, symlinks are skipped, the output file is never added to itself. */
    static Result zipCreate(List<File> items, File out, Progress cb, AtomicBoolean cancel) {
        Result r = new Result();
        try {
            long total = 0;
            for (File f : items) total += treeSize(f, out);
            if (total > 3900L * 1024 * 1024) { r.error = "too big"; return r; }
            if (total > out.getParentFile().getUsableSpace()) { r.error = "no space"; return r; }
            long[] done = {0};
            try (ZipOutputStream z = new ZipOutputStream(new BufferedOutputStream(new FileOutputStream(out), 64 * 1024))) {
                z.setLevel(6);
                byte[] buf = new byte[64 * 1024];
                for (File f : items) addTree(z, f, f.getName(), out, r, cb, cancel, done, total, buf, 0);
            }
            if (r.files + r.folders == 0) { out.delete(); r.error = "empty"; }
        } catch (CancelException c) { r.cancelled = true; out.delete();
        } catch (Throwable t) { out.delete(); r.error = t.getClass().getSimpleName() + (t.getMessage() == null ? "" : ": " + t.getMessage()); }
        return r;
    }
    private static long treeSize(File f, File skip) {
        if (f.equals(skip) || PathGuard.isLink(f)) return 0;
        if (!f.isDirectory()) return f.length();
        long t = 0; File[] fs = f.listFiles(); if (fs != null) for (File c : fs) t += treeSize(c, skip);
        return t;
    }
    private static void addTree(ZipOutputStream z, File f, String name, File skip, Result r, Progress cb, AtomicBoolean cancel, long[] done, long total, byte[] buf, int depth) throws IOException {
        if (cancel.get()) throw new CancelException();
        if (f.equals(skip) || PathGuard.isLink(f) || depth > 64) return;
        if (f.isDirectory()) {
            ZipEntry de = new ZipEntry(name + "/"); de.setTime(f.lastModified()); z.putNextEntry(de); z.closeEntry(); r.folders++;
            File[] fs = f.listFiles(); if (fs != null) for (File c : fs) addTree(z, c, name + "/" + c.getName(), skip, r, cb, cancel, done, total, buf, depth + 1);
            return;
        }
        ZipEntry e = new ZipEntry(name); e.setTime(f.lastModified());
        try (InputStream in = new FileInputStream(f)) {
            z.putNextEntry(e);
            int k;
            while ((k = in.read(buf)) > 0) {
                if (cancel.get()) throw new CancelException();
                z.write(buf, 0, k); done[0] += k; r.bytes += k; cb.on(done[0], total, name);
            }
            z.closeEntry(); r.files++;
        } catch (CancelException c) { throw c;
        } catch (IOException io) { r.failed++; try { z.closeEntry(); } catch (IOException ignored) { } }
    }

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
