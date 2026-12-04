package com.abdelrahman.filemanager;

import java.io.File;
import java.util.Locale;

/** Small static helpers shared by non-activity classes. */
class Main2 {
    static String ext(File f) {
        String n = f.getName(); int i = n.lastIndexOf('.');
        return i < 0 ? "" : n.substring(i + 1).toLowerCase(Locale.ROOT);
    }
    static String fmt(long b) { return MainActivity.fmt(b); }
}
