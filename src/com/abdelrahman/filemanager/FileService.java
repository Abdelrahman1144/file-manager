/*
 * Copyright (c) 2026 Abdelrahman A. Saeed. All rights reserved.
 * Ownership marker: ABDO-OWN-file-manager-2026
 * Copying, modification or redistribution without the owner's personal
 * permission, marked with the ownership marker above, is not permitted.
 */
package com.abdelrahman.filemanager;

import java.io.*;

/** Runs in a separate process started by Shizuku (shell user). Plain java.io file operations, no network. */
public class FileService extends IFileService.Stub {

    /** Ownership marker: ABDO-OWN-file-manager-2026 */
    public static final String OWNER_MARK = "ABDO-OWN-file-manager-2026";

    public FileService() { }
    public FileService(android.content.Context c) { }

    @Override public void destroy() { System.exit(0); }

    @Override public String whoami() { return "uid=" + android.os.Process.myUid(); }

    /** Lines: name \t isDir(1/0) \t size \t mtimeMs. First line "OK" or "ERR:reason". */
    @Override public String list(String dir) {
        File d = new File(dir);
        if (!d.exists()) return "ERR:missing (" + dir + ")";
        if (!d.isDirectory()) return "ERR:not a directory";
        StringBuilder sb = new StringBuilder("OK\n");
        int n = 0;
        try (java.nio.file.DirectoryStream<java.nio.file.Path> ds = java.nio.file.Files.newDirectoryStream(d.toPath())) {
            for (java.nio.file.Path pth : ds) {
                File f = pth.toFile();
                sb.append(f.getName().replace('\t', ' ').replace('\n', ' ').replace('\r', ' ')).append('\t')
                  .append(f.isDirectory() ? 1 : 0).append('\t').append(f.isDirectory() ? 0 : f.length()).append('\t')
                  .append(f.lastModified()).append('\n');
                n++;
            }
        } catch (Throwable t) {
            return "ERR:" + t.getClass().getSimpleName() + ": " + t.getMessage() + " (uid " + android.os.Process.myUid() + ")";
        }
        if (n == 0 && !d.canRead()) return "ERR:not readable (uid " + android.os.Process.myUid() + ")";
        return sb.toString();
    }

    @Override public boolean copy(String s, String d) {
        if (refused("copy", s, PathGuard.checkInside(s)) || refused("copy", d, PathGuard.checkInside(d))) return false;
        try { copyRec(new File(s), new File(d)); return true; } catch (Throwable t) { return false; }
    }
    @Override public boolean move(String s, String d) {
        if (refused("move", s, PathGuard.check(s)) || refused("move", d, PathGuard.checkInside(d))) return false;
        File a = new File(s), b = new File(d);
        if (a.renameTo(b)) return true;
        try { copyRec(a, b); return delGuarded(a); } catch (Throwable t) { return false; }
    }
    @Override public boolean delete(String p) { return delGuarded(new File(p)); }
    /** Every delete in the service goes through PathGuard: bad or protected paths are refused and logged, nothing is deleted. */
    /** Logs and returns true when a guard reason is present. */
    static boolean refused(String op, String path, String why) {
        if (why == null) return false;
        try { android.util.Log.w("FileService", op + " refused: " + why + " (" + path + ")"); } catch (Throwable t) { }
        return true;
    }
    static boolean delGuarded(File f) {
        String why = PathGuard.delete(f);
        if (why != null) { try { android.util.Log.w("FileService", "delete refused: " + why + " (" + f.getPath() + ")"); } catch (Throwable t) { } return false; }
        return true;
    }
    @Override public boolean mkdir(String p) { if (refused("mkdir", p, PathGuard.checkInside(p))) return false; File f = new File(p); return f.isDirectory() || f.mkdirs(); }
    @Override public android.os.ParcelFileDescriptor open(String p) {
        try { return android.os.ParcelFileDescriptor.open(new File(p), android.os.ParcelFileDescriptor.MODE_READ_ONLY); } catch (Throwable t) { return null; }
    }
    @Override public boolean exists(String p) { return new File(p).exists(); }

    static void copyRec(File s, File d) throws IOException {
        if (s.isDirectory()) {
            if (!d.mkdirs() && !d.isDirectory()) throw new IOException("mkdir");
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
    static boolean isLink(File f) {
        try { return !f.getCanonicalPath().equals(new File(f.getParentFile().getCanonicalFile(), f.getName()).getPath()); } catch (IOException e) { return false; }
    }
}
