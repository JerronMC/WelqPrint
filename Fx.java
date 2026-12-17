package com.welqprint.app;

import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PathMeasure;
import android.graphics.RectF;

/** 20 hold animations and 20 unlock animations, all drawn in code. Nothing is allocated per frame. */
final class Fx {
    static final String[] HOLD = {
            "Sweep", "Twin Sweep", "Fill Disc", "Pulse Rings", "Segments", "Orbit Dots", "Comet",
            "Scan Line", "Ripple", "Breathe", "Radar", "Helix", "Frame", "Converge", "Squeeze",
            "Ticks", "Liquid Fill", "Heartbeat", "Bars", "Spiral"};
    static final String[] UNLOCK = {
            "Fade", "Zoom Out", "Shrink", "Burst Ring", "Shockwave", "Checkmark", "Particles",
            "Spin Out", "Slide Down", "Float Up", "Dissolve", "Ripples", "Flash", "Padlock", "Iris",
            "Echo", "Sparkles", "Circle Wipe", "Pop", "Droplet"};

    /** Transform applied to the icon by the running animation. */
    static final class St {
        float a = 1f, s = 1f, rot, tx, ty, clip = -1f;

        void reset() { a = 1f; s = 1f; rot = 0f; tx = 0f; ty = 0f; clip = -1f; }
    }

    private static final Paint P = new Paint(Paint.ANTI_ALIAS_FLAG);
    private static final RectF RF = new RectF();
    private static final Path PA = new Path(), PB = new Path();
    private static final PathMeasure PM = new PathMeasure();

    // ---------------------------------------------------------------- helpers
    static float cl(float v) { return v < 0f ? 0f : (v > 1f ? 1f : v); }

    static float ease(float t) { t = cl(t); return t * t * (3f - 2f * t); }

    static float outC(float t) { t = cl(t); float k = 1f - t; return 1f - k * k * k; }

    private static float frac(float x) { return x - (float) Math.floor(x); }

    static int al(int col, float a) {
        int A = Math.round(Color.alpha(col) * cl(a));
        return (col & 0x00FFFFFF) | (A << 24);
    }

    private static void ring(Canvas c, float r, float w, int col) {
        if (r <= 0f || Color.alpha(col) == 0) return;
        P.setStyle(Paint.Style.STROKE);
        P.setStrokeWidth(Math.max(0.5f, w));
        P.setColor(col);
        c.drawCircle(0f, 0f, r, P);
    }

    private static void arc(Canvas c, float r, float a0, float sweep, float w, int col) {
        if (Color.alpha(col) == 0) return;
        P.setStyle(Paint.Style.STROKE);
        P.setStrokeCap(Paint.Cap.ROUND);
        P.setStrokeWidth(Math.max(0.5f, w));
        P.setColor(col);
        RF.set(-r, -r, r, r);
        c.drawArc(RF, a0, sweep, false, P);
    }

    private static void wedge(Canvas c, float r, float a0, float sweep, int col) {
        P.setStyle(Paint.Style.FILL);
        P.setColor(col);
        RF.set(-r, -r, r, r);
        c.drawArc(RF, a0, sweep, true, P);
    }

    private static void dot(Canvas c, float x, float y, float r, int col) {
        if (r <= 0f || Color.alpha(col) == 0) return;
        P.setStyle(Paint.Style.FILL);
        P.setColor(col);
        c.drawCircle(x, y, r, P);
    }

    private static void fillC(Canvas c, float r, int col) {
        dot(c, 0f, 0f, r, col);
    }

    private static void line(Canvas c, float x1, float y1, float x2, float y2, float w, int col) {
        P.setStyle(Paint.Style.STROKE);
        P.setStrokeCap(Paint.Cap.ROUND);
        P.setStrokeWidth(Math.max(0.5f, w));
        P.setColor(col);
        c.drawLine(x1, y1, x2, y2, P);
    }

    private static void star(Canvas c, float x, float y, float r, int col) {
        if (r <= 0f) return;
        PA.reset();
        PA.moveTo(x, y - r);
        PA.quadTo(x, y, x + r, y);
        PA.quadTo(x, y, x, y + r);
        PA.quadTo(x, y, x - r, y);
        PA.quadTo(x, y, x, y - r);
        PA.close();
        P.setStyle(Paint.Style.FILL);
        P.setColor(col);
        c.drawPath(PA, P);
    }

    private static float cos(float deg) { return (float) Math.cos(Math.toRadians(deg)); }

    private static float sin(float deg) { return (float) Math.sin(Math.toRadians(deg)); }

    // ---------------------------------------------------------------- hold animations
    /** p = hold progress 0..1. Draws around the icon; may change the icon transform. */
    static void hold(int id, Canvas c, FpView v, float R, float sw, float p, int ac, St st) {
        if (p <= 0f) return;
        float rr = R * 1.32f;
        float w = Math.max(sw * 0.8f, 2f);
        switch (id) {
            case 0: // Sweep
                ring(c, rr, w * 0.5f, al(ac, 0.22f));
                arc(c, rr, -90f, 360f * p, w, ac);
                break;
            case 1: // Twin Sweep
                ring(c, rr, w * 0.5f, al(ac, 0.22f));
                arc(c, rr, -90f, 180f * p, w, ac);
                arc(c, rr, -90f, -180f * p, w, ac);
                break;
            case 2: // Fill Disc
                fillC(c, R * 1.18f * ease(p), al(ac, 0.38f));
                ring(c, R * 1.18f, w * 0.5f, al(ac, 0.5f * p));
                break;
            case 3: // Pulse Rings
                for (int i = 0; i < 3; i++) {
                    float f = (p * 2.5f + i / 3f) % 1f;
                    ring(c, R * (1f + 0.9f * f), w * 0.7f * (1f - f) + 1f, al(ac, (1f - f) * cl(p * 3f)));
                }
                break;
            case 4: { // Segments
                int n = 24, lit = (int) (p * n);
                float step = 360f / n;
                for (int i = 0; i < n; i++)
                    arc(c, rr, -90f + i * step + 2f, step - 5f, w, i <= lit ? ac : al(ac, 0.18f));
                break;
            }
            case 5: { // Orbit Dots
                int n = 16, lit = (int) (p * n);
                for (int i = 0; i < n; i++) {
                    float a = -90f + i * 360f / n;
                    boolean on = i <= lit;
                    float rad = on ? (i == lit ? w * 1.1f : w * 0.75f) : w * 0.5f;
                    dot(c, rr * cos(a), rr * sin(a), rad, on ? ac : al(ac, 0.22f));
                }
                break;
            }
            case 6: { // Comet
                ring(c, rr, w * 0.4f, al(ac, 0.15f));
                float head = -90f + 720f * p;
                for (int k = 0; k < 8; k++) arc(c, rr, head - (k + 1) * 14f, 14.6f, w, al(ac, 1f - k / 8f));
                break;
            }
            case 7: { // Scan Line
                float rc = R * 1.15f;
                c.save();
                PA.reset();
                PA.addCircle(0f, 0f, rc, Path.Direction.CW);
                c.clipPath(PA);
                float y = -rc + 2f * rc * p;
                P.setStyle(Paint.Style.FILL);
                P.setColor(al(ac, 0.16f));
                c.drawRect(-rc, -rc, rc, y, P);
                line(c, -rc, y, rc, y, w, ac);
                c.restore();
                ring(c, rc, w * 0.4f, al(ac, 0.35f));
                break;
            }
            case 8: // Ripple
                for (int i = 0; i < 2; i++) {
                    float f = (p * 2f + i * 0.5f) % 1f;
                    ring(c, R * (1f + 0.8f * outC(f)), w * 0.8f, al(ac, 1f - f));
                }
                arc(c, R * 1.12f, -90f, 360f * p, w * 0.5f, al(ac, 0.8f));
                break;
            case 9: { // Breathe
                float k = (float) Math.sin(p * Math.PI * 6.0);
                fillC(c, R * (1.2f + 0.15f * k), al(ac, 0.22f * p));
                ring(c, R * 1.22f, w * 0.6f, al(ac, 0.6f * p));
                break;
            }
            case 10: { // Radar
                float head = -90f + 720f * p;
                for (int k = 0; k < 10; k++) wedge(c, rr, head - (k + 1) * 9f, 9.6f, al(ac, 0.38f * (1f - k / 10f)));
                ring(c, rr, w * 0.5f, al(ac, 0.5f));
                break;
            }
            case 11: { // Helix
                float ang = 540f * p;
                ring(c, rr, w * 0.35f, al(ac, 0.15f * p));
                arc(c, rr, ang, 80f, w, ac);
                arc(c, rr * 0.9f, ang + 180f, 80f, w, al(ac, 0.8f));
                arc(c, rr * 1.1f, -ang, 60f, w * 0.7f, al(ac, 0.6f));
                break;
            }
            case 12: { // Frame (rounded square progress)
                float h = R * 1.2f;
                PA.reset();
                RF.set(-h, -h, h, h);
                PA.addRoundRect(RF, h * 0.45f, h * 0.45f, Path.Direction.CW);
                P.setStyle(Paint.Style.STROKE);
                P.setStrokeWidth(w * 0.5f);
                P.setColor(al(ac, 0.2f));
                c.drawPath(PA, P);
                PM.setPath(PA, false);
                PB.reset();
                PM.getSegment(0f, PM.getLength() * p, PB, true);
                P.setStrokeCap(Paint.Cap.ROUND);
                P.setStrokeWidth(w);
                P.setColor(ac);
                c.drawPath(PB, P);
                break;
            }
            case 13: { // Converge
                for (int i = 0; i < 14; i++) {
                    float a = i * 360f / 14f + 10f;
                    float dist = R * (2.2f - 1.0f * ease(p));
                    dot(c, dist * cos(a), dist * sin(a), w * 0.7f, al(ac, p));
                }
                break;
            }
            case 14: // Squeeze
                st.s = 1f - 0.16f * ease(p);
                ring(c, R * (1.55f - 0.25f * p), w * 0.6f, al(ac, 0.9f * p));
                arc(c, rr, -90f, 360f * p, w * 0.5f, al(ac, 0.7f));
                break;
            case 15: { // Ticks
                int n = 36, lit = (int) (p * n);
                for (int i = 0; i < n; i++) {
                    float a = -90f + i * 10f;
                    float in = R * 1.22f, out = i <= lit ? R * 1.5f : R * 1.32f;
                    line(c, in * cos(a), in * sin(a), out * cos(a), out * sin(a), w * 0.5f,
                            i <= lit ? ac : al(ac, 0.2f));
                }
                break;
            }
            case 16: { // Liquid Fill
                float rc = R * 1.2f;
                c.save();
                PA.reset();
                PA.addCircle(0f, 0f, rc, Path.Direction.CW);
                c.clipPath(PA);
                float level = rc - 2f * rc * p;
                PB.reset();
                PB.moveTo(-rc * 1.1f, rc * 1.2f);
                for (int i = 0; i <= 12; i++) {
                    float x = -rc * 1.1f + (2.2f * rc) * i / 12f;
                    PB.lineTo(x, level + 0.07f * R * (float) Math.sin(x / R * 5f + p * 18f));
                }
                PB.lineTo(rc * 1.1f, rc * 1.2f);
                PB.close();
                P.setStyle(Paint.Style.FILL);
                P.setColor(al(ac, 0.5f));
                c.drawPath(PB, P);
                c.restore();
                ring(c, rc, w * 0.5f, al(ac, 0.5f));
                break;
            }
            case 17: { // Heartbeat
                float b = (float) Math.abs(Math.sin(p * Math.PI * 5.0));
                st.s = 1f + 0.07f * b;
                ring(c, rr * (1f + 0.04f * b), w * 0.7f, al(ac, 0.5f + 0.5f * b));
                arc(c, rr, -90f, 360f * p, w * 0.5f, ac);
                break;
            }
            case 18: { // Bars
                int n = 40;
                float lit = p * n;
                for (int i = 0; i < n; i++) {
                    float a = -90f + i * 360f / n;
                    float hgt = R * (0.1f + 0.2f * (float) Math.abs(Math.sin(i * 0.8f + p * 14f)));
                    float r1 = R * 1.25f, r2 = r1 + hgt;
                    line(c, r1 * cos(a), r1 * sin(a), r2 * cos(a), r2 * sin(a), w * 0.5f,
                            i < lit ? ac : al(ac, 0.15f));
                }
                break;
            }
            default: { // Spiral
                int total = 90, n = (int) (total * p);
                PA.reset();
                for (int i = 0; i <= n; i++) {
                    float t = i / (float) total;
                    float r = R * (1.05f + 0.65f * t);
                    float a = (float) (t * Math.PI * 4.0 - Math.PI / 2.0);
                    float x = r * (float) Math.cos(a), y = r * (float) Math.sin(a);
                    if (i == 0) PA.moveTo(x, y); else PA.lineTo(x, y);
                }
                P.setStyle(Paint.Style.STROKE);
                P.setStrokeCap(Paint.Cap.ROUND);
                P.setStrokeWidth(w * 0.8f);
                P.setColor(ac);
                c.drawPath(PA, P);
                break;
            }
        }
    }

    // ---------------------------------------------------------------- unlock animations
    /** u = unlock progress 0..1. At u = 1 nothing may remain visible. */
    static void unlock(int id, Canvas c, FpView v, float R, float sw, float u, int sc, St st) {
        float w = Math.max(sw * 0.8f, 2f);
        switch (id) {
            case 0: // Fade
                st.a = 1f - ease(u);
                break;
            case 1: // Zoom Out
                st.s = 1f + 0.9f * ease(u);
                st.a = 1f - ease(u);
                break;
            case 2: // Shrink
                st.s = 1f - ease(u);
                st.a = 1f - ease(u);
                break;
            case 3: // Burst Ring
                st.a = 1f - ease(u * 2.2f);
                ring(c, R * (1f + 1.3f * outC(u)), w * (1f - 0.7f * u), al(sc, 1f - u));
                break;
            case 4: // Shockwave
                st.a = 1f - ease(u * 2f);
                for (int i = 0; i < 3; i++) {
                    float f = (u - i * 0.14f) / 0.7f;
                    if (f > 0f && f < 1f) ring(c, R * (0.9f + 1.6f * outC(f)), w * (1f - 0.6f * f), al(sc, 1f - f));
                }
                break;
            case 5: { // Checkmark
                st.a = 1f - ease(u * 4f);
                float g = ease((u - 0.12f) / 0.45f);
                float fade = 1f - ease((u - 0.72f) / 0.28f);
                ring(c, R * 0.95f * (0.8f + 0.2f * outC(u * 3f)), w, al(sc, fade * cl(u * 5f)));
                PA.reset();
                PA.moveTo(-0.38f * R, 0.02f * R);
                PA.lineTo(-0.10f * R, 0.30f * R);
                PA.lineTo(0.42f * R, -0.28f * R);
                PM.setPath(PA, false);
                PB.reset();
                PM.getSegment(0f, PM.getLength() * g, PB, true);
                P.setStyle(Paint.Style.STROKE);
                P.setStrokeCap(Paint.Cap.ROUND);
                P.setStrokeJoin(Paint.Join.ROUND);
                P.setStrokeWidth(w * 1.4f);
                P.setColor(al(sc, fade));
                c.drawPath(PB, P);
                break;
            }
            case 6: { // Particles
                st.a = 1f - ease(u * 2.5f);
                st.s = 1f + 0.2f * u;
                for (int i = 0; i < 16; i++) {
                    float a = i * 22.5f + (i % 2) * 11f;
                    float dist = R * (0.7f + 1.7f * outC(u) * (0.75f + 0.125f * (i % 3)));
                    dot(c, dist * cos(a), dist * sin(a), w * 0.9f * (1f - u) + 0.5f, al(sc, 1f - u));
                }
                break;
            }
            case 7: // Spin Out
                st.rot = 360f * ease(u);
                st.s = 1f - ease(u);
                st.a = 1f - ease(u);
                break;
            case 8: // Slide Down
                st.ty = R * 2.4f * ease(u);
                st.a = 1f - ease(u);
                break;
            case 9: // Float Up
                st.ty = -R * 2.4f * ease(u);
                st.a = 1f - ease(u);
                break;
            case 10: { // Dissolve
                st.s = 1f + 0.12f * u;
                st.a = 1f - ease(u);
                for (int i = 0; i < 24; i++) {
                    float a = i * 137.5f;
                    float dist = R * (0.3f + 0.9f * frac(i * 0.37f))
                            + R * ease(u) * (0.4f + frac(i * 0.61f));
                    dot(c, dist * cos(a), dist * sin(a), w * 0.7f * (1f - u) + 0.5f, al(sc, (1f - u) * 0.9f));
                }
                break;
            }
            case 11: // Ripples
                st.s = 1f + 0.1f * u;
                st.a = 1f - ease(u);
                for (int i = 0; i < 2; i++) {
                    float f = (u - i * 0.25f) / 0.75f;
                    if (f > 0f && f < 1f) ring(c, R * (1f + 1.0f * outC(f)), w * 0.6f, al(sc, (1f - f) * 0.9f));
                }
                break;
            case 12: // Flash
                st.a = 1f - ease(u * 1.6f);
                fillC(c, R * (1.1f + 0.7f * outC(u)), al(sc, 0.6f * (1f - u)));
                break;
            case 13: { // Padlock
                st.a = 1f - ease(u * 5f);
                float app = ease((u - 0.05f) / 0.2f);
                float open = ease((u - 0.3f) / 0.3f);
                float fade = 1f - ease((u - 0.75f) / 0.25f);
                int col = al(sc, app * fade);
                if (app > 0f && fade > 0f) {
                    float bw = R * 0.5f, bt = R * 0.05f, bb = R * 0.7f;
                    P.setStyle(Paint.Style.FILL);
                    P.setColor(col);
                    RF.set(-bw, bt, bw, bb);
                    c.drawRoundRect(RF, R * 0.12f, R * 0.12f, P);
                    c.save();
                    c.translate(0.3f * R, bt);
                    c.rotate(-38f * open);
                    c.translate(-0.3f * R, -bt);
                    PA.reset();
                    PA.moveTo(-0.3f * R, bt);
                    PA.lineTo(-0.3f * R, -0.28f * R);
                    RF.set(-0.3f * R, -0.58f * R, 0.3f * R, 0.02f * R);
                    PA.arcTo(RF, 180f, 180f, false);
                    PA.lineTo(0.3f * R, bt);
                    P.setStyle(Paint.Style.STROKE);
                    P.setStrokeCap(Paint.Cap.ROUND);
                    P.setStrokeJoin(Paint.Join.ROUND);
                    P.setStrokeWidth(w * 1.3f);
                    c.drawPath(PA, P);
                    c.restore();
                }
                break;
            }
            case 14: { // Iris
                float k = ease(u * 2f);
                st.s = 1f - k;
                st.a = 1f - k;
                ring(c, R * 1.6f * (1f - ease(u)), w, al(sc, 1f - u * 0.5f));
                if (u > 0.7f) fillC(c, R * 0.3f * (1f - (u - 0.7f) / 0.3f), al(sc, 1f - (u - 0.7f) / 0.3f));
                break;
            }
            case 15: { // Echo
                st.a = 1f - ease(u);
                float f = ease(u);
                for (int k = 3; k >= 1; k--)
                    v.drawIcon(c, (1f - u) * 0.18f * (4 - k), 1f + 0.22f * k * f);
                break;
            }
            case 16: { // Sparkles
                st.a = 1f - ease(u * 1.8f);
                for (int i = 0; i < 6; i++) {
                    float f = cl((u - i * 0.06f) / 0.7f);
                    float s = (float) Math.sin(Math.PI * f);
                    float a = i * 60f + 15f;
                    float dist = R * (1.0f + 0.5f * (i % 2));
                    star(c, dist * cos(a), dist * sin(a), R * 0.28f * s, al(sc, s));
                }
                break;
            }
            case 17: // Circle Wipe
                st.clip = R * 1.25f * (1f - ease(u));
                if (st.clip > 0f) ring(c, st.clip, w * 0.6f, al(sc, 0.7f * (1f - u)));
                break;
            case 18: { // Pop
                if (u < 0.35f) {
                    st.s = 1f + 0.3f * ease(u / 0.35f);
                } else {
                    float k = ease((u - 0.35f) / 0.65f);
                    st.s = 1.3f * (1f - k);
                    st.a = 1f - k;
                }
                ring(c, R * (1.1f + 0.8f * outC(u)), w * 0.8f * (1f - u), al(sc, (1f - u) * 0.8f));
                break;
            }
            default: { // Droplet
                float k1 = ease(u / 0.35f);
                st.s = 1f - 0.75f * k1;
                st.a = 1f - k1;
                float f = cl((u - 0.2f) / 0.8f);
                float y = R * 2.6f * f * f;
                float rx = R * 0.2f * (1f - 0.4f * f), ry = R * 0.32f * (1f + 0.5f * f);
                float da = cl(u / 0.2f) * (1f - ease((u - 0.7f) / 0.3f));
                P.setStyle(Paint.Style.FILL);
                P.setColor(al(sc, da));
                RF.set(-rx, y - ry, rx, y + ry);
                c.drawOval(RF, P);
                break;
            }
        }
    }
}
