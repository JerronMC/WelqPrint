package com.welqprint.app;

import android.accessibilityservice.AccessibilityService;
import android.accessibilityservice.GestureDescription;
import android.app.KeyguardManager;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.os.Handler;
import android.os.Looper;
import android.os.PowerManager;
import android.util.DisplayMetrics;
import android.view.Gravity;
import android.view.HapticFeedbackConstants;
import android.view.MotionEvent;
import android.view.View;
import android.view.WindowManager;
import android.view.accessibility.AccessibilityEvent;

import java.io.File;

/** Draws the fingerprint over the lock screen with an accessibility overlay. No root needed. */
public class RingService extends AccessibilityService {
    static volatile RingService instance;

    private final Handler h = new Handler(Looper.getMainLooper());
    private WindowManager wm;
    private FpView view;     // effects window (never touchable)
    private View touch;      // small invisible window that catches the hold
    private SharedPreferences sp;
    private Cfg.S c = new Cfg.S();
    private Bitmap bm;
    private float d = 1f;

    private boolean force;      // "Test on screen"
    private boolean exiting;    // unlock animation is running
    private boolean suppressed; // hidden until the screen turns off (after a hold unlock)
    private boolean bouncer;    // passcode screen detected

    private final Runnable cfgRun = this::onCfg;

    private final SharedPreferences.OnSharedPreferenceChangeListener prefL = (s, k) -> {
        h.removeCallbacks(cfgRun);
        h.post(cfgRun);
    };

    private final BroadcastReceiver rx = new BroadcastReceiver() {
        @Override public void onReceive(Context ctx, Intent i) {
            String a = i.getAction();
            if (Intent.ACTION_SCREEN_OFF.equals(a)) {
                suppressed = false;
                bouncer = false;
                exiting = false;
                hide();
                return;
            }
            if (Intent.ACTION_USER_PRESENT.equals(a)) {
                bouncer = false;
                suppressed = false;
            }
            h.postDelayed(RingService.this::update, 120);
        }
    };

    @Override
    protected void onServiceConnected() {
        instance = this;
        wm = (WindowManager) getSystemService(WINDOW_SERVICE);
        d = getResources().getDisplayMetrics().density;
        sp = Cfg.sp(this);
        sp.registerOnSharedPreferenceChangeListener(prefL);
        c = Cfg.load(this);
        loadBitmap();
        IntentFilter f = new IntentFilter();
        f.addAction(Intent.ACTION_SCREEN_ON);
        f.addAction(Intent.ACTION_SCREEN_OFF);
        f.addAction(Intent.ACTION_USER_PRESENT);
        registerReceiver(rx, f);
        update();
    }

    @Override
    public void onAccessibilityEvent(AccessibilityEvent e) {
        if (e != null && e.getEventType() == AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) {
            CharSequence pk = e.getPackageName(), cn = e.getClassName();
            if (pk != null && cn != null && !getPackageName().contentEquals(pk)) {
                String p = pk.toString();
                if (p.contains("systemui") || p.contains("keyguard")) {
                    String s = cn.toString().toLowerCase();
                    if (s.contains("bouncer") || s.contains("keyguardpin") || s.contains("keyguardpassword")
                            || s.contains("keyguardpattern") || s.contains("passcode")) bouncer = true;
                }
            }
        }
        update();
    }

    @Override public void onInterrupt() { }

    @Override
    public boolean onUnbind(Intent i) {
        instance = null;
        h.removeCallbacksAndMessages(null);
        hide();
        try { unregisterReceiver(rx); } catch (Exception ignored) { }
        if (sp != null) sp.unregisterOnSharedPreferenceChangeListener(prefL);
        return super.onUnbind(i);
    }

    /** Used by the "Test on screen" button in the app. */
    void setForce(boolean f) {
        force = f;
        if (!f && view != null) hide();
        update();
    }

    // ------------------------------------------------------------ state
    private void loadBitmap() {
        File f = new File(getFilesDir(), "custom.png");
        bm = (c.custom && f.exists()) ? BitmapFactory.decodeFile(f.getPath()) : null;
    }

    private void onCfg() {
        c = Cfg.load(this);
        loadBitmap();
        if (view != null) {
            view.setConfig(c, bm);
            try { wm.updateViewLayout(view, fpParams()); } catch (Exception ignored) { }
            if (c.hold && !exiting) addTouch(); else removeTouch();
            if (touch != null) {
                try { wm.updateViewLayout(touch, touchParams()); } catch (Exception ignored) { }
            }
        }
        update();
    }

    private void update() {
        if (wm == null) return;
        PowerManager pm = (PowerManager) getSystemService(POWER_SERVICE);
        KeyguardManager km = (KeyguardManager) getSystemService(KEYGUARD_SERVICE);
        boolean on = pm.isInteractive();
        boolean locked = on && km.isKeyguardLocked();
        boolean want = force || (locked && !suppressed && !(c.hideBouncer && bouncer));
        if (want) {
            if (view == null) show();
            else if (exiting && !force) { /* hold unlock animation is playing */ }
            else if (exiting) { exiting = false; view.reset(); if (c.hold) addTouch(); }
        } else if (view != null && !exiting) {
            if (!locked && on && c.unlockMs > 0) exitAnimated(); else hide();
        }
    }

    private void exitAnimated() {
        exiting = true;
        removeTouch();
        view.playUnlock();
    }

    // ------------------------------------------------------------ windows
    private WindowManager.LayoutParams fpParams() {
        int icon = Math.round(c.size * d);
        int side = Math.round(icon * FpView.AREA);
        int flags = WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
                | WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE
                | WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL
                | WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN
                | WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS
                | WindowManager.LayoutParams.FLAG_HARDWARE_ACCELERATED;
        WindowManager.LayoutParams lp = new WindowManager.LayoutParams(side, side,
                WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY, flags, PixelFormat.TRANSLUCENT);
        lp.gravity = Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL;
        lp.x = Math.round(c.x * d);
        lp.y = Math.round(c.y * d) - (side - icon) / 2;
        return lp;
    }

    private WindowManager.LayoutParams touchParams() {
        int icon = Math.round(c.size * d);
        int side = Math.round(icon * 1.4f);
        int flags = WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
                | WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL
                | WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN
                | WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS;
        WindowManager.LayoutParams lp = new WindowManager.LayoutParams(side, side,
                WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY, flags, PixelFormat.TRANSLUCENT);
        lp.gravity = Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL;
        lp.x = Math.round(c.x * d);
        lp.y = Math.round(c.y * d) - (side - icon) / 2;
        return lp;
    }

    private void show() {
        view = new FpView(this);
        view.setConfig(c, bm);
        view.listener = new FpView.Listener() {
            @Override public void onHoldDone() { RingService.this.onHoldDone(); }

            @Override public void onUnlockEnd() { RingService.this.onUnlockEnd(); }
        };
        try {
            wm.addView(view, fpParams());
        } catch (Exception e) {
            view = null;
            return;
        }
        exiting = false;
        if (c.hold) addTouch();
    }

    private void addTouch() {
        if (touch != null || view == null || !c.hold) return;
        View t = new View(this);
        t.setOnTouchListener((v, e) -> {
            int a = e.getActionMasked();
            if (a == MotionEvent.ACTION_DOWN) {
                Cfg.touches++;
                if (view != null && !exiting) view.startHold();
            } else if (a == MotionEvent.ACTION_UP || a == MotionEvent.ACTION_CANCEL) {
                if (view != null && !exiting) view.cancelHold();
            }
            return true;
        });
        try {
            wm.addView(t, touchParams());
            touch = t;
        } catch (Exception ignored) {
            touch = null;
        }
    }

    private void removeTouch() {
        if (touch != null) {
            try { wm.removeView(touch); } catch (Exception ignored) { }
            touch = null;
        }
    }

    private void hide() {
        removeTouch();
        exiting = false;
        if (view != null) {
            view.listener = null;
            view.reset();
            try { wm.removeView(view); } catch (Exception ignored) { }
            view = null;
        }
    }

    // ------------------------------------------------------------ hold -> unlock
    private void onHoldDone() {
        if (view == null) return;
        Cfg.holds++;
        if (c.haptic) view.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS);
        exiting = true;
        removeTouch();
        if (!force) suppressed = true; // the ring stays gone (also over the passcode screen)
        view.playUnlock();
        doUnlock();
    }

    private void onUnlockEnd() {
        if (view == null) return;
        if (force) {
            exiting = false;
            view.reset();
            if (c.hold) addTouch();
        } else {
            hide();
        }
    }

    /** Dismisses the lock screen. With a PIN, pattern or password this only opens the passcode screen. */
    private void doUnlock() {
        if (Sh.ready()) {
            Sh.run("wm dismiss-keyguard", null);
        } else if (!force) {
            Cfg.diag = "Shizuku not ready - used a swipe-up gesture instead";
            h.postDelayed(this::swipeUp, 120);
        } else {
            Cfg.diag = "Hold worked. Shizuku is not ready, so nothing was sent.";
        }
    }

    private void swipeUp() {
        try {
            DisplayMetrics dm = getResources().getDisplayMetrics();
            Path path = new Path();
            float x = dm.widthPixels / 2f;
            path.moveTo(x, dm.heightPixels * 0.88f);
            path.lineTo(x, dm.heightPixels * 0.30f);
            GestureDescription.StrokeDescription sd =
                    new GestureDescription.StrokeDescription(path, 0, 230);
            dispatchGesture(new GestureDescription.Builder().addStroke(sd).build(), null, null);
        } catch (Throwable t) {
            Cfg.diag = "Swipe gesture failed: " + t;
        }
    }
}
