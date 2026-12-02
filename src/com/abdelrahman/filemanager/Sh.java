package com.abdelrahman.filemanager;

import android.app.Activity;
import android.content.ComponentName;
import android.content.Intent;
import android.content.ServiceConnection;
import android.content.pm.PackageManager;
import android.os.IBinder;
import android.os.Looper;
import java.io.File;
import java.util.ArrayList;
import java.util.List;
import rikka.shizuku.Shizuku;

/**
 * Shizuku bridge. Uses a Shizuku UserService (FileService) running as the shell user.
 * No network, no sockets. Falls back to shell commands only if the UserService can't connect.
 */
class Sh {
    static final int REQ = 4242;
    static volatile IFileService svc;
    static volatile boolean binding;
    static volatile String lastErr = "";
    static volatile int badLines;
    static volatile String who = "";
    static boolean listenersAdded;

    static final ServiceConnection conn = new ServiceConnection() {
        @Override public void onServiceConnected(ComponentName n, IBinder b) {
            binding = false;
            if (b != null && b.pingBinder()) {
                svc = IFileService.Stub.asInterface(b);
                try { who = svc.whoami(); lastErr = ""; } catch (Throwable t) { lastErr = "whoami: " + t; }
            } else lastErr = Lang.t("الخدمة رجعت binder غير صالح");
        }
        @Override public void onServiceDisconnected(ComponentName n) { svc = null; binding = false; }
    };

    static boolean running() { try { return Shizuku.pingBinder(); } catch (Throwable t) { return false; } }
    static boolean granted() {
        try { return running() && !Shizuku.isPreV11() && Shizuku.checkSelfPermission() == PackageManager.PERMISSION_GRANTED; }
        catch (Throwable t) { return false; }
    }
    static boolean installed(Activity a) {
        try { a.getPackageManager().getPackageInfo("moe.shizuku.privileged.api", 0); return true; } catch (Exception e) { return false; }
    }
    static void request() { Shizuku.requestPermission(REQ); }
    static void openManager(Activity a) {
        Intent i = a.getPackageManager().getLaunchIntentForPackage("moe.shizuku.privileged.api");
        if (i != null) a.startActivity(i);
    }

    /** Start binding the file service (non-blocking). Safe to call repeatedly. */
    static synchronized void connect(Activity a) {
        if (svc != null && svc.asBinder().pingBinder()) return;
        svc = null;
        if (binding || !granted()) return;
        binding = true;
        try {
            Shizuku.UserServiceArgs args = new Shizuku.UserServiceArgs(new ComponentName(a.getPackageName(), FileService.class.getName()))
                .processNameSuffix("files").daemon(false).debuggable(false).version(1);
            Shizuku.bindUserService(args, conn);
        } catch (Throwable t) { binding = false; lastErr = "bind: " + t; }
    }

    /** Wait (background thread only) until the service is connected. */
    static boolean ensure(Activity a, int ms) {
        if (Looper.myLooper() == Looper.getMainLooper()) return svc != null;
        long end = System.currentTimeMillis() + ms;
        while (System.currentTimeMillis() < end) {
            if (svc != null && svc.asBinder().pingBinder()) return true;
            if (!binding) connect(a);
            try { Thread.sleep(150); } catch (InterruptedException e) { return false; }
        }
        return svc != null;
    }

    /** Human-readable status for the UI. */
    static String status(Activity a) {
        if (!installed(a)) return Lang.t("Shizuku غير مثبّت");
        if (!running()) return Lang.t("Shizuku مو شغّال. افتح تطبيق Shizuku وشغّله");
        if (!granted()) return Lang.t("Shizuku شغّال لكن الإذن غير ممنوح لهذا التطبيق");
        if (svc == null) return binding ? Lang.t("جارٍ توصيل خدمة الملفات…") : Lang.t("خدمة الملفات لم تتصل") + (lastErr.isEmpty() ? "" : " (" + lastErr + ")");
        return Lang.t("متصل عبر Shizuku (") + who + ")";
    }

    /** Entries: {name, isDir(1/0), size, mtimeMs}. null on failure (see lastErr). */
    static List<String[]> list(Activity a, File dir) {
        if (!ensure(a, 8000)) { lastErr = lastErr.isEmpty() ? Lang.t("تعذر الاتصال بخدمة Shizuku") : lastErr; return null; }
        try {
            String r = svc.list(dir.getPath());
            if (r == null || !r.startsWith("OK")) { lastErr = r == null ? Lang.t("رد فارغ") : r; return null; }
            List<String[]> out = new ArrayList<>();
            String[] lines = r.split("\n");
            badLines = 0;
            for (int i = 1; i < lines.length; i++) {
                if (lines[i].isEmpty()) continue;
                String[] p = lines[i].split("\t");
                if (p.length >= 4) out.add(p); else badLines++;
            }
            return out;
        } catch (Throwable t) { lastErr = "list: " + t; return null; }
    }
    static boolean copy(Activity a, File s, File d) { try { return ensure(a, 8000) && svc.copy(s.getPath(), d.getPath()); } catch (Throwable t) { lastErr = "" + t; return false; } }
    static boolean move(Activity a, File s, File d) { try { return ensure(a, 8000) && svc.move(s.getPath(), d.getPath()); } catch (Throwable t) { lastErr = "" + t; return false; } }
    static boolean rm(Activity a, File f) { try { return ensure(a, 8000) && svc.delete(f.getPath()); } catch (Throwable t) { lastErr = "" + t; return false; } }
    static boolean mkdir(Activity a, File f) { try { return ensure(a, 8000) && svc.mkdir(f.getPath()); } catch (Throwable t) { lastErr = "" + t; return false; } }
    static android.os.ParcelFileDescriptor open(Activity a, File f) {
        try { if (!ensure(a, 8000)) return null; android.os.ParcelFileDescriptor p = svc.open(f.getPath()); if (p == null) lastErr = "open: null"; return p; }
        catch (Throwable t) { lastErr = "open: " + t; return null; }
    }
    static boolean exists(Activity a, File f) { try { return ensure(a, 8000) && svc.exists(f.getPath()); } catch (Throwable t) { lastErr = "" + t; return false; } }
}
