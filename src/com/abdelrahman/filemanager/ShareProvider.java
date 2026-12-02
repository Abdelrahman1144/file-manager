package com.abdelrahman.filemanager;

import android.content.ContentProvider;
import android.content.ContentValues;
import android.database.Cursor;
import android.database.MatrixCursor;
import android.net.Uri;
import android.os.Environment;
import android.os.ParcelFileDescriptor;
import android.provider.OpenableColumns;
import android.webkit.MimeTypeMap;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;

/** Serves single files to other apps (share / open / install). Not exported: only URIs we grant explicitly work. */
public class ShareProvider extends ContentProvider {
    static final String AUTH = "com.abdelrahman.filemanager.share";

    static Uri uriFor(File f) {
        return new Uri.Builder().scheme("content").authority(AUTH).path(f.getAbsolutePath()).build();
    }

    static String mimeOf(File f) {
        String n = f.getName();
        int i = n.lastIndexOf('.');
        if (i >= 0) {
            String m = MimeTypeMap.getSingleton().getMimeTypeFromExtension(n.substring(i + 1).toLowerCase());
            if (m != null) return m;
            if (n.toLowerCase().endsWith(".apk")) return "application/vnd.android.package-archive";
        }
        String se = MainActivity.ext(f);
        if (!se.isEmpty()) { String m = MimeTypeMap.getSingleton().getMimeTypeFromExtension(se); if (m != null) return m; }
        return "*/*";
    }

    private File resolve(Uri uri) throws FileNotFoundException {
        try {
            File f = new File(uri.getPath()).getCanonicalFile();
            String root = Environment.getExternalStorageDirectory().getCanonicalPath();
            if (!f.getPath().startsWith(root) || !f.isFile()) throw new FileNotFoundException();
            return f;
        } catch (IOException e) {
            throw new FileNotFoundException();
        }
    }

    @Override public boolean onCreate() { return true; }

    @Override public ParcelFileDescriptor openFile(Uri uri, String mode) throws FileNotFoundException {
        return ParcelFileDescriptor.open(resolve(uri), ParcelFileDescriptor.MODE_READ_ONLY);
    }

    @Override public Cursor query(Uri uri, String[] projection, String sel, String[] args, String order) {
        try {
            File f = resolve(uri);
            MatrixCursor c = new MatrixCursor(new String[]{OpenableColumns.DISPLAY_NAME, OpenableColumns.SIZE});
            c.addRow(new Object[]{f.getName(), f.length()});
            return c;
        } catch (FileNotFoundException e) {
            return null;
        }
    }

    @Override public String getType(Uri uri) { return mimeOf(new File(uri.getPath())); }
    @Override public Uri insert(Uri u, ContentValues v) { throw new UnsupportedOperationException(); }
    @Override public int delete(Uri u, String s, String[] a) { throw new UnsupportedOperationException(); }
    @Override public int update(Uri u, ContentValues v, String s, String[] a) { throw new UnsupportedOperationException(); }
}
