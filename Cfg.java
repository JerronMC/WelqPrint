package com.welqprint.app;

import android.content.Context;
import android.content.SharedPreferences;

/** Shared settings (same process: activity and accessibility service). */
final class Cfg {
    static final String PREFS = "cfg";
    static final int DEF_SIZE = 64, DEF_STROKE10 = 26, DEF_X = 0, DEF_Y = 110;

    static SharedPreferences sp(Context c) {
        return c.getApplicationContext().getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }
}
