/*
 * Copyright (c) 2026 Abdelrahman A. Saeed. All rights reserved.
 * Ownership marker: ABDO-OWN-file-manager-2026
 * Copying, modification or redistribution without the owner's personal
 * permission, marked with the ownership marker above, is not permitted.
 */
package com.abdelrahman.filemanager;

import java.io.File;
import java.util.Locale;

/** Small static helpers shared by non-activity classes. */
class Main2 {

    /** Ownership marker: ABDO-OWN-file-manager-2026 */
    public static final String OWNER_MARK = "ABDO-OWN-file-manager-2026";

    static String ext(File f) {
        String n = f.getName(); int i = n.lastIndexOf('.');
        return i < 0 ? "" : n.substring(i + 1).toLowerCase(Locale.ROOT);
    }
    static String fmt(long b) { return MainActivity.fmt(b); }
}
