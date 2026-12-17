package com.welqprint.app;

import android.content.Context;
import android.content.SharedPreferences;

/** Shared settings (same process: activity and accessibility service). */
final class Cfg {
    static final String PREFS = "cfg";
    static final int DEF_SIZE = 64, DEF_STROKE10 = 26, DEF_X = 0, DEF_Y = 110;

    /** Live debug info shown in the app (kept out of prefs so it never rebuilds the overlay). */
    static volatile String diag = "No hold yet";
    static volatile int touches, holds;

    static SharedPreferences sp(Context c) {
        return c.getApplicationContext().getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    /** Snapshot of every setting. */
    static final class S {
        int icon = 0, holdAnim = 0, unlockAnim = 5;
        int size = DEF_SIZE, stroke10 = DEF_STROKE10, x = DEF_X, y = DEF_Y;
        int glow = 45, opacity = 100, holdMs = 700, unlockMs = 650;
        int cIcon = 0xFFFFFFFF, cHold = 0xFF4DA3FF, cUnlock = 0xFF3DDC84, cGlow = 0xFF7AB8FF;
        boolean disc = true, hold = false, haptic = true, hideBouncer = true, custom = false;
    }

    static S load(Context c) {
        SharedPreferences p = sp(c);
        S s = new S();
        s.icon = idx(p.getInt("icon", s.icon));
        s.holdAnim = idx(p.getInt("holdAnim", s.holdAnim));
        s.unlockAnim = idx(p.getInt("unlockAnim", s.unlockAnim));
        s.size = p.getInt("size", s.size);
        s.stroke10 = p.getInt("stroke10", s.stroke10);
        s.x = p.getInt("x", s.x);
        s.y = p.getInt("y", s.y);
        s.glow = p.getInt("glow", s.glow);
        s.opacity = p.getInt("opacity", s.opacity);
        s.holdMs = p.getInt("holdMs", s.holdMs);
        s.unlockMs = p.getInt("unlockMs", s.unlockMs);
        s.cIcon = p.getInt("cIcon", s.cIcon);
        s.cHold = p.getInt("cHold", s.cHold);
        s.cUnlock = p.getInt("cUnlock", s.cUnlock);
        s.cGlow = p.getInt("cGlow", s.cGlow);
        s.disc = p.getBoolean("disc", s.disc);
        s.hold = p.getBoolean("hold", s.hold);
        s.haptic = p.getBoolean("haptic", s.haptic);
        s.hideBouncer = p.getBoolean("hideBouncer", s.hideBouncer);
        s.custom = p.getBoolean("custom", s.custom);
        return s;
    }

    private static int idx(int v) { return v < 0 ? 0 : (v > 19 ? 19 : v); }
}
