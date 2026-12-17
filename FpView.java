package com.welqprint.app;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RadialGradient;
import android.graphics.RectF;
import android.graphics.Shader;
import android.view.HapticFeedbackConstants;
import android.view.MotionEvent;
import android.view.View;
import android.view.animation.LinearInterpolator;

/**
 * The fingerprint: icon + glow + glass disc + hold animation + unlock animation.
 * Hardware drawn, no allocation per frame.
 */
final class FpView extends View {
    interface Listener {
        void onHoldDone();

        void onUnlockEnd();
    }

    static final float AREA = 2.6f; // view side = icon size * AREA (room for the effects)

    private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint glowP = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint discP = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint rimP = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path clipPath = new Path();
    private final RectF rect = new RectF();
    private final Fx.St st = new Fx.St();
    private final float d;

    private Cfg.S c = new Cfg.S();
    private Bitmap bm;
    private Shader glowSh, discSh, rimSh;
    private float shR = -1f;
    private int shGlow;
    private float R, sw;

    float holdP = 0f;
    float unlockP = -1f;
    Listener listener;
    boolean demo;

    private ValueAnimator holdA, backA, unlockA;

    FpView(Context ctx) {
        super(ctx);
        d = ctx.getResources().getDisplayMetrics().density;
        rimP.setStyle(Paint.Style.STROKE);
    }

    void setConfig(Cfg.S s, Bitmap b) {
        c = s;
        bm = b;
        shR = -1f;
        requestLayout();
        invalidate();
    }

    @Override
    protected void onMeasure(int ws, int hs) {
        int side = Math.round(c.size * d * AREA);
        setMeasuredDimension(resolveSize(side, ws), resolveSize(side, hs));
    }

    // ------------------------------------------------------------ animation control
    void startHold() {
        if (unlockP >= 0f) return;
        if (backA != null) backA.cancel();
        if (holdA != null) holdA.cancel();
        final ValueAnimator a = ValueAnimator.ofFloat(holdP, 1f);
        a.setDuration(Math.max(1L, (long) (c.holdMs * (1f - holdP))));
        a.setInterpolator(new LinearInterpolator());
        a.addUpdateListener(x -> {
            holdP = (Float) x.getAnimatedValue();
            invalidate();
        });
        a.addListener(new AnimatorListenerAdapter() {
            private boolean cancelled;

            @Override public void onAnimationCancel(Animator an) { cancelled = true; }

            @Override public void onAnimationEnd(Animator an) {
                if (cancelled) return;
                holdP = 1f;
                invalidate();
                if (demo) {
                    performHapticFeedback(HapticFeedbackConstants.LONG_PRESS);
                    playUnlock();
                }
                if (listener != null) listener.onHoldDone();
            }
        });
        holdA = a;
        a.start();
    }

    void cancelHold() {
        if (holdA != null) holdA.cancel();
        if (unlockP >= 0f || holdP <= 0f) return;
        if (backA != null) backA.cancel();
        final ValueAnimator b = ValueAnimator.ofFloat(holdP, 0f);
        b.setDuration((long) (260 * holdP) + 1L);
        b.setInterpolator(new LinearInterpolator());
        b.addUpdateListener(x -> {
            holdP = (Float) x.getAnimatedValue();
            invalidate();
        });
        backA = b;
        b.start();
    }

    void playUnlock() {
        if (unlockA != null) unlockA.cancel();
        if (holdA != null) holdA.cancel();
        if (backA != null) backA.cancel();
        unlockP = 0f;
        final ValueAnimator a = ValueAnimator.ofFloat(0f, 1f);
        a.setDuration(Math.max(1, c.unlockMs));
        a.setInterpolator(new LinearInterpolator());
        a.addUpdateListener(x -> {
            unlockP = (Float) x.getAnimatedValue();
            invalidate();
        });
        a.addListener(new AnimatorListenerAdapter() {
            private boolean cancelled;

            @Override public void onAnimationCancel(Animator an) { cancelled = true; }

            @Override public void onAnimationEnd(Animator an) {
                if (cancelled) return;
                unlockP = 1f;
                invalidate();
                if (listener != null) listener.onUnlockEnd();
                if (demo) postDelayed(FpView.this::reset, 700);
            }
        });
        unlockA = a;
        a.start();
    }

    /** Back to the idle icon. */
    void reset() {
        if (holdA != null) holdA.cancel();
        if (backA != null) backA.cancel();
        if (unlockA != null) unlockA.cancel();
        holdP = 0f;
        unlockP = -1f;
        invalidate();
    }

    /** Preview helpers used by the app. */
    void previewHold() {
        reset();
        startHold();
    }

    void previewUnlock() {
        reset();
        playUnlock();
    }

    @Override
    protected void onDetachedFromWindow() {
        if (holdA != null) holdA.cancel();
        if (backA != null) backA.cancel();
        if (unlockA != null) unlockA.cancel();
        super.onDetachedFromWindow();
    }

    @Override
    public boolean onTouchEvent(MotionEvent e) {
        if (!demo) return super.onTouchEvent(e);
        switch (e.getActionMasked()) {
            case MotionEvent.ACTION_DOWN: {
                float dx = e.getX() - getWidth() / 2f, dy = e.getY() - getHeight() / 2f;
                float lim = Math.max(R * 1.7f, 40f * d);
                if (dx * dx + dy * dy > lim * lim) return false;
                if (getParent() != null) getParent().requestDisallowInterceptTouchEvent(true);
                if (unlockP < 0f) startHold();
                return true;
            }
            case MotionEvent.ACTION_UP:
            case MotionEvent.ACTION_CANCEL:
                cancelHold();
                return true;
            default:
                return true;
        }
    }

    // ------------------------------------------------------------ drawing
    private void ensureShaders() {
        if (shR == R && shGlow == c.cGlow && glowSh != null) return;
        shR = R;
        shGlow = c.cGlow;
        glowSh = new RadialGradient(0f, 0f, Math.max(1f, R * 2.1f),
                new int[]{Fx.al(c.cGlow, 0.95f), Fx.al(c.cGlow, 0.35f), 0},
                new float[]{0f, 0.45f, 1f}, Shader.TileMode.CLAMP);
        discSh = new LinearGradient(0f, -R * 1.2f, 0f, R * 1.2f,
                0x55FFFFFF, 0x14FFFFFF, Shader.TileMode.CLAMP);
        rimSh = new LinearGradient(-R, -R, R, R,
                new int[]{0xCCFFFFFF, 0x14FFFFFF, 0x66FFFFFF}, null, Shader.TileMode.CLAMP);
    }

    /** Draws only the icon (built-in or imported) in the current local coordinates. */
    void drawIcon(Canvas cv, float alpha, float scale) {
        float a = Fx.cl(alpha) * c.opacity / 100f;
        if (a <= 0f) return;
        cv.save();
        if (scale != 1f) cv.scale(scale, scale);
        if (bm != null && c.custom) {
            p.setStyle(Paint.Style.FILL);
            p.setColor(0xFFFFFFFF);
            p.setAlpha(Math.round(255f * a));
            rect.set(-R, -R, R, R);
            cv.drawBitmap(bm, null, rect, p);
        } else {
            Icons.draw(cv, c.icon, R * 0.92f, sw, Fx.al(c.cIcon, a), p);
        }
        cv.restore();
    }

    @Override
    protected void onDraw(Canvas cv) {
        float w = getWidth(), h = getHeight();
        float iconPx = c.size * d;
        float unit = Math.min(1f, Math.min(w, h) / (iconPx * AREA));
        R = iconPx * 0.5f * unit;
        sw = Math.max(1f, c.stroke10 / 10f * d) * unit;
        ensureShaders();

        float base = c.opacity / 100f;
        st.reset();
        cv.save();
        cv.translate(w / 2f, h / 2f);

        // 1. animations (they may change the icon transform and draw their own effects)
        if (holdP > 0f && unlockP < 0f) Fx.hold(c.holdAnim, cv, this, R, sw, holdP, c.cHold, st);
        if (unlockP >= 0f) Fx.unlock(c.unlockAnim, cv, this, R, sw, unlockP, c.cUnlock, st);

        // 2. glow
        float ga = c.glow / 100f;
        if (ga > 0f && st.a > 0.01f) {
            glowP.setShader(glowSh);
            glowP.setAlpha(Math.round(255f * Fx.cl(ga * st.a * base * (1f + 0.6f * holdP))));
            cv.save();
            cv.translate(st.tx, st.ty);
            cv.scale(st.s, st.s);
            cv.drawCircle(0f, 0f, R * 2.1f, glowP);
            cv.restore();
        }

        // 3. liquid glass disc
        if (c.disc && st.a > 0.01f) {
            cv.save();
            cv.translate(st.tx, st.ty);
            cv.scale(st.s, st.s);
            discP.setStyle(Paint.Style.FILL);
            discP.setShader(discSh);
            discP.setAlpha(Math.round(255f * st.a * base));
            cv.drawCircle(0f, 0f, R * 1.16f, discP);
            rimP.setShader(rimSh);
            rimP.setStrokeWidth(Math.max(1f, 1.3f * d * unit));
            rimP.setAlpha(Math.round(255f * st.a * base));
            cv.drawCircle(0f, 0f, R * 1.16f, rimP);
            cv.restore();
        }

        // 4. icon
        if (st.a > 0.01f) {
            cv.save();
            cv.translate(st.tx, st.ty);
            if (st.rot != 0f) cv.rotate(st.rot);
            if (st.s != 1f) cv.scale(st.s, st.s);
            if (st.clip >= 0f) {
                clipPath.reset();
                clipPath.addCircle(0f, 0f, st.clip, Path.Direction.CW);
                cv.clipPath(clipPath);
            }
            drawIcon(cv, st.a, 1f);
            cv.restore();
        }
        cv.restore();
    }
}
