package com.welqprint.app;

import android.content.ComponentName;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.provider.Settings;
import android.view.Gravity;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import android.app.Activity;
import android.widget.Button;
import android.widget.SeekBar;
import android.widget.Switch;


import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;

import rikka.shizuku.Shizuku;

public class MainActivity extends Activity {
    private static final int REQ_SHIZUKU = 4242;
    private static final String SHIZUKU_PKG = "moe.shizuku.privileged.api";

    private SharedPreferences sp;
    private RingView preview;
    private TextView a11yStatus, shizukuStatus;
    private boolean testing;

    private final Shizuku.OnRequestPermissionResultListener permL = (code, res) ->
            runOnUiThread(this::updateStatus);

    private static final int REQ_PICK = 77;

    @Override
    protected void onActivityResult(int req, int res, Intent data) {
        super.onActivityResult(req, res, data);
        if (req == REQ_PICK && res == RESULT_OK && data != null && data.getData() != null)
            importPng(data.getData());
    }

    private void pickPng() {
        Intent i = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        i.addCategory(Intent.CATEGORY_OPENABLE);
        i.setType("image/png");
        startActivityForResult(i, REQ_PICK);
    }

    private float d;
    private int dp(int v) { return Math.round(v * d); }

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        d = getResources().getDisplayMetrics().density;
        sp = Cfg.sp(this);
        Shizuku.addRequestPermissionResultListener(permL);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(20), dp(24), dp(20), dp(32));
        ScrollView sv = new ScrollView(this);
        sv.setFillViewport(true);
        sv.addView(root);
        setContentView(sv);

        TextView title = new TextView(this);
        title.setText("WelqPrint");
        title.setTextSize(28);
        title.setTypeface(null, android.graphics.Typeface.BOLD);
        root.addView(title);
        TextView sub = new TextView(this);
        sub.setText("Fingerprint ring for the lock screen. No root, no PC.");
        sub.setPadding(0, dp(4), 0, dp(16));
        root.addView(sub);

        // preview
        FrameLayout box = new FrameLayout(this);
        box.setBackgroundColor(Color.BLACK);
        preview = new RingView(this);
        box.addView(preview, new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.WRAP_CONTENT, FrameLayout.LayoutParams.WRAP_CONTENT, Gravity.CENTER));
        root.addView(box, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, dp(160)));

        // step 1 accessibility
        root.addView(header("1. Turn on the accessibility service"));
        a11yStatus = new TextView(this);
        root.addView(a11yStatus);
        root.addView(button("Open accessibility settings", v -> {
            startActivity(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS));
            toast("Find WelqPrint and turn it on");
        }));

        // adjust
        root.addView(header("2. Adjust the ring"));
        root.addView(slider("Size (dp)", "size", Cfg.DEF_SIZE, 30, 140));
        root.addView(slider("Thickness (x0.1 dp)", "stroke10", Cfg.DEF_STROKE10, 10, 60));
        root.addView(slider("Move left / right (dp)", "x", Cfg.DEF_X, -200, 200));
        root.addView(slider("Move up from bottom (dp)", "y", Cfg.DEF_Y, 0, 500));
        root.addView(button("Test on screen (tap again to stop)", v -> {
            RingService s = RingService.instance;
            if (s == null) { toast("Turn on the accessibility service first"); return; }
            testing = !testing;
            s.setForce(testing);
        }));
        TextView hint = new TextView(this);
        hint.setText("Line the ring up with your in-display sensor, then lock the phone.");
        hint.setPadding(0, dp(6), 0, 0);
        root.addView(hint);

        // custom icon
        root.addView(header("Custom icon (optional)"));
        root.addView(button("Import PNG (transparent background)", v -> pickPng()));
        root.addView(button("Remove custom icon", v -> {
            new File(getFilesDir(), "custom.png").delete();
            sp.edit().putBoolean("custom", false).apply();
            refresh();
        }));

        // shizuku
        root.addView(header("3. Hold to unlock (optional, Shizuku)"));
        Switch sw = new Switch(this);
        sw.setText("Hold the ring to dismiss the lock screen");
        sw.setChecked(sp.getBoolean("hold", false));
        sw.setOnCheckedChangeListener((v, on) -> sp.edit().putBoolean("hold", on).apply());
        root.addView(sw);
        shizukuStatus = new TextView(this);
        root.addView(shizukuStatus);
        root.addView(button("Allow WelqPrint in Shizuku", v -> requestShizuku()));
        TextView warn = new TextView(this);
        warn.setText("Holding the ring for about 1 second asks Shizuku to dismiss the lock screen. "
                + "If you use a PIN, pattern or password it only opens the PIN screen. "
                + "WelqPrint cannot bypass your security.");
        warn.setPadding(0, dp(6), 0, 0);
        root.addView(warn);

        TextView about = new TextView(this);
        about.setText("Owner: Ron   |   v" + versionName());
        about.setPadding(0, dp(28), 0, 0);
        root.addView(about);

        refresh();
    }

    @Override protected void onResume() { super.onResume(); updateStatus(); }

    @Override
    protected void onDestroy() {
        Shizuku.removeRequestPermissionResultListener(permL);
        super.onDestroy();
    }

    // ---------- ui helpers ----------
    private TextView header(String t) {
        TextView v = new TextView(this);
        v.setText(t);
        v.setTextSize(18);
        v.setTypeface(null, android.graphics.Typeface.BOLD);
        v.setPadding(0, dp(24), 0, dp(6));
        return v;
    }

    private Button button(String t, View.OnClickListener l) {
        Button bt = new Button(this);
        bt.setText(t);
        bt.setOnClickListener(l);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.topMargin = dp(8);
        bt.setLayoutParams(lp);
        return bt;
    }

    private View slider(String label, String key, int def, int min, int max) {
        LinearLayout col = new LinearLayout(this);
        col.setOrientation(LinearLayout.VERTICAL);
        TextView tv = new TextView(this);
        SeekBar s = new SeekBar(this);
        s.setMax(max - min);
        int cur = Math.max(min, Math.min(max, sp.getInt(key, def)));
        s.setProgress(cur - min);
        tv.setText(label + ": " + cur);
        s.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override public void onProgressChanged(SeekBar sb, int p, boolean user) {
                int n = p + min;
                tv.setText(label + ": " + n);
                sp.edit().putInt(key, n).apply();
                refresh();
            }
            @Override public void onStartTrackingTouch(SeekBar sb) { }
            @Override public void onStopTrackingTouch(SeekBar sb) { }
        });
        col.addView(tv);
        col.addView(s);
        col.setPadding(0, dp(8), 0, 0);
        return col;
    }

    private void refresh() {
        Bitmap bm = null;
        File f = new File(getFilesDir(), "custom.png");
        if (sp.getBoolean("custom", false) && f.exists()) bm = BitmapFactory.decodeFile(f.getPath());
        preview.setState(sp.getInt("size", Cfg.DEF_SIZE), sp.getInt("stroke10", Cfg.DEF_STROKE10), bm);
    }

    private void updateStatus() {
        a11yStatus.setText(a11yEnabled() ? "Status: ON" : "Status: OFF");
        String s;
        try {
            if (Shizuku.isPreV11() || !Shizuku.pingBinder()) s = "Shizuku: not running";
            else if (Shizuku.checkSelfPermission() == PackageManager.PERMISSION_GRANTED) s = "Shizuku: ready";
            else s = "Shizuku: running, permission needed";
        } catch (Throwable t) {
            s = "Shizuku: not running";
        }
        shizukuStatus.setText(s);
    }

    private boolean a11yEnabled() {
        String en = Settings.Secure.getString(getContentResolver(), Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES);
        if (en == null) return false;
        String me = new ComponentName(this, RingService.class).flattenToString().toLowerCase();
        String me2 = new ComponentName(this, RingService.class).flattenToShortString().toLowerCase();
        String l = en.toLowerCase();
        return l.contains(me) || l.contains(me2);
    }

    private void requestShizuku() {
        try {
            if (Shizuku.isPreV11() || !Shizuku.pingBinder()) {
                toast("Start Shizuku first (Wireless debugging), then try again");
                Intent i = getPackageManager().getLaunchIntentForPackage(SHIZUKU_PKG);
                if (i != null) startActivity(i);
                return;
            }
            if (Shizuku.checkSelfPermission() == PackageManager.PERMISSION_GRANTED) { toast("Already allowed"); return; }
            if (Shizuku.shouldShowRequestPermissionRationale()) {
                toast("Allow WelqPrint inside the Shizuku app");
                Intent i = getPackageManager().getLaunchIntentForPackage(SHIZUKU_PKG);
                if (i != null) startActivity(i);
                return;
            }
            Shizuku.requestPermission(REQ_SHIZUKU);
        } catch (Throwable t) {
            toast("Shizuku is not available");
        }
    }

    private void importPng(Uri uri) {
        try (InputStream in = getContentResolver().openInputStream(uri)) {
            Bitmap bm = in == null ? null : BitmapFactory.decodeStream(in);
            if (bm == null) { toast("Invalid PNG"); return; }
            int max = Math.max(bm.getWidth(), bm.getHeight());
            if (max > 256) {
                float k = 256f / max;
                bm = Bitmap.createScaledBitmap(bm, Math.max(1, Math.round(bm.getWidth() * k)),
                        Math.max(1, Math.round(bm.getHeight() * k)), true);
            }
            ByteArrayOutputStream bo = new ByteArrayOutputStream();
            bm.compress(Bitmap.CompressFormat.PNG, 100, bo);
            try (FileOutputStream fo = new FileOutputStream(new File(getFilesDir(), "custom.png"))) {
                fo.write(bo.toByteArray());
            }
            sp.edit().putBoolean("custom", true).commit();
            refresh();
        } catch (Exception e) {
            toast("Import failed: " + e.getMessage());
        }
    }

    private String versionName() {
        try {
            return getPackageManager().getPackageInfo(getPackageName(), 0).versionName;
        } catch (Exception e) {
            return "?";
        }
    }

    private void toast(String m) {
        runOnUiThread(() -> Toast.makeText(this, m, Toast.LENGTH_LONG).show());
    }
}
