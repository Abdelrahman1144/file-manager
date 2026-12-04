/*
 * Copyright (c) 2026 Abdelrahman A. Saeed. All rights reserved.
 * Ownership marker: ABDO-OWN-file-manager-2026
 * Copying, modification or redistribution without the owner's personal
 * permission, marked with the ownership marker above, is not permitted.
 */
package com.abdelrahman.filemanager;

import java.io.File;
import java.io.IOException;

/** Safety checks for recursive deletes. Used by the app and by the Shizuku service. Pure Java, no Android classes. */
final class PathGuard {

    /** Ownership marker: ABDO-OWN-file-manager-2026 */
    public static final String OWNER_MARK = "ABDO-OWN-file-manager-2026";

    static final int MAX_ENTRIES = 500000, MAX_DEPTH = 64;
    private PathGuard() {}

    /** Returns null when the path may be deleted, otherwise a short reason. Never touches the disk except to resolve the path. */
    static String check(String raw) {
        String[] out = new String[1];
        String why = resolve(raw, out);
        if (why != null) return why;
        String rel = out[0];
        if (rel.equals("Android") || rel.equals("Android/data") || rel.equals("Android/obb")) return "protected folder";
        // If the final component is a symlink we only unlink it (see delete), so it is safe even if it points elsewhere.
        return null;
    }

    /** For copy, move and mkdir targets and for copy sources: same path rules and storage volumes, but Android/data and obb are allowed. */
    static String checkInside(String raw) { return resolve(raw, new String[1]); }

    /** Normalization and volume rules. On success out[0] holds the path relative to its storage volume. */
    private static String resolve(String raw, String[] out) {
        if (raw == null || raw.isEmpty()) return "empty path";
        if (raw.indexOf('\0') >= 0) return "NUL in path";
        if (raw.charAt(0) != '/') return "relative path";
        for (String seg : raw.split("/", -1)) if (seg.equals("..") || seg.equals(".")) return "dot segment";
        if (raw.contains("//") || (raw.length() > 1 && raw.endsWith("/"))) return "not normalized";
        File f = new File(raw);
        File parent = f.getParentFile();
        if (parent == null) return "root";
        String canon;
        try { canon = new File(parent.getCanonicalFile(), f.getName()).getPath(); } catch (IOException e) { return "cannot resolve"; }
        // The parent chain may go through a symlink (for example /sdcard). Allowed only if it stays inside a storage volume.
        String[] s = canon.substring(1).split("/");
        String base;
        int vol;                               // number of segments of the volume root
        if (canon.startsWith("/storage/emulated/") && s.length >= 3) { base = "/storage/emulated/" + s[2]; vol = 3; }
        else if (canon.startsWith("/storage/") && s.length >= 2 && !s[1].equals("emulated") && !s[1].equals("self")) { base = "/storage/" + s[1]; vol = 2; }
        else if (canon.startsWith("/data/media/") && s.length >= 3) { base = "/data/media/" + s[2]; vol = 3; }
        else return "outside storage volumes";
        if (s.length <= vol) return "volume root";
        out[0] = canon.substring(base.length() + 1);
        return null;
    }

    /** Deletes a file or folder tree after checking the path and capping the size. Returns null on success or a reason. */
    static String delete(File f) {
        String why = check(f.getPath());
        if (why != null) return why;
        if (!isLink(f) && f.isDirectory()) {
            int[] n = {0};
            if (!count(f, 0, n)) return "too large or too deep";
        }
        return rm(f, 0) ? null : "some items could not be deleted";
    }

    private static boolean count(File d, int depth, int[] n) {
        if (depth > MAX_DEPTH) return false;
        File[] fs = d.listFiles();
        if (fs == null) return true;
        for (File c : fs) {
            if (++n[0] > MAX_ENTRIES) return false;
            if (c.isDirectory() && !isLink(c) && !count(c, depth + 1, n)) return false;
        }
        return true;
    }

    private static boolean rm(File f, int depth) {
        boolean ok = true;
        if (f.isDirectory() && !isLink(f) && depth <= MAX_DEPTH) {
            File[] fs = f.listFiles();
            if (fs != null) for (File c : fs) ok &= rm(c, depth + 1);
        }
        return f.delete() && ok;
    }

    static boolean isLink(File f) {
        try {
            File p = f.getParentFile();
            if (p == null) return false;
            return !f.getCanonicalPath().equals(new File(p.getCanonicalFile(), f.getName()).getPath());
        } catch (IOException e) { return false; }
    }
}
