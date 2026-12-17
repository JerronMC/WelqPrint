package com.welqprint.app;

import android.app.Activity;
import android.content.ComponentName;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.provider.Settings;
import android.view.Gravity;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;

import rikka.shizuku.Shizuku;

public class MainActivity extends Activity {
    private static final int REQ_SHIZUKU = 4242, REQ_PICK = 77;
    private static final String SHIZUKU_PKG = "moe.shizuku.privileged.api";
    private static final int MATCH = LinearLayout.LayoutParams.MATCH_PARENT;
    private static final int WRAP = LinearLayout.LayoutParams.WRAP_CONTENT;

    private final Handler h = new Handler(Looper.getMainLooper());
    private SharedPreferences sp;
    private Cfg.S cs;
    private Bitmap customBm;
    private FpView preview;
    private Bg bg;
    private LinearLayout root;
    private TextView a11yPill, shzPill, shzStatus, diagTv, customNote;
    private GlassButton testBtn;
    private TileGrid iconGrid;
    private boolean testing;

    private final Shizuku.OnRequestPermissionResultListener permL = (code, res) ->
            runOnUiThread(this::updateStatus);

    private final Runnable tick = new Runnable() {
        @Override public void run() {
            refreshDiag();
            h.postDelayed(this, 800);
        }
    };

    // ------------------------------------------------------------ lifecycle
    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        getWindow().setStatusBarColor(0xFF080C1E);
        getWindow().setNavigationBarColor(0xFF05060F);
        sp = Cfg.sp(this);
        cs = Cfg.load(this);
        loadCustom();
        Shizuku.addRequestPermissionResultListener(permL);

        bg = new Bg(this);
        ScrollView sv = new ScrollView(this);
        sv.setVerticalScrollBarEnabled(false);
        sv.setOverScrollMode(View.OVER_SCROLL_NEVER);
        sv.setFillViewport(true);
        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(Ui.dp(this, 16), Ui.dp(this, 22), Ui.dp(this, 16), Ui.dp(this, 36));
        sv.addView(root, new ScrollView.LayoutParams(MATCH, WRAP));
        bg.addView(sv, new FrameLayout.LayoutParams(MATCH, MATCH));
        setContentView(bg);

        buildHeader();
        buildPreview();
        buildSetup();
        buildIcons();
        buildLook();
        buildColors();
        buildHoldAnim();
        buildUnlockAnim();
        buildHoldUnlock();

        TextView about = Ui.text(this, "WelqPrint v" + versionName() + "   |   Owner: Ron", 12f, 0x80FFFFFF, Ui.MED);
        about.setGravity(Gravity.CENTER);
        root.addView(about, Ui.lp(MATCH, WRAP, 0, Ui.dp(this, 26), 0, 0));

        applyTheme();
        reload();
    }

    @Override
    protected void onResume() {
        super.onResume();
        updateStatus();
        h.post(tick);
    }

    @Override
    protected void onPause() {
        h.removeCallbacks(tick);
        super.onPause();
    }

    @Override
    protected void onDestroy() {
        if (testing && RingService.instance != null) RingService.instance.setForce(false);
        Shizuku.removeRequestPermissionResultListener(permL);
        super.onDestroy();
    }

    // ------------------------------------------------------------ sections
    private GlassCard card(String title, String sub) {
        GlassCard c = new GlassCard(this);
        c.addView(Ui.text(this, title, 19f, 0xFFFFFFFF, Ui.BOLD));
        if (sub != null) {
            TextView s = Ui.text(this, sub, 13f, Ui.SUB, Typeface.DEFAULT);
            s.setLineSpacing(0f, 1.1f);
            c.addView(s, Ui.lp(MATCH, WRAP, 0, Ui.dp(this, 5), 0, 0));
        }
        root.addView(c, Ui.lp(MATCH, WRAP, 0, Ui.dp(this, 14), 0, 0));
        return c;
    }

    private LinearLayout.LayoutParams gap(int top) {
        return Ui.lp(MATCH, WRAP, 0, Ui.dp(this, top), 0, 0);
    }

    private void buildHeader() {
        LinearLayout row = new LinearLayout(this);
        row.setGravity(Gravity.CENTER_VERTICAL);
        TextView t = Ui.text(this, "WelqPrint", 36f, 0xFFFFFFFF, Ui.LIGHT);
        t.setLetterSpacing(-0.02f);
        row.addView(t);
        TextView v = new TextView(this);
        Ui.pill(v, "v2.0", 0xFF9CC8FF);
        row.addView(v, Ui.lp(WRAP, WRAP, Ui.dp(this, 12), Ui.dp(this, 6), 0, 0));
        root.addView(row);
        root.addView(Ui.text(this, "Your lock screen fingerprint, your way.", 14.5f, Ui.SUB, Typeface.DEFAULT),
                gap(6));
        LinearLayout pills = new LinearLayout(this);
        a11yPill = new TextView(this);
        shzPill = new TextView(this);
        pills.addView(a11yPill);
        pills.addView(shzPill, Ui.lp(WRAP, WRAP, Ui.dp(this, 8), 0, 0, 0));
        root.addView(pills, gap(14));
    }

    private void buildPreview() {
        GlassCard c = card("Live preview", "Press and hold the fingerprint to see your hold and unlock animations.");
        FrameLayout stage = new FrameLayout(this);
        GradientDrawable g = new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,
                new int[]{0xFF0C1226, 0xFF04050B});
        g.setCornerRadius(Ui.dp(this, 22));
        g.setStroke(Ui.dp(this, 1), 0x26FFFFFF);
        stage.setBackground(g);
        preview = new FpView(this);
        preview.demo = true;
        stage.addView(preview, new FrameLayout.LayoutParams(MATCH, MATCH, Gravity.CENTER));
        c.addView(stage, Ui.lp(MATCH, Ui.dp(this, 250), 0, Ui.dp(this, 14), 0, 0));

        LinearLayout row = new LinearLayout(this);
        testBtn = new GlassButton(this, "Test on screen", true, v -> {
            RingService s = RingService.instance;
            if (s == null) { toast("Turn on the accessibility service first"); return; }
            testing = !testing;
            s.setForce(testing);
            testBtn.setText(testing ? "Stop test" : "Test on screen");
        });
        GlassButton play = new GlassButton(this, "Play unlock", false, v -> preview.previewUnlock());
        row.addView(testBtn, Ui.lp(0, WRAP, 0, 0, Ui.dp(this, 5), 0));
        ((LinearLayout.LayoutParams) testBtn.getLayoutParams()).weight = 1f;
        row.addView(play, Ui.lp(0, WRAP, Ui.dp(this, 5), 0, 0, 0));
        ((LinearLayout.LayoutParams) play.getLayoutParams()).weight = 1f;
        c.addView(row, gap(14));
    }

    private void buildSetup() {
        GlassCard c = card("1  Turn it on", "WelqPrint draws over the lock screen with an accessibility overlay. "
                + "No root and no PC.");
        c.addView(new GlassButton(this, "Open accessibility settings", false, v -> {
            startActivity(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS));
            toast("Find WelqPrint and turn it on");
        }), gap(14));
        c.addView(Ui.text(this, "Greyed out? Settings > Apps > WelqPrint > menu > Allow restricted settings.",
                12.5f, 0x99FFFFFF, Typeface.DEFAULT), gap(10));
    }

    private void buildIcons() {
        GlassCard c = card("2  Fingerprint icon", "20 built-in designs drawn in code. Tap one to use it.");
        iconGrid = new TileGrid(this, Icons.NAMES, 4, true, cs.custom ? -1 : cs.icon, i -> {
            sp.edit().putInt("icon", i).putBoolean("custom", false).apply();
            reload();
        });
        c.addView(iconGrid, gap(14));
        LinearLayout row = new LinearLayout(this);
        GlassButton imp = new GlassButton(this, "Import PNG", false, v -> pickPng());
        GlassButton rem = new GlassButton(this, "Remove PNG", false, v -> {
            new File(getFilesDir(), "custom.png").delete();
            customBm = null;
            sp.edit().putBoolean("custom", false).apply();
            reload();
        });
        row.addView(imp, Ui.lp(0, WRAP, 0, 0, Ui.dp(this, 5), 0));
        ((LinearLayout.LayoutParams) imp.getLayoutParams()).weight = 1f;
        row.addView(rem, Ui.lp(0, WRAP, Ui.dp(this, 5), 0, 0, 0));
        ((LinearLayout.LayoutParams) rem.getLayoutParams()).weight = 1f;
        c.addView(row, gap(14));
        customNote = Ui.text(this, "", 12.5f, 0xFF9CC8FF, Typeface.DEFAULT);
        c.addView(customNote, gap(8));
    }

    private void buildLook() {
        GlassCard c = card("3  Size and position", "Line it up with your in-display sensor. Use Test on screen to see it live.");
        c.addView(new GlassSlider(this, "Size", 30, 140, cs.size, 1, " dp", v -> put("size", v)), gap(10));
        c.addView(new GlassSlider(this, "Thickness", 10, 80, cs.stroke10, 10, " dp", v -> put("stroke10", v)), gap(0));
        c.addView(new GlassSlider(this, "Glow", 0, 100, cs.glow, 1, "%", v -> put("glow", v)), gap(0));
        c.addView(new GlassSlider(this, "Opacity", 20, 100, cs.opacity, 1, "%", v -> put("opacity", v)), gap(0));
        c.addView(new GlassSlider(this, "Move left / right", -200, 200, cs.x, 1, " dp", v -> put("x", v)), gap(0));
        c.addView(new GlassSlider(this, "Move up from bottom", 0, 500, cs.y, 1, " dp", v -> put("y", v)), gap(0));
        c.addView(new GlassToggle(this, "Glass backdrop",
                "A frosted disc behind the icon. It also helps cover Xiaomi's own icon.", cs.disc,
                on -> putB("disc", on)), gap(6));
    }

    private void buildColors() {
        GlassCard c = card("4  Colors", "Pick a preset or drag the hue and saturation bars.");
        colorRow(c, "Icon", "cIcon", cs.cIcon);
        colorRow(c, "Hold animation", "cHold", cs.cHold);
        colorRow(c, "Unlock animation", "cUnlock", cs.cUnlock);
        colorRow(c, "Glow", "cGlow", cs.cGlow);
    }

    private void colorRow(GlassCard c, String label, String key, int col) {
        c.addView(Ui.text(this, label, 15f, 0xFFFFFFFF, Ui.MED), gap(16));
        c.addView(new ColorPicker(this, col, v -> {
            put(key, v);
            applyTheme();
        }), gap(4));
    }

    private void buildHoldAnim() {
        GlassCard c = card("5  Hold animation", "Plays while you press and hold the fingerprint. 20 styles.");
        c.addView(new TileGrid(this, Fx.HOLD, 3, false, cs.holdAnim, i -> {
            put("holdAnim", i);
            preview.previewHold();
        }), gap(14));
        c.addView(new GlassSlider(this, "Hold time", 300, 2000, cs.holdMs, 1, " ms", v -> put("holdMs", v)), gap(10));
    }

    private void buildUnlockAnim() {
        GlassCard c = card("6  Unlock animation", "Plays when the phone unlocks and the icon disappears. 20 styles.");
        c.addView(new TileGrid(this, Fx.UNLOCK, 3, false, cs.unlockAnim, i -> {
            put("unlockAnim", i);
            preview.previewUnlock();
        }), gap(14));
        c.addView(new GlassSlider(this, "Duration", 200, 1500, cs.unlockMs, 1, " ms", v -> put("unlockMs", v)), gap(10));
    }

    private void buildHoldUnlock() {
        GlassCard c = card("7  Hold to unlock", "Hold the icon on the lock screen. WelqPrint plays the animation "
                + "and asks Android to dismiss the lock screen.");
        c.addView(new GlassToggle(this, "Hold the icon to unlock", "Needs Shizuku. Without it, a swipe-up gesture is used.",
                cs.hold, on -> putB("hold", on)), gap(10));
        c.addView(new GlassToggle(this, "Haptic feedback", "A short buzz when the hold completes.",
                cs.haptic, on -> putB("haptic", on)), gap(0));
        c.addView(new GlassToggle(this, "Hide over the passcode screen",
                "The icon disappears when the PIN or pattern screen opens.", cs.hideBouncer,
                on -> putB("hideBouncer", on)), gap(0));
        shzStatus = Ui.text(this, "", 14f, 0xFFFFFFFF, Ui.MED);
        c.addView(shzStatus, gap(12));
        c.addView(new GlassButton(this, "Allow WelqPrint in Shizuku", false, v -> requestShizuku()), gap(10));
        c.addView(Ui.text(this, "Debug", 13f, 0xFF9CC8FF, Ui.MED), gap(16));
        diagTv = Ui.text(this, "", 12.5f, Ui.SUB, Typeface.DEFAULT);
        diagTv.setLineSpacing(0f, 1.15f);
        c.addView(diagTv, gap(4));
        c.addView(Ui.text(this, "Important: with a PIN, pattern or password, holding only opens the passcode screen. "
                + "WelqPrint cannot bypass your security. With no lock or swipe-only, it unlocks the phone.",
                12.5f, 0x99FFFFFF, Typeface.DEFAULT), gap(12));
    }

    // ------------------------------------------------------------ settings helpers
    private void put(String k, int v) {
        sp.edit().putInt(k, v).apply();
        reload();
    }

    private void putB(String k, boolean v) {
        sp.edit().putBoolean(k, v).apply();
        reload();
    }

    private void reload() {
        cs = Cfg.load(this);
        preview.setConfig(cs, cs.custom ? customBm : null);
        if (iconGrid != null) iconGrid.select(cs.custom ? -1 : cs.icon);
        if (customNote != null)
            customNote.setText(cs.custom ? "Using your imported PNG. Tap a built-in icon to switch back." : "");
    }

    private void applyTheme() {
        bg.setBlobColors(cs.cHold, cs.cGlow, cs.cUnlock);
    }

    private void loadCustom() {
        File f = new File(getFilesDir(), "custom.png");
        customBm = f.exists() ? BitmapFactory.decodeFile(f.getPath()) : null;
    }

    // ------------------------------------------------------------ status
    private void refreshDiag() {
        if (diagTv == null) return;
        String t = "Touches on the ring: " + Cfg.touches + "   |   Holds finished: " + Cfg.holds + "\n" + Cfg.diag;
        if (!t.contentEquals(diagTv.getText())) diagTv.setText(t);
    }

    private void updateStatus() {
        boolean on = a11yEnabled();
        Ui.pill(a11yPill, on ? "Accessibility ON" : "Accessibility OFF", on ? 0xFF3DDC84 : 0xFFFF6B6B);
        String s;
        int col;
        try {
            if (Shizuku.isPreV11() || !Shizuku.pingBinder()) { s = "Shizuku not running"; col = 0xFFFFB347; }
            else if (Shizuku.checkSelfPermission() == PackageManager.PERMISSION_GRANTED) {
                s = "Shizuku ready";
                col = 0xFF3DDC84;
            } else { s = "Shizuku needs permission"; col = 0xFFFFB347; }
        } catch (Throwable t) {
            s = "Shizuku not running";
            col = 0xFFFFB347;
        }
        Ui.pill(shzPill, s, col);
        if (shzStatus != null) {
            shzStatus.setText(s);
            shzStatus.setTextColor(col);
        }
        refreshDiag();
    }

    private boolean a11yEnabled() {
        String en = Settings.Secure.getString(getContentResolver(), Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES);
        if (en == null) return false;
        ComponentName cn = new ComponentName(this, RingService.class);
        String l = en.toLowerCase();
        return l.contains(cn.flattenToString().toLowerCase()) || l.contains(cn.flattenToShortString().toLowerCase());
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

    // ------------------------------------------------------------ PNG import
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
            customBm = bm;
            sp.edit().putBoolean("custom", true).commit();
            reload();
        } catch (Exception e) {
            toast("Import failed: " + e.getMessage());
        }
    }

    private String versionName() {
        try {
            return getPackageManager().getPackageInfo(getPackageName(), 0).versionName;
        } catch (Exception e) {
            return "2.0";
        }
    }

    private void toast(String m) {
        runOnUiThread(() -> Toast.makeText(this, m, Toast.LENGTH_LONG).show());
    }
}
