package com.welqprint.app;

import android.animation.Animator;
import android.animation.ObjectAnimator;
import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.RadialGradient;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.text.Layout;
import android.text.StaticLayout;
import android.text.TextPaint;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.ArrayList;

/** Small helpers shared by the glass components. */
final class Ui {
    static final int ACC1 = 0xFF4D9BFF, ACC2 = 0xFFA06BFF;
    static final int SUB = 0xB8FFFFFF;
    static final Typeface MED = Typeface.create("sans-serif-medium", Typeface.NORMAL);
    static final Typeface LIGHT = Typeface.create("sans-serif-light", Typeface.NORMAL);
    static final Typeface BOLD = Typeface.create("sans-serif", Typeface.BOLD);

    static int dp(Context c, float v) {
        return Math.round(v * c.getResources().getDisplayMetrics().density);
    }

    static float dpf(Context c, float v) {
        return v * c.getResources().getDisplayMetrics().density;
    }

    static float sp(Context c, float v) {
        return v * c.getResources().getDisplayMetrics().scaledDensity;
    }

    static TextView text(Context c, String s, float sp, int color, Typeface tf) {
        TextView t = new TextView(c);
        t.setText(s);
        t.setTextSize(sp);
        t.setTextColor(color);
        t.setTypeface(tf);
        t.setIncludeFontPadding(false);
        return t;
    }

    static LinearLayout.LayoutParams lp(int w, int h, int l, int t, int r, int b) {
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(w, h);
        p.setMargins(l, t, r, b);
        return p;
    }

    static void pill(TextView t, String s, int color) {
        Context c = t.getContext();
        t.setText(s);
        t.setTextColor(color);
        t.setTypeface(MED);
        t.setTextSize(12f);
        t.setIncludeFontPadding(false);
        t.setPadding(dp(c, 12), dp(c, 7), dp(c, 12), dp(c, 7));
        GradientDrawable g = new GradientDrawable();
        g.setCornerRadius(dp(c, 20));
        g.setColor(Fx.al(color, 0.16f));
        g.setStroke(dp(c, 1), Fx.al(color, 0.55f));
        t.setBackground(g);
    }

    static StaticLayout layout(String s, TextPaint tp, int w) {
        return StaticLayout.Builder.obtain(s, 0, s.length(), tp, Math.max(1, w))
                .setAlignment(Layout.Alignment.ALIGN_NORMAL).build();
    }
}

// ====================================================================== background
/** Deep gradient with slowly drifting colour blobs (animated on the render thread). */
final class Bg extends FrameLayout {
    private final View[] blob = new View[3];
    private final ArrayList<Animator> anims = new ArrayList<>();

    Bg(Context c) {
        super(c);
        setBackground(new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,
                new int[]{0xFF080C1E, 0xFF120B2C, 0xFF05060F}));
        int sz = Ui.dp(c, 430);
        int[] grav = {Gravity.TOP | Gravity.START, Gravity.CENTER_VERTICAL | Gravity.END,
                Gravity.BOTTOM | Gravity.START};
        for (int i = 0; i < 3; i++) {
            blob[i] = new View(c);
            LayoutParams lp = new LayoutParams(sz, sz, grav[i]);
            if (i == 0) { lp.leftMargin = -sz / 3; lp.topMargin = -sz / 4; }
            if (i == 1) { lp.rightMargin = -sz / 2; }
            if (i == 2) { lp.leftMargin = -sz / 2; lp.bottomMargin = -sz / 4; }
            addView(blob[i], lp);
        }
        setBlobColors(0xFF4D9BFF, 0xFFA06BFF, 0xFF1FD6A0);
    }

    void setBlobColors(int a, int b, int c) {
        int[] cols = {a, b, c};
        for (int i = 0; i < 3; i++) {
            GradientDrawable g = new GradientDrawable();
            g.setGradientType(GradientDrawable.RADIAL_GRADIENT);
            g.setGradientRadius(Ui.dpf(getContext(), 215));
            g.setGradientCenter(0.5f, 0.5f);
            g.setColors(new int[]{Fx.al(cols[i], 0.50f), Fx.al(cols[i], 0f)});
            blob[i].setBackground(g);
        }
    }

    private void drift(View v, android.util.Property<View, Float> prop, float a, float b, long ms) {
        ObjectAnimator o = ObjectAnimator.ofFloat(v, prop, a, b);
        o.setDuration(ms);
        o.setRepeatCount(ValueAnimator.INFINITE);
        o.setRepeatMode(ValueAnimator.REVERSE);
        anims.add(o);
        o.start();
    }

    @Override
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        float u = Ui.dpf(getContext(), 1);
        drift(blob[0], View.TRANSLATION_X, 0, 90 * u, 11000);
        drift(blob[0], View.TRANSLATION_Y, 0, 70 * u, 13000);
        drift(blob[1], View.TRANSLATION_X, 0, -80 * u, 12000);
        drift(blob[1], View.TRANSLATION_Y, 0, 110 * u, 15000);
        drift(blob[2], View.TRANSLATION_X, 0, 100 * u, 14000);
        drift(blob[2], View.TRANSLATION_Y, 0, -90 * u, 10000);
        drift(blob[1], View.SCALE_X, 1f, 1.2f, 9000);
        drift(blob[1], View.SCALE_Y, 1f, 1.2f, 9000);
    }

    @Override
    protected void onDetachedFromWindow() {
        for (Animator a : anims) a.cancel();
        anims.clear();
        super.onDetachedFromWindow();
    }
}

// ====================================================================== card
/** Liquid-glass panel: translucent body, specular highlight and a bright gradient rim. */
final class GlassCard extends LinearLayout {
    private final Paint fill = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint hi = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint rim = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF r = new RectF();
    private final float rad, rw;

    GlassCard(Context c) {
        super(c);
        setOrientation(VERTICAL);
        setWillNotDraw(false);
        int p = Ui.dp(c, 18);
        setPadding(p, p, p, p);
        rad = Ui.dpf(c, 28);
        rw = Ui.dpf(c, 1.2f);
        rim.setStyle(Paint.Style.STROKE);
        rim.setStrokeWidth(rw);
    }

    @Override
    protected void onSizeChanged(int w, int h, int ow, int oh) {
        r.set(rw / 2f, rw / 2f, w - rw / 2f, h - rw / 2f);
        fill.setShader(new LinearGradient(0, 0, 0, h, 0x30FFFFFF, 0x0EFFFFFF, Shader.TileMode.CLAMP));
        hi.setShader(new LinearGradient(0, 0, 0, Math.max(1, h * 0.42f), 0x30FFFFFF, 0x00FFFFFF,
                Shader.TileMode.CLAMP));
        rim.setShader(new LinearGradient(0, 0, w, h,
                new int[]{0xAAFFFFFF, 0x1EFFFFFF, 0x00FFFFFF, 0x66FFFFFF},
                new float[]{0f, 0.35f, 0.7f, 1f}, Shader.TileMode.CLAMP));
    }

    @Override
    protected void onDraw(Canvas cv) {
        cv.drawRoundRect(r, rad, rad, fill);
        cv.drawRoundRect(r, rad, rad, hi);
        cv.drawRoundRect(r, rad, rad, rim);
    }
}

// ====================================================================== slider
final class GlassSlider extends View {
    interface Change { void on(int v); }

    private final String label, unit;
    private final int min, max, div;
    private final Change cb;
    private int value;
    private float grow;
    private ValueAnimator ga;

    private final Paint tp = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint track = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint fillP = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint thumb = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint glow = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF rf = new RectF();
    private final float pad, tr, th;
    private Shader glowSh;

    GlassSlider(Context c, String label, int min, int max, int value, int div, String unit, Change cb) {
        super(c);
        this.label = label;
        this.min = min;
        this.max = max;
        this.div = div;
        this.unit = unit;
        this.cb = cb;
        this.value = Math.max(min, Math.min(max, value));
        pad = Ui.dpf(c, 6);
        tr = Ui.dpf(c, 11);
        th = Ui.dpf(c, 6);
        tp.setTypeface(Ui.MED);
        track.setColor(0x33FFFFFF);
        thumb.setColor(0xFFFFFFFF);
        glowSh = new RadialGradient(0f, 0f, tr * 2.3f, 0x66FFFFFF, 0x00FFFFFF, Shader.TileMode.CLAMP);
        glow.setShader(glowSh);
    }

    void setValue(int v) {
        value = Math.max(min, Math.min(max, v));
        invalidate();
    }

    @Override
    protected void onMeasure(int ws, int hs) {
        setMeasuredDimension(MeasureSpec.getSize(ws), Ui.dp(getContext(), 64));
    }

    @Override
    protected void onSizeChanged(int w, int h, int ow, int oh) {
        fillP.setShader(new LinearGradient(pad + tr, 0, w - pad - tr, 0, Ui.ACC1, Ui.ACC2,
                Shader.TileMode.CLAMP));
    }

    private String fmt() {
        if (div == 1) return value + unit;
        return String.format(java.util.Locale.US, "%.1f%s", value / (float) div, unit);
    }

    @Override
    protected void onDraw(Canvas cv) {
        Context c = getContext();
        float w = getWidth();
        tp.setColor(0xFFFFFFFF);
        tp.setTextSize(Ui.sp(c, 14.5f));
        tp.setTextAlign(Paint.Align.LEFT);
        cv.drawText(label, pad, Ui.dpf(c, 20), tp);
        tp.setColor(0xFFBFD8FF);
        tp.setTextAlign(Paint.Align.RIGHT);
        cv.drawText(fmt(), w - pad, Ui.dpf(c, 20), tp);

        float x0 = pad + tr, x1 = w - pad - tr, cy = Ui.dpf(c, 46);
        rf.set(x0 - tr, cy - th / 2f, x1 + tr, cy + th / 2f);
        cv.drawRoundRect(rf, th, th, track);
        float t = (value - min) / (float) (max - min);
        float tx = x0 + t * (x1 - x0);
        rf.set(x0 - tr, cy - th / 2f, tx, cy + th / 2f);
        cv.drawRoundRect(rf, th, th, fillP);

        float s = 1f + 0.18f * grow;
        cv.save();
        cv.translate(tx, cy);
        glow.setAlpha(Math.round(255 * (0.5f + 0.5f * grow)));
        cv.drawCircle(0f, 0f, tr * 2.3f, glow);
        cv.drawCircle(0f, 0f, tr * s, thumb);
        cv.restore();
    }

    private void anim(float to) {
        if (ga != null) ga.cancel();
        ga = ValueAnimator.ofFloat(grow, to);
        ga.setDuration(140);
        ga.addUpdateListener(a -> {
            grow = (Float) a.getAnimatedValue();
            invalidate();
        });
        ga.start();
    }

    private void from(float x) {
        float x0 = pad + tr, x1 = getWidth() - pad - tr;
        float t = Math.max(0f, Math.min(1f, (x - x0) / (x1 - x0)));
        int v = min + Math.round(t * (max - min));
        if (v != value) {
            value = v;
            invalidate();
            if (cb != null) cb.on(v);
        }
    }

    @Override
    public boolean onTouchEvent(MotionEvent e) {
        switch (e.getActionMasked()) {
            case MotionEvent.ACTION_DOWN:
                if (getParent() != null) getParent().requestDisallowInterceptTouchEvent(true);
                anim(1f);
                from(e.getX());
                return true;
            case MotionEvent.ACTION_MOVE:
                from(e.getX());
                return true;
            case MotionEvent.ACTION_UP:
            case MotionEvent.ACTION_CANCEL:
                anim(0f);
                return true;
            default:
                return super.onTouchEvent(e);
        }
    }
}

// ====================================================================== toggle
final class GlassToggle extends View {
    interface Change { void on(boolean b); }

    private final String title, sub;
    private final Change cb;
    private boolean on;
    private float pos;
    private ValueAnimator pa;
    private final TextPaint tpT = new TextPaint(Paint.ANTI_ALIAS_FLAG);
    private final TextPaint tpS = new TextPaint(Paint.ANTI_ALIAS_FLAG);
    private final Paint tr = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint th = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint rim = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF rf = new RectF();
    private StaticLayout lt, ls;
    private final float tw, thh;

    GlassToggle(Context c, String title, String sub, boolean on, Change cb) {
        super(c);
        this.title = title;
        this.sub = sub;
        this.on = on;
        this.pos = on ? 1f : 0f;
        this.cb = cb;
        tw = Ui.dpf(c, 52);
        thh = Ui.dpf(c, 32);
        tpT.setTypeface(Ui.MED);
        tpT.setColor(0xFFFFFFFF);
        tpT.setTextSize(Ui.sp(c, 15f));
        tpS.setTypeface(Typeface.DEFAULT);
        tpS.setColor(Ui.SUB);
        tpS.setTextSize(Ui.sp(c, 12.5f));
        th.setColor(0xFFFFFFFF);
        rim.setStyle(Paint.Style.STROKE);
        rim.setStrokeWidth(Ui.dpf(c, 1.2f));
        rim.setColor(0x55FFFFFF);
        setClickable(true);
    }

    @Override
    protected void onMeasure(int ws, int hs) {
        Context c = getContext();
        int w = MeasureSpec.getSize(ws);
        int textW = w - (int) tw - Ui.dp(c, 16);
        lt = Ui.layout(title, tpT, textW);
        ls = (sub == null || sub.isEmpty()) ? null : Ui.layout(sub, tpS, textW);
        int hh = lt.getHeight() + (ls == null ? 0 : ls.getHeight() + Ui.dp(c, 3)) + Ui.dp(c, 22);
        setMeasuredDimension(w, Math.max(Ui.dp(c, 58), hh));
    }

    @Override
    protected void onSizeChanged(int w, int h, int ow, int oh) {
        tr.setShader(new LinearGradient(w - tw, 0, w, 0, Ui.ACC1, Ui.ACC2, Shader.TileMode.CLAMP));
    }

    @Override
    protected void onDraw(Canvas cv) {
        Context c = getContext();
        float w = getWidth(), h = getHeight();
        float ch = lt.getHeight() + (ls == null ? 0 : ls.getHeight() + Ui.dpf(c, 3));
        cv.save();
        cv.translate(0f, (h - ch) / 2f);
        lt.draw(cv);
        if (ls != null) {
            cv.translate(0f, lt.getHeight() + Ui.dpf(c, 3));
            ls.draw(cv);
        }
        cv.restore();

        float x = w - tw, y = (h - thh) / 2f;
        rf.set(x, y, x + tw, y + thh);
        tr.setShader(null);
        tr.setColor(0x2EFFFFFF);
        cv.drawRoundRect(rf, thh, thh, tr);
        if (pos > 0f) {
            tr.setShader(new LinearGradient(x, 0, x + tw, 0, Ui.ACC1, Ui.ACC2, Shader.TileMode.CLAMP));
            tr.setAlpha(Math.round(255 * pos));
            cv.drawRoundRect(rf, thh, thh, tr);
        }
        cv.drawRoundRect(rf, thh, thh, rim);
        float r = thh / 2f - Ui.dpf(c, 3.5f);
        float cx = x + thh / 2f + pos * (tw - thh);
        cv.drawCircle(cx, y + thh / 2f, r, th);
    }

    @Override
    public boolean onTouchEvent(MotionEvent e) {
        if (e.getActionMasked() == MotionEvent.ACTION_UP) {
            on = !on;
            if (pa != null) pa.cancel();
            pa = ValueAnimator.ofFloat(pos, on ? 1f : 0f);
            pa.setDuration(190);
            pa.addUpdateListener(a -> {
                pos = (Float) a.getAnimatedValue();
                invalidate();
            });
            pa.start();
            performClick();
            if (cb != null) cb.on(on);
        }
        return super.onTouchEvent(e) || e.getActionMasked() == MotionEvent.ACTION_DOWN;
    }
}

// ====================================================================== button
final class GlassButton extends View {
    private String text;
    private final boolean filled;
    private final Paint fill = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint hi = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint rim = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint tp = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF rf = new RectF();
    private final float rw;

    GlassButton(Context c, String text, boolean filled, OnClickListener l) {
        super(c);
        this.text = text;
        this.filled = filled;
        rw = Ui.dpf(c, 1.2f);
        rim.setStyle(Paint.Style.STROKE);
        rim.setStrokeWidth(rw);
        tp.setTypeface(Ui.MED);
        tp.setColor(0xFFFFFFFF);
        tp.setTextAlign(Paint.Align.CENTER);
        tp.setTextSize(Ui.sp(c, 14.5f));
        setClickable(true);
        setOnClickListener(l);
    }

    void setText(String s) {
        text = s;
        invalidate();
    }

    @Override
    protected void onMeasure(int ws, int hs) {
        int want = (int) tp.measureText(text) + Ui.dp(getContext(), 44);
        setMeasuredDimension(resolveSize(want, ws), Ui.dp(getContext(), 50));
    }

    @Override
    protected void onSizeChanged(int w, int h, int ow, int oh) {
        rf.set(rw / 2f, rw / 2f, w - rw / 2f, h - rw / 2f);
        if (filled) fill.setShader(new LinearGradient(0, 0, w, h, Ui.ACC1, Ui.ACC2, Shader.TileMode.CLAMP));
        else fill.setColor(0x24FFFFFF);
        hi.setShader(new LinearGradient(0, 0, 0, h * 0.55f, 0x55FFFFFF, 0x00FFFFFF, Shader.TileMode.CLAMP));
        rim.setShader(new LinearGradient(0, 0, w, h, new int[]{0xBBFFFFFF, 0x22FFFFFF, 0x66FFFFFF}, null,
                Shader.TileMode.CLAMP));
    }

    @Override
    protected void onDraw(Canvas cv) {
        float r = rf.height() / 2f;
        cv.drawRoundRect(rf, r, r, fill);
        cv.drawRoundRect(rf, r, r, hi);
        cv.drawRoundRect(rf, r, r, rim);
        Paint.FontMetrics fm = tp.getFontMetrics();
        cv.drawText(text, getWidth() / 2f, getHeight() / 2f - (fm.ascent + fm.descent) / 2f, tp);
    }

    @Override
    public boolean onTouchEvent(MotionEvent e) {
        switch (e.getActionMasked()) {
            case MotionEvent.ACTION_DOWN:
                animate().scaleX(0.965f).scaleY(0.965f).setDuration(90).start();
                break;
            case MotionEvent.ACTION_UP:
            case MotionEvent.ACTION_CANCEL:
                animate().scaleX(1f).scaleY(1f).setDuration(160).start();
                break;
            default:
                break;
        }
        return super.onTouchEvent(e);
    }
}

// ====================================================================== colour picker
final class ColorPicker extends View {
    interface Change { void on(int color); }

    static final int[] PRESETS = {0xFFFFFFFF, 0xFF9AD0FF, 0xFF4DA3FF, 0xFF2EE6D6, 0xFF3DDC84,
            0xFFE8FF4A, 0xFFFFA63D, 0xFFFF4D5E, 0xFFFF5CC8, 0xFFA06BFF};
    private static final int[] HUES = {0xFFFF0000, 0xFFFFFF00, 0xFF00FF00, 0xFF00FFFF, 0xFF0000FF,
            0xFFFF00FF, 0xFFFF0000};

    private final Change cb;
    private int color;
    private final float[] hsv = new float[3];
    private int zone;
    private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint ring = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF rf = new RectF();
    private final float pad, pr, bh;
    private Shader hueSh, satSh;
    private float satHue = -1f;

    ColorPicker(Context c, int color, Change cb) {
        super(c);
        this.cb = cb;
        pad = Ui.dpf(c, 6);
        pr = Ui.dpf(c, 13);
        bh = Ui.dpf(c, 14);
        ring.setStyle(Paint.Style.STROKE);
        ring.setColor(0xFFFFFFFF);
        ring.setStrokeWidth(Ui.dpf(c, 2f));
        setColor(color);
    }

    void setColor(int col) {
        color = col | 0xFF000000;
        Color.colorToHSV(color, hsv);
        invalidate();
    }

    @Override
    protected void onMeasure(int ws, int hs) {
        setMeasuredDimension(MeasureSpec.getSize(ws), Ui.dp(getContext(), 112));
    }

    @Override
    protected void onSizeChanged(int w, int h, int ow, int oh) {
        hueSh = new LinearGradient(pad + bh / 2f, 0, w - pad - bh / 2f, 0, HUES, null, Shader.TileMode.CLAMP);
        satHue = -1f;
    }

    private float bx0() { return pad + bh / 2f; }

    private float bx1() { return getWidth() - pad - bh / 2f; }

    @Override
    protected void onDraw(Canvas cv) {
        Context c = getContext();
        int n = PRESETS.length;
        float px0 = pad + pr, px1 = getWidth() - pad - pr, py = Ui.dpf(c, 20);
        for (int i = 0; i < n; i++) {
            float x = px0 + i * (px1 - px0) / (n - 1);
            p.setShader(null);
            p.setStyle(Paint.Style.FILL);
            p.setColor(PRESETS[i]);
            cv.drawCircle(x, py, pr - Ui.dpf(c, 2), p);
            if ((PRESETS[i] | 0xFF000000) == color) cv.drawCircle(x, py, pr + Ui.dpf(c, 1), ring);
        }
        // hue bar
        float hy = Ui.dpf(c, 64);
        rf.set(pad, hy - bh / 2f, getWidth() - pad, hy + bh / 2f);
        p.setShader(hueSh);
        cv.drawRoundRect(rf, bh, bh, p);
        thumb(cv, bx0() + hsv[0] / 360f * (bx1() - bx0()), hy, Color.HSVToColor(new float[]{hsv[0], 1f, 1f}));
        // saturation bar
        float sy = Ui.dpf(c, 96);
        if (satHue != hsv[0]) {
            satHue = hsv[0];
            satSh = new LinearGradient(bx0(), 0, bx1(), 0, 0xFFFFFFFF,
                    Color.HSVToColor(new float[]{hsv[0], 1f, 1f}), Shader.TileMode.CLAMP);
        }
        rf.set(pad, sy - bh / 2f, getWidth() - pad, sy + bh / 2f);
        p.setShader(satSh);
        cv.drawRoundRect(rf, bh, bh, p);
        thumb(cv, bx0() + hsv[1] * (bx1() - bx0()), sy, color);
        p.setShader(null);
    }

    private void thumb(Canvas cv, float x, float y, int col) {
        p.setShader(null);
        p.setStyle(Paint.Style.FILL);
        p.setColor(col);
        cv.drawCircle(x, y, bh * 0.78f, p);
        cv.drawCircle(x, y, bh * 0.78f, ring);
    }

    private void apply(float x, float y) {
        Context c = getContext();
        if (zone == 1) {
            int n = PRESETS.length;
            float px0 = pad + pr, px1 = getWidth() - pad - pr;
            int best = 0;
            float bd = 1e9f;
            for (int i = 0; i < n; i++) {
                float dd = Math.abs(x - (px0 + i * (px1 - px0) / (n - 1)));
                if (dd < bd) { bd = dd; best = i; }
            }
            setColor(PRESETS[best]);
        } else {
            float t = Math.max(0f, Math.min(1f, (x - bx0()) / (bx1() - bx0())));
            if (zone == 2) hsv[0] = Math.min(359.9f, t * 360f);
            else hsv[1] = t;
            hsv[2] = 1f;
            color = Color.HSVToColor(0xFF, hsv);
            invalidate();
        }
        if (cb != null) cb.on(color);
    }

    @Override
    public boolean onTouchEvent(MotionEvent e) {
        Context c = getContext();
        switch (e.getActionMasked()) {
            case MotionEvent.ACTION_DOWN: {
                if (getParent() != null) getParent().requestDisallowInterceptTouchEvent(true);
                float y = e.getY();
                zone = y < Ui.dpf(c, 40) ? 1 : (y < Ui.dpf(c, 80) ? 2 : 3);
                apply(e.getX(), y);
                return true;
            }
            case MotionEvent.ACTION_MOVE:
                apply(e.getX(), e.getY());
                return true;
            default:
                return super.onTouchEvent(e);
        }
    }
}

// ====================================================================== tile grid
/** One view that draws a whole grid of tiles (icons or labelled options). Cheap to scroll. */
final class TileGrid extends View {
    interface Pick { void on(int i); }

    private final String[] names;
    private final int cols;
    private final boolean icons;
    private final Pick cb;
    private int sel;
    private final float tileH, gap, slop;
    private final Paint fill = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint rim = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint tp = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint ip = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF rf = new RectF();
    private float downX, downY;

    TileGrid(Context c, String[] names, int cols, boolean icons, int sel, Pick cb) {
        super(c);
        this.names = names;
        this.cols = cols;
        this.icons = icons;
        this.sel = sel;
        this.cb = cb;
        gap = Ui.dpf(c, 8);
        tileH = Ui.dpf(c, icons ? 82 : 54);
        slop = ViewConfiguration.get(c).getScaledTouchSlop();
        rim.setStyle(Paint.Style.STROKE);
        tp.setTextAlign(Paint.Align.CENTER);
        tp.setTypeface(Ui.MED);
    }

    void select(int i) {
        sel = i;
        invalidate();
    }

    private float tileW() { return (getWidth() - gap * (cols - 1)) / cols; }

    @Override
    protected void onMeasure(int ws, int hs) {
        int rows = (names.length + cols - 1) / cols;
        setMeasuredDimension(MeasureSpec.getSize(ws), (int) (rows * tileH + (rows - 1) * gap));
    }

    @Override
    protected void onDraw(Canvas cv) {
        Context c = getContext();
        float tw = tileW();
        for (int i = 0; i < names.length; i++) {
            int col = i % cols, row = i / cols;
            float x = col * (tw + gap), y = row * (tileH + gap);
            rf.set(x, y, x + tw, y + tileH);
            boolean s = i == sel;
            float rad = Ui.dpf(c, 18);
            fill.setColor(s ? 0x40FFFFFF : 0x16FFFFFF);
            cv.drawRoundRect(rf, rad, rad, fill);
            rim.setStrokeWidth(Ui.dpf(c, s ? 2f : 1f));
            rim.setColor(s ? 0xFF8EC2FF : 0x30FFFFFF);
            cv.drawRoundRect(rf, rad, rad, rim);
            if (icons) {
                cv.save();
                cv.translate(x + tw / 2f, y + tileH * 0.42f);
                Icons.draw(cv, i, Ui.dpf(c, 21), Ui.dpf(c, 2.1f), s ? 0xFFFFFFFF : 0xE6FFFFFF, ip);
                cv.restore();
                tp.setColor(s ? 0xFFFFFFFF : Ui.SUB);
                tp.setTextSize(Ui.sp(c, 10.5f));
                cv.drawText(names[i], x + tw / 2f, y + tileH - Ui.dpf(c, 9), tp);
            } else {
                tp.setColor(s ? 0xFF8EC2FF : 0x88FFFFFF);
                tp.setTextSize(Ui.sp(c, 10f));
                cv.drawText(String.format(java.util.Locale.US, "%02d", i + 1), x + tw / 2f,
                        y + Ui.dpf(c, 19), tp);
                tp.setColor(0xFFFFFFFF);
                float ts = 13f;
                tp.setTextSize(Ui.sp(c, ts));
                while (tp.measureText(names[i]) > tw - Ui.dpf(c, 10) && ts > 9f) {
                    ts -= 0.5f;
                    tp.setTextSize(Ui.sp(c, ts));
                }
                cv.drawText(names[i], x + tw / 2f, y + tileH - Ui.dpf(c, 14), tp);
            }
        }
    }

    @Override
    public boolean onTouchEvent(MotionEvent e) {
        switch (e.getActionMasked()) {
            case MotionEvent.ACTION_DOWN:
                downX = e.getX();
                downY = e.getY();
                return true;
            case MotionEvent.ACTION_UP: {
                float dx = e.getX() - downX, dy = e.getY() - downY;
                if (dx * dx + dy * dy > slop * slop) return true;
                float tw = tileW();
                int col = (int) (e.getX() / (tw + gap)), row = (int) (e.getY() / (tileH + gap));
                float lx = e.getX() - col * (tw + gap), ly = e.getY() - row * (tileH + gap);
                int i = row * cols + col;
                if (col < cols && lx <= tw && ly <= tileH && i >= 0 && i < names.length) {
                    sel = i;
                    invalidate();
                    performClick();
                    if (cb != null) cb.on(i);
                }
                return true;
            }
            default:
                return super.onTouchEvent(e);
        }
    }
}
