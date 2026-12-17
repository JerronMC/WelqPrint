package com.welqprint.app;

import android.content.pm.PackageManager;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.lang.reflect.Method;

import rikka.shizuku.Shizuku;

/** Runs shell commands through Shizuku (no root). */
final class Sh {
    interface Callback { void done(String result); }

    static boolean ready() {
        try {
            return !Shizuku.isPreV11() && Shizuku.pingBinder()
                    && Shizuku.checkSelfPermission() == PackageManager.PERMISSION_GRANTED;
        } catch (Throwable t) {
            return false;
        }
    }

    /** Shizuku.newProcess is private in API 13, so it is called by reflection. */
    static Process newProcess(String cmd) throws Exception {
        Method m = Shizuku.class.getDeclaredMethod("newProcess",
                String[].class, String[].class, String.class);
        m.setAccessible(true);
        return (Process) m.invoke(null, new String[]{"sh", "-c", cmd}, null, null);
    }

    private static String read(InputStream in) {
        StringBuilder sb = new StringBuilder();
        try (BufferedReader r = new BufferedReader(new InputStreamReader(in))) {
            String l;
            while ((l = r.readLine()) != null && sb.length() < 160) sb.append(l.trim()).append(' ');
        } catch (Throwable ignored) { }
        return sb.toString().trim();
    }

    /** Runs on a background thread and reports the exit code and output (also saved in Cfg.diag). */
    static void run(String cmd, Callback cb) {
        new Thread(() -> {
            String res;
            try {
                Process pr = newProcess(cmd);
                String out = read(pr.getInputStream());
                String err = read(pr.getErrorStream());
                int code = pr.waitFor();
                res = "Shizuku ran \"" + cmd + "\" -> exit " + code
                        + (out.isEmpty() ? "" : " | " + out)
                        + (err.isEmpty() ? "" : " | error: " + err);
            } catch (Throwable t) {
                Throwable c = t.getCause() != null ? t.getCause() : t;
                res = "Shizuku command failed: " + c;
            }
            Cfg.diag = res;
            if (cb != null) cb.done(res);
        }).start();
    }
}
