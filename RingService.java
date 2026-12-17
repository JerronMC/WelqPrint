package com.welqprint.app;

import android.accessibilityservice.AccessibilityService;
import android.accessibilityservice.AccessibilityServiceInfo;
import android.app.KeyguardManager;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.PixelFormat;
import android.os.Handler;
import android.os.Looper;
import android.os.PowerManager;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.WindowManager;
import android.view.accessibility.AccessibilityEvent;

import java.io.File;

/** Draws the ring over the lock screen with an accessibility overlay. No root needed. */
public class RingService extends AccessibilityService {
    static volatile RingService instance;
    private static final long HOLD_MS = 700;

    private final Handler h = new Handler(Looper.getMainLooper());
    private WindowManager wm;
    private RingView view;
    private boolean force;
    private SharedPreferences sp;

    private final SharedPreferences.OnSharedPreferenceChangeListener prefL =
            (s, k) -> h.post(this::refresh);

    private final BroadcastReceiver rx = new BroadcastReceiver() {
        @Override public void onReceive(Context c, Intent i) {
            h.postDelayed(RingService.this::update, 150);
        }
    };

    private final Runnable holdDone = () -> {
        if (sp.getBoolean("hold", false) && Sh.ready()) {
            // Dismisses the keyguard. On a PIN/pattern/password lock this only opens the PIN screen.
            Sh.exec("wm dismiss-keyguard");
        }
    };

    @Override
    protected void onServiceConnected() {
        instance = this;
        AccessibilityServiceInfo info = new AccessibilityServiceInfo();
        info.eventTypes = AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED;
        info.feedbackType = AccessibilityServiceInfo.FEEDBACK_GENERIC;
        info.notificationTimeout = 200;
        setServiceInfo(info);

        wm = (WindowManager) getSystemService(WINDOW_SERVICE);
        sp = Cfg.sp(this);
        sp.registerOnSharedPreferenceChangeListener(prefL);
        IntentFilter f = new IntentFilter();
        f.addAction(Intent.ACTION_SCREEN_ON);
        f.addAction(Intent.ACTION_SCREEN_OFF);
        f.addAction(Intent.ACTION_USER_PRESENT);
        registerReceiver(rx, f);
        update();
    }

    @Override public void onAccessibilityEvent(AccessibilityEvent e) { update(); }

    @Override public void onInterrupt() { }

    @Override
    public boolean onUnbind(Intent i) {
        instance = null;
        hide();
        try { unregisterReceiver(rx); } catch (Exception ignored) { }
        if (sp != null) sp.unregisterOnSharedPreferenceChangeListener(prefL);
        return super.onUnbind(i);
    }

    /** Used by the "test" button in the app. */
    void setForce(boolean f) {
        force = f;
        update();
    }

    private void update() {
        if (wm == null) return;
        PowerManager pm = (PowerManager) getSystemService(POWER_SERVICE);
        KeyguardManager km = (KeyguardManager) getSystemService(KEYGUARD_SERVICE);
        boolean locked = pm.isInteractive() && km.isKeyguardLocked();
        if (force || locked) { if (view == null) show(); } else hide();
    }

    /** Re-applies changed settings. */
    private void refresh() {
        if (view != null) { hide(); update(); }
    }

    private void show() {
        view = new RingView(this);
        int size = sp.getInt("size", Cfg.DEF_SIZE);
        Bitmap bm = null;
        File f = new File(getFilesDir(), "custom.png");
        if (sp.getBoolean("custom", false) && f.exists()) bm = BitmapFactory.decodeFile(f.getPath());
        view.setState(size, sp.getInt("stroke10", Cfg.DEF_STROKE10), bm);

        boolean hold = sp.getBoolean("hold", false);
        int flags = WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
                | WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN
                | WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL;
        // Not touchable by default so the real sensor and touches work as normal.
        if (!hold) flags |= WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE;
        WindowManager.LayoutParams lp = new WindowManager.LayoutParams(
                WindowManager.LayoutParams.WRAP_CONTENT, WindowManager.LayoutParams.WRAP_CONTENT,
                WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY, flags, PixelFormat.TRANSLUCENT);
        float d = getResources().getDisplayMetrics().density;
        lp.gravity = Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL;
        lp.x = Math.round(sp.getInt("x", Cfg.DEF_X) * d);
        lp.y = Math.round(sp.getInt("y", Cfg.DEF_Y) * d);
        if (hold) {
            view.setOnTouchListener((v, e) -> {
                int a = e.getActionMasked();
                if (a == MotionEvent.ACTION_DOWN) h.postDelayed(holdDone, HOLD_MS);
                else if (a == MotionEvent.ACTION_UP || a == MotionEvent.ACTION_CANCEL) h.removeCallbacks(holdDone);
                return true;
            });
        }
        try {
            wm.addView(view, lp);
        } catch (Exception e) {
            view = null;
        }
    }

    private void hide() {
        h.removeCallbacks(holdDone);
        if (view != null) {
            try { wm.removeView(view); } catch (Exception ignored) { }
            view = null;
        }
    }
}
