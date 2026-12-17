package com.welqprint.app;

import android.content.pm.PackageManager;

import java.lang.reflect.Method;

import rikka.shizuku.Shizuku;

/** Runs shell commands through Shizuku (no root). */
final class Sh {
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

    /** Runs on a background thread; returns immediately. */
    static void exec(String cmd) {
        new Thread(() -> {
            try {
                newProcess(cmd).waitFor();
            } catch (Throwable ignored) { }
        }).start();
    }
}
