package com.welqprint.app;

import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;

/** 20 fingerprint icons drawn in code (no image files). Unit space: radius 1, centered on 0,0. */
final class Icons {
    static final String[] NAMES = {"Classic", "Ring", "Twin Ring", "Halo Dots", "Dot Print", "Whorl", "Hex Print", "Signal", "Ridges", "Radar", "Squircle", "Diamond", "Target", "Dashes", "Loops", "Waves", "Neon", "Heart", "Sunburst", "Orbit"};

    private static final Path[] S = new Path[20];
    private static final Path[] F = new Path[20];
    private static final RectF RF = new RectF();

    static void draw(Canvas c, int id, float r, float strokePx, int color, Paint p) {
        build();
        id = id < 0 ? 0 : (id > 19 ? 19 : id);
        c.save();
        c.scale(r, r);
        p.setColor(color);
        p.setStrokeCap(Paint.Cap.ROUND);
        p.setStrokeJoin(Paint.Join.ROUND);
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(strokePx / r);
        c.drawPath(S[id], p);
        p.setStyle(Paint.Style.FILL);
        c.drawPath(F[id], p);
        c.restore();
    }

    private static void build() {
        if (S[0] != null) return;
        for (int i = 0; i < 20; i++) {
            S[i] = new Path();
            F[i] = new Path();
            make(i, S[i], F[i]);
        }
    }

    private static void arc(Path s, float cx, float cy, float r, float a0, float sw) {
        RF.set(cx - r, cy - r, cx + r, cy + r);
        s.arcTo(RF, a0, sw, true);
    }

    private static void line(Path s, float x1, float y1, float x2, float y2) {
        s.moveTo(x1, y1);
        s.lineTo(x2, y2);
    }

    private static void poly(Path s, float[] v, boolean close) {
        s.moveTo(v[0], v[1]);
        for (int i = 2; i + 1 < v.length; i += 2) s.lineTo(v[i], v[i + 1]);
        if (close) s.close();
    }

    private static void make(int id, Path s, Path f) {
        switch (id) {
            case 0: i0(s, f); break;
            case 1: i1(s, f); break;
            case 2: i2(s, f); break;
            case 3: i3(s, f); break;
            case 4: i4(s, f); break;
            case 5: i5(s, f); break;
            case 6: i6(s, f); break;
            case 7: i7(s, f); break;
            case 8: i8(s, f); break;
            case 9: i9(s, f); break;
            case 10: i10(s, f); break;
            case 11: i11(s, f); break;
            case 12: i12(s, f); break;
            case 13: i13(s, f); break;
            case 14: i14(s, f); break;
            case 15: i15(s, f); break;
            case 16: i16(s, f); break;
            case 17: i17(s, f); break;
            case 18: i18(s, f); break;
            case 19: i19(s, f); break;
            default: break;
        }
    }

    // 0 Classic
    private static void i0(Path s, Path f) {
        poly(s, new float[]{-0.706f, 0.412f, -0.745f, 0.316f, -0.773f, 0.216f, -0.792f, 0.113f, -0.8f, 0.009f, -0.797f, -0.097f, -0.784f, -0.201f, -0.761f, -0.303f, -0.728f, -0.401f, -0.686f, -0.494f, -0.634f, -0.581f, -0.574f, -0.66f, -0.507f, -0.732f, -0.433f, -0.794f, -0.353f, -0.845f, -0.269f, -0.886f, -0.181f, -0.916f, -0.091f, -0.934f, 0f, -0.94f, 0.091f, -0.934f, 0.181f, -0.916f, 0.269f, -0.886f, 0.353f, -0.845f, 0.433f, -0.794f, 0.507f, -0.732f, 0.574f, -0.66f, 0.634f, -0.581f, 0.686f, -0.494f, 0.728f, -0.401f, 0.761f, -0.303f, 0.784f, -0.201f, 0.797f, -0.097f, 0.8f, 0.009f, 0.792f, 0.113f, 0.773f, 0.216f, 0.745f, 0.316f, 0.706f, 0.412f}, false);
        poly(s, new float[]{0.647f, 0.521f, 0.632f, 0.544f, 0.617f, 0.566f, 0.601f, 0.588f, 0.584f, 0.609f, 0.567f, 0.629f, 0.549f, 0.649f, 0.531f, 0.668f, 0.512f, 0.687f, 0.493f, 0.705f, 0.473f, 0.722f, 0.452f, 0.739f, 0.432f, 0.754f, 0.411f, 0.77f, 0.389f, 0.784f, 0.367f, 0.797f, 0.345f, 0.81f, 0.323f, 0.822f, 0.3f, 0.833f, 0.277f, 0.843f, 0.253f, 0.853f, 0.229f, 0.861f, 0.206f, 0.869f, 0.181f, 0.876f, 0.157f, 0.882f, 0.133f, 0.887f, 0.108f, 0.892f, 0.084f, 0.895f, 0.059f, 0.898f, 0.034f, 0.899f, 0.009f, 0.9f, -0.016f, 0.9f, -0.04f, 0.899f, -0.065f, 0.897f, -0.09f, 0.894f, -0.114f, 0.891f, -0.139f, 0.886f}, false);
        poly(s, new float[]{-0.601f, -0.272f, -0.571f, -0.354f, -0.531f, -0.43f, -0.484f, -0.501f, -0.43f, -0.565f, -0.37f, -0.621f, -0.304f, -0.668f, -0.233f, -0.705f, -0.16f, -0.733f, -0.084f, -0.75f, -0.006f, -0.756f, 0.071f, -0.751f, 0.148f, -0.736f, 0.222f, -0.71f, 0.293f, -0.674f, 0.359f, -0.629f, 0.421f, -0.575f, 0.476f, -0.512f, 0.524f, -0.442f, 0.565f, -0.366f, 0.597f, -0.285f, 0.621f, -0.2f, 0.635f, -0.113f, 0.64f, -0.024f, 0.636f, 0.065f, 0.622f, 0.153f, 0.599f, 0.238f, 0.568f, 0.32f, 0.528f, 0.396f, 0.48f, 0.467f, 0.425f, 0.53f, 0.365f, 0.585f, 0.298f, 0.631f, 0.228f, 0.668f, 0.154f, 0.694f, 0.077f, 0.711f, 0f, 0.716f}, false);
        poly(s, new float[]{-0.24f, 0.662f, -0.257f, 0.654f, -0.274f, 0.645f, -0.291f, 0.636f, -0.307f, 0.626f, -0.323f, 0.615f, -0.339f, 0.604f, -0.355f, 0.593f, -0.37f, 0.58f, -0.385f, 0.568f, -0.4f, 0.555f, -0.414f, 0.541f, -0.428f, 0.527f, -0.442f, 0.512f, -0.455f, 0.497f, -0.468f, 0.482f, -0.481f, 0.466f, -0.493f, 0.45f, -0.504f, 0.433f, -0.516f, 0.416f, -0.526f, 0.399f, -0.537f, 0.381f, -0.547f, 0.363f, -0.556f, 0.344f, -0.565f, 0.326f, -0.574f, 0.306f, -0.582f, 0.287f, -0.589f, 0.268f, -0.596f, 0.248f, -0.603f, 0.228f, -0.609f, 0.207f, -0.614f, 0.187f, -0.619f, 0.166f, -0.624f, 0.146f, -0.628f, 0.125f, -0.631f, 0.104f, -0.634f, 0.082f}, false);
        poly(s, new float[]{-0.368f, 0.335f, -0.402f, 0.281f, -0.431f, 0.223f, -0.453f, 0.161f, -0.469f, 0.097f, -0.478f, 0.031f, -0.48f, -0.036f, -0.475f, -0.103f, -0.462f, -0.168f, -0.443f, -0.231f, -0.418f, -0.291f, -0.386f, -0.347f, -0.349f, -0.399f, -0.307f, -0.445f, -0.26f, -0.484f, -0.209f, -0.517f, -0.155f, -0.542f, -0.099f, -0.56f, -0.042f, -0.57f, 0.016f, -0.572f, 0.074f, -0.565f, 0.131f, -0.551f, 0.186f, -0.529f, 0.238f, -0.499f, 0.287f, -0.463f, 0.331f, -0.42f, 0.371f, -0.371f, 0.405f, -0.317f, 0.433f, -0.258f, 0.455f, -0.196f, 0.47f, -0.132f, 0.478f, -0.065f, 0.48f, 0.001f, 0.474f, 0.068f, 0.461f, 0.133f, 0.442f, 0.196f, 0.416f, 0.256f}, false);
        poly(s, new float[]{0.368f, 0.335f, 0.357f, 0.349f, 0.346f, 0.363f, 0.334f, 0.376f, 0.323f, 0.389f, 0.31f, 0.401f, 0.298f, 0.413f, 0.285f, 0.424f, 0.271f, 0.435f, 0.258f, 0.446f, 0.244f, 0.455f, 0.23f, 0.465f, 0.215f, 0.473f, 0.201f, 0.481f, 0.186f, 0.489f, 0.171f, 0.496f, 0.155f, 0.502f, 0.14f, 0.508f, 0.124f, 0.513f, 0.108f, 0.518f, 0.093f, 0.522f, 0.076f, 0.525f, 0.06f, 0.528f, 0.044f, 0.53f, 0.028f, 0.531f, 0.012f, 0.532f, -0.005f, 0.532f, -0.021f, 0.531f, -0.037f, 0.53f, -0.053f, 0.529f, -0.07f, 0.526f, -0.086f, 0.523f, -0.102f, 0.519f, -0.117f, 0.515f, -0.133f, 0.51f, -0.149f, 0.505f, -0.164f, 0.499f}, false);
        poly(s, new float[]{-0.319f, 0.012f, -0.32f, -0.029f, -0.317f, -0.07f, -0.31f, -0.11f, -0.3f, -0.149f, -0.285f, -0.187f, -0.267f, -0.222f, -0.246f, -0.255f, -0.222f, -0.285f, -0.195f, -0.312f, -0.165f, -0.335f, -0.134f, -0.354f, -0.101f, -0.369f, -0.066f, -0.38f, -0.031f, -0.386f, 0.005f, -0.388f, 0.04f, -0.385f, 0.075f, -0.378f, 0.109f, -0.366f, 0.142f, -0.35f, 0.173f, -0.329f, 0.202f, -0.305f, 0.228f, -0.278f, 0.252f, -0.247f, 0.272f, -0.213f, 0.289f, -0.177f, 0.303f, -0.139f, 0.312f, -0.1f, 0.318f, -0.059f, 0.32f, -0.018f, 0.318f, 0.023f, 0.312f, 0.063f, 0.302f, 0.103f, 0.288f, 0.14f, 0.271f, 0.176f, 0.25f, 0.21f, 0.226f, 0.24f}, false);
        poly(s, new float[]{0.045f, 0.344f, 0.035f, 0.346f, 0.026f, 0.347f, 0.017f, 0.347f, 0.007f, 0.348f, -0.002f, 0.348f, -0.011f, 0.348f, -0.02f, 0.347f, -0.03f, 0.346f, -0.039f, 0.345f, -0.048f, 0.344f, -0.057f, 0.342f, -0.067f, 0.34f, -0.076f, 0.338f, -0.085f, 0.335f, -0.094f, 0.332f, -0.102f, 0.329f, -0.111f, 0.325f, -0.12f, 0.321f, -0.128f, 0.317f, -0.137f, 0.313f, -0.145f, 0.308f, -0.154f, 0.303f, -0.162f, 0.298f, -0.17f, 0.292f, -0.177f, 0.286f, -0.185f, 0.28f, -0.193f, 0.274f, -0.2f, 0.267f, -0.207f, 0.261f, -0.214f, 0.253f, -0.221f, 0.246f, -0.228f, 0.239f, -0.234f, 0.231f, -0.24f, 0.223f, -0.246f, 0.215f, -0.252f, 0.207f}, false);
        poly(s, new float[]{-0.15f, -0.083f, -0.146f, -0.095f, -0.142f, -0.106f, -0.136f, -0.117f, -0.13f, -0.127f, -0.124f, -0.137f, -0.116f, -0.146f, -0.109f, -0.155f, -0.1f, -0.163f, -0.092f, -0.171f, -0.083f, -0.178f, -0.073f, -0.184f, -0.063f, -0.189f, -0.053f, -0.194f, -0.043f, -0.197f, -0.032f, -0.2f, -0.022f, -0.202f, -0.011f, -0.204f, 0f, -0.204f, 0.011f, -0.204f, 0.022f, -0.202f, 0.032f, -0.2f, 0.043f, -0.197f, 0.053f, -0.194f, 0.063f, -0.189f, 0.073f, -0.184f, 0.083f, -0.178f, 0.092f, -0.171f, 0.1f, -0.163f, 0.109f, -0.155f, 0.116f, -0.146f, 0.124f, -0.137f, 0.13f, -0.127f, 0.136f, -0.117f, 0.142f, -0.106f, 0.146f, -0.095f, 0.15f, -0.083f}, false);
        line(s, 0f, 0.1f, 0f, 0.5f);
    }

    // 1 Ring
    private static void i1(Path s, Path f) {
        s.addCircle(0f, 0f, 0.9f, Path.Direction.CW);
    }

    // 2 Twin Ring
    private static void i2(Path s, Path f) {
        s.addCircle(0f, 0f, 0.92f, Path.Direction.CW);
        s.addCircle(0f, 0f, 0.6f, Path.Direction.CW);
    }

    // 3 Halo Dots
    private static void i3(Path s, Path f) {
        f.addCircle(0.88f, 0f, 0.075f, Path.Direction.CW);
        f.addCircle(0.85f, 0.228f, 0.075f, Path.Direction.CW);
        f.addCircle(0.762f, 0.44f, 0.075f, Path.Direction.CW);
        f.addCircle(0.622f, 0.622f, 0.075f, Path.Direction.CW);
        f.addCircle(0.44f, 0.762f, 0.075f, Path.Direction.CW);
        f.addCircle(0.228f, 0.85f, 0.075f, Path.Direction.CW);
        f.addCircle(0f, 0.88f, 0.075f, Path.Direction.CW);
        f.addCircle(-0.228f, 0.85f, 0.075f, Path.Direction.CW);
        f.addCircle(-0.44f, 0.762f, 0.075f, Path.Direction.CW);
        f.addCircle(-0.622f, 0.622f, 0.075f, Path.Direction.CW);
        f.addCircle(-0.762f, 0.44f, 0.075f, Path.Direction.CW);
        f.addCircle(-0.85f, 0.228f, 0.075f, Path.Direction.CW);
        f.addCircle(-0.88f, 0f, 0.075f, Path.Direction.CW);
        f.addCircle(-0.85f, -0.228f, 0.075f, Path.Direction.CW);
        f.addCircle(-0.762f, -0.44f, 0.075f, Path.Direction.CW);
        f.addCircle(-0.622f, -0.622f, 0.075f, Path.Direction.CW);
        f.addCircle(-0.44f, -0.762f, 0.075f, Path.Direction.CW);
        f.addCircle(-0.228f, -0.85f, 0.075f, Path.Direction.CW);
        f.addCircle(0f, -0.88f, 0.075f, Path.Direction.CW);
        f.addCircle(0.228f, -0.85f, 0.075f, Path.Direction.CW);
        f.addCircle(0.44f, -0.762f, 0.075f, Path.Direction.CW);
        f.addCircle(0.622f, -0.622f, 0.075f, Path.Direction.CW);
        f.addCircle(0.762f, -0.44f, 0.075f, Path.Direction.CW);
        f.addCircle(0.85f, -0.228f, 0.075f, Path.Direction.CW);
    }

    // 4 Dot Print
    private static void i4(Path s, Path f) {
        f.addCircle(-0.706f, 0.412f, 0.07f, Path.Direction.CW);
        f.addCircle(-0.779f, 0.189f, 0.07f, Path.Direction.CW);
        f.addCircle(-0.8f, -0.045f, 0.07f, Path.Direction.CW);
        f.addCircle(-0.768f, -0.277f, 0.07f, Path.Direction.CW);
        f.addCircle(-0.685f, -0.496f, 0.07f, Path.Direction.CW);
        f.addCircle(-0.55f, -0.688f, 0.07f, Path.Direction.CW);
        f.addCircle(-0.369f, -0.836f, 0.07f, Path.Direction.CW);
        f.addCircle(-0.152f, -0.923f, 0.07f, Path.Direction.CW);
        f.addCircle(0.082f, -0.935f, 0.07f, Path.Direction.CW);
        f.addCircle(0.307f, -0.87f, 0.07f, Path.Direction.CW);
        f.addCircle(0.5f, -0.738f, 0.07f, Path.Direction.CW);
        f.addCircle(0.649f, -0.557f, 0.07f, Path.Direction.CW);
        f.addCircle(0.748f, -0.345f, 0.07f, Path.Direction.CW);
        f.addCircle(0.796f, -0.115f, 0.07f, Path.Direction.CW);
        f.addCircle(0.791f, 0.119f, 0.07f, Path.Direction.CW);
        f.addCircle(0.734f, 0.347f, 0.07f, Path.Direction.CW);
        f.addCircle(0.647f, 0.521f, 0.07f, Path.Direction.CW);
        f.addCircle(0.497f, 0.701f, 0.07f, Path.Direction.CW);
        f.addCircle(0.303f, 0.831f, 0.07f, Path.Direction.CW);
        f.addCircle(0.078f, 0.896f, 0.07f, Path.Direction.CW);
        f.addCircle(-0.601f, -0.272f, 0.07f, Path.Direction.CW);
        f.addCircle(-0.498f, -0.482f, 0.07f, Path.Direction.CW);
        f.addCircle(-0.334f, -0.648f, 0.07f, Path.Direction.CW);
        f.addCircle(-0.12f, -0.743f, 0.07f, Path.Direction.CW);
        f.addCircle(0.113f, -0.744f, 0.07f, Path.Direction.CW);
        f.addCircle(0.327f, -0.652f, 0.07f, Path.Direction.CW);
        f.addCircle(0.494f, -0.488f, 0.07f, Path.Direction.CW);
        f.addCircle(0.599f, -0.279f, 0.07f, Path.Direction.CW);
        f.addCircle(0.64f, -0.048f, 0.07f, Path.Direction.CW);
        f.addCircle(0.615f, 0.185f, 0.07f, Path.Direction.CW);
        f.addCircle(0.525f, 0.401f, 0.07f, Path.Direction.CW);
        f.addCircle(0.373f, 0.578f, 0.07f, Path.Direction.CW);
        f.addCircle(0.168f, 0.69f, 0.07f, Path.Direction.CW);
        f.addCircle(-0.24f, 0.662f, 0.07f, Path.Direction.CW);
        f.addCircle(-0.429f, 0.526f, 0.07f, Path.Direction.CW);
        f.addCircle(-0.562f, 0.333f, 0.07f, Path.Direction.CW);
        f.addCircle(-0.63f, 0.109f, 0.07f, Path.Direction.CW);
        f.addCircle(-0.368f, 0.335f, 0.07f, Path.Direction.CW);
        f.addCircle(-0.464f, 0.122f, 0.07f, Path.Direction.CW);
        f.addCircle(-0.473f, -0.111f, 0.07f, Path.Direction.CW);
        f.addCircle(-0.396f, -0.332f, 0.07f, Path.Direction.CW);
        f.addCircle(-0.236f, -0.501f, 0.07f, Path.Direction.CW);
        f.addCircle(-0.015f, -0.572f, 0.07f, Path.Direction.CW);
        f.addCircle(0.21f, -0.516f, 0.07f, Path.Direction.CW);
        f.addCircle(0.38f, -0.357f, 0.07f, Path.Direction.CW);
        f.addCircle(0.468f, -0.141f, 0.07f, Path.Direction.CW);
        f.addCircle(0.47f, 0.093f, 0.07f, Path.Direction.CW);
        f.addCircle(0.368f, 0.335f, 0.07f, Path.Direction.CW);
        f.addCircle(0.191f, 0.486f, 0.07f, Path.Direction.CW);
        f.addCircle(-0.037f, 0.53f, 0.07f, Path.Direction.CW);
        f.addCircle(-0.319f, 0.012f, 0.07f, Path.Direction.CW);
        f.addCircle(-0.271f, -0.215f, 0.07f, Path.Direction.CW);
        f.addCircle(-0.101f, -0.369f, 0.07f, Path.Direction.CW);
        f.addCircle(0.127f, -0.358f, 0.07f, Path.Direction.CW);
        f.addCircle(0.284f, -0.189f, 0.07f, Path.Direction.CW);
        f.addCircle(0.316f, 0.041f, 0.07f, Path.Direction.CW);
        f.addCircle(0.045f, 0.344f, 0.07f, Path.Direction.CW);
        f.addCircle(-0.177f, 0.287f, 0.07f, Path.Direction.CW);
        f.addCircle(-0.15f, -0.083f, 0.07f, Path.Direction.CW);
        f.addCircle(0.028f, -0.201f, 0.07f, Path.Direction.CW);
        f.addCircle(0f, 0.12f, 0.07f, Path.Direction.CW);
        f.addCircle(0f, 0.34f, 0.07f, Path.Direction.CW);
    }

    // 5 Whorl
    private static void i5(Path s, Path f) {
        poly(s, new float[]{0.08f, 0f, 0.086f, 0.015f, 0.09f, 0.032f, 0.09f, 0.051f, 0.086f, 0.07f, 0.077f, 0.089f, 0.065f, 0.108f, 0.048f, 0.124f, 0.028f, 0.138f, 0.004f, 0.149f, -0.022f, 0.155f, -0.051f, 0.156f, -0.08f, 0.152f, -0.109f, 0.142f, -0.138f, 0.126f, -0.164f, 0.105f, -0.186f, 0.079f, -0.204f, 0.048f, -0.217f, 0.012f, -0.224f, -0.026f, -0.223f, -0.066f, -0.216f, -0.106f, -0.201f, -0.146f, -0.178f, -0.183f, -0.149f, -0.217f, -0.113f, -0.246f, -0.071f, -0.269f, -0.024f, -0.285f, 0.025f, -0.293f, 0.077f, -0.292f, 0.128f, -0.281f, 0.179f, -0.261f, 0.226f, -0.233f, 0.269f, -0.195f, 0.305f, -0.15f, 0.333f, -0.098f, 0.353f, -0.04f, 0.362f, 0.021f, 0.361f, 0.084f, 0.348f, 0.147f, 0.324f, 0.208f, 0.29f, 0.266f, 0.245f, 0.317f, 0.191f, 0.361f, 0.129f, 0.396f, 0.06f, 0.419f, -0.012f, 0.431f, -0.087f, 0.43f, -0.162f, 0.416f, -0.235f, 0.389f, -0.302f, 0.349f, -0.363f, 0.297f, -0.415f, 0.235f, -0.457f, 0.163f, -0.485f, 0.084f, -0.5f, 0f, -0.5f, -0.087f, -0.485f, -0.173f, -0.455f, -0.257f, -0.411f, -0.336f, -0.352f, -0.407f, -0.282f, -0.467f, -0.201f, -0.516f, -0.111f, -0.55f, -0.016f, -0.568f, 0.082f, -0.57f, 0.18f, -0.555f, 0.276f, -0.523f, 0.366f, -0.475f, 0.447f, -0.41f, 0.517f, -0.332f, 0.573f, -0.242f, 0.613f, -0.143f, 0.636f, -0.036f, 0.641f, 0.074f, 0.626f, 0.184f, 0.593f, 0.291f, 0.54f, 0.393f, 0.471f, 0.485f, 0.386f, 0.564f, 0.287f, 0.628f, 0.178f, 0.676f, 0.06f, 0.704f, -0.061f, 0.711f, -0.183f, 0.698f, -0.303f, 0.663f, -0.416f, 0.608f, -0.519f, 0.534f, -0.608f, 0.442f, -0.682f, 0.335f, -0.736f, 0.216f, -0.77f, 0.088f, -0.781f, -0.045f, -0.77f, -0.179f, -0.735f, -0.311f, -0.678f, -0.435f, -0.599f, -0.55f, -0.501f, -0.65f, -0.387f, -0.733f, -0.258f, -0.795f, -0.12f, -0.835f, 0.024f, -0.851f, 0.171f, -0.842f, 0.314f, -0.808f, 0.451f, -0.749f, 0.577f, -0.666f, 0.689f, -0.563f, 0.781f, -0.441f, 0.852f, -0.304f, 0.899f, -0.156f, 0.92f, 0f}, false);
    }

    // 6 Hex Print
    private static void i6(Path s, Path f) {
        poly(s, new float[]{0.92f, 0f, 0.46f, 0.797f, -0.46f, 0.797f, -0.92f, 0f, -0.46f, -0.797f, 0.46f, -0.797f}, true);
        arc(s, 0f, 0.05f, 0.5f, 200f, 140f);
        arc(s, 0f, 0.05f, 0.3f, 200f, 140f);
        line(s, 0f, 0.1f, 0f, 0.5f);
    }

    // 7 Signal
    private static void i7(Path s, Path f) {
        arc(s, 0f, 0.1f, 0.88f, 205f, 130f);
        arc(s, 0f, 0.1f, 0.6f, 205f, 130f);
        arc(s, 0f, 0.1f, 0.32f, 205f, 130f);
        f.addCircle(0f, 0.1f, 0.07f, Path.Direction.CW);
    }

    // 8 Ridges
    private static void i8(Path s, Path f) {
        poly(s, new float[]{-0.62f, -0.571f, -0.568f, -0.556f, -0.516f, -0.544f, -0.465f, -0.535f, -0.413f, -0.531f, -0.362f, -0.53f, -0.31f, -0.534f, -0.258f, -0.542f, -0.207f, -0.554f, -0.155f, -0.569f, -0.103f, -0.586f, -0.052f, -0.604f, 0f, -0.624f, 0.052f, -0.643f, 0.103f, -0.661f, 0.155f, -0.677f, 0.207f, -0.691f, 0.258f, -0.701f, 0.31f, -0.708f, 0.362f, -0.71f, 0.413f, -0.708f, 0.465f, -0.702f, 0.516f, -0.692f, 0.568f, -0.679f, 0.62f, -0.663f}, false);
        poly(s, new float[]{-0.803f, -0.222f, -0.736f, -0.22f, -0.669f, -0.226f, -0.602f, -0.237f, -0.535f, -0.255f, -0.468f, -0.277f, -0.401f, -0.302f, -0.334f, -0.327f, -0.268f, -0.351f, -0.201f, -0.371f, -0.134f, -0.387f, -0.067f, -0.397f, 0f, -0.4f, 0.067f, -0.396f, 0.134f, -0.385f, 0.201f, -0.368f, 0.268f, -0.347f, 0.334f, -0.323f, 0.401f, -0.298f, 0.468f, -0.274f, 0.535f, -0.252f, 0.602f, -0.235f, 0.669f, -0.224f, 0.736f, -0.22f, 0.803f, -0.223f}, false);
        poly(s, new float[]{-0.855f, 0.039f, -0.784f, 0.013f, -0.713f, -0.013f, -0.641f, -0.039f, -0.57f, -0.061f, -0.499f, -0.078f, -0.427f, -0.088f, -0.356f, -0.09f, -0.285f, -0.084f, -0.214f, -0.07f, -0.142f, -0.051f, -0.071f, -0.027f, 0f, 0f, 0.071f, 0.027f, 0.142f, 0.051f, 0.214f, 0.07f, 0.285f, 0.084f, 0.356f, 0.09f, 0.427f, 0.088f, 0.499f, 0.078f, 0.57f, 0.061f, 0.641f, 0.039f, 0.712f, 0.013f, 0.784f, -0.013f, 0.855f, -0.039f}, false);
        poly(s, new float[]{-0.803f, 0.223f, -0.736f, 0.22f, -0.669f, 0.224f, -0.602f, 0.235f, -0.535f, 0.252f, -0.468f, 0.274f, -0.401f, 0.298f, -0.334f, 0.323f, -0.268f, 0.347f, -0.201f, 0.368f, -0.134f, 0.385f, -0.067f, 0.396f, 0f, 0.4f, 0.067f, 0.397f, 0.134f, 0.387f, 0.201f, 0.371f, 0.268f, 0.351f, 0.334f, 0.327f, 0.401f, 0.302f, 0.468f, 0.277f, 0.535f, 0.255f, 0.602f, 0.237f, 0.669f, 0.226f, 0.736f, 0.22f, 0.803f, 0.222f}, false);
        poly(s, new float[]{-0.62f, 0.663f, -0.568f, 0.679f, -0.516f, 0.692f, -0.465f, 0.702f, -0.413f, 0.708f, -0.362f, 0.71f, -0.31f, 0.708f, -0.258f, 0.701f, -0.207f, 0.691f, -0.155f, 0.677f, -0.103f, 0.661f, -0.052f, 0.643f, 0f, 0.624f, 0.052f, 0.604f, 0.103f, 0.586f, 0.155f, 0.569f, 0.207f, 0.554f, 0.258f, 0.542f, 0.31f, 0.534f, 0.362f, 0.53f, 0.413f, 0.531f, 0.465f, 0.535f, 0.516f, 0.544f, 0.568f, 0.556f, 0.62f, 0.571f}, false);
    }

    // 9 Radar
    private static void i9(Path s, Path f) {
        s.addCircle(0f, 0f, 0.9f, Path.Direction.CW);
        s.addCircle(0f, 0f, 0.42f, Path.Direction.CW);
        line(s, 0f, -0.9f, 0f, -0.62f);
        line(s, 0f, 0.9f, 0f, 0.62f);
        line(s, -0.9f, 0f, -0.62f, 0f);
        line(s, 0.9f, 0f, 0.62f, 0f);
        f.addCircle(0f, 0f, 0.08f, Path.Direction.CW);
    }

    // 10 Squircle
    private static void i10(Path s, Path f) {
        poly(s, new float[]{0.9f, 0f, 0.898f, 0.282f, 0.891f, 0.398f, 0.88f, 0.485f, 0.865f, 0.557f, 0.845f, 0.618f, 0.821f, 0.671f, 0.791f, 0.717f, 0.757f, 0.757f, 0.717f, 0.791f, 0.671f, 0.821f, 0.618f, 0.845f, 0.557f, 0.865f, 0.485f, 0.88f, 0.398f, 0.891f, 0.282f, 0.898f, 0f, 0.9f, -0.282f, 0.898f, -0.398f, 0.891f, -0.485f, 0.88f, -0.557f, 0.865f, -0.618f, 0.845f, -0.671f, 0.821f, -0.717f, 0.791f, -0.757f, 0.757f, -0.791f, 0.717f, -0.821f, 0.671f, -0.845f, 0.618f, -0.865f, 0.557f, -0.88f, 0.485f, -0.891f, 0.398f, -0.898f, 0.282f, -0.9f, 0f, -0.898f, -0.282f, -0.891f, -0.398f, -0.88f, -0.485f, -0.865f, -0.557f, -0.845f, -0.618f, -0.821f, -0.671f, -0.791f, -0.717f, -0.757f, -0.757f, -0.717f, -0.791f, -0.671f, -0.821f, -0.618f, -0.845f, -0.557f, -0.865f, -0.485f, -0.88f, -0.398f, -0.891f, -0.282f, -0.898f, 0f, -0.9f, 0.282f, -0.898f, 0.398f, -0.891f, 0.485f, -0.88f, 0.557f, -0.865f, 0.618f, -0.845f, 0.671f, -0.821f, 0.717f, -0.791f, 0.757f, -0.757f, 0.791f, -0.717f, 0.821f, -0.671f, 0.845f, -0.618f, 0.865f, -0.557f, 0.88f, -0.485f, 0.891f, -0.398f, 0.898f, -0.282f}, true);
        arc(s, 0f, 0f, 0.46f, 196f, 148f);
        arc(s, 0f, 0f, 0.28f, 196f, 148f);
        line(s, 0f, 0.08f, 0f, 0.5f);
    }

    // 11 Diamond
    private static void i11(Path s, Path f) {
        poly(s, new float[]{0f, -0.95f, 0.95f, 0f, 0f, 0.95f, -0.95f, 0f}, true);
        poly(s, new float[]{0f, -0.5f, 0.5f, 0f, 0f, 0.5f, -0.5f, 0f}, true);
        f.addCircle(0f, 0f, 0.08f, Path.Direction.CW);
    }

    // 12 Target
    private static void i12(Path s, Path f) {
        s.addCircle(0f, 0f, 0.92f, Path.Direction.CW);
        s.addCircle(0f, 0f, 0.62f, Path.Direction.CW);
        s.addCircle(0f, 0f, 0.32f, Path.Direction.CW);
        f.addCircle(0f, 0f, 0.07f, Path.Direction.CW);
    }

    // 13 Dashes
    private static void i13(Path s, Path f) {
        arc(s, 0f, 0f, 0.9f, 0f, 17f);
        arc(s, 0f, 0f, 0.9f, 30f, 17f);
        arc(s, 0f, 0f, 0.9f, 60f, 17f);
        arc(s, 0f, 0f, 0.9f, 90f, 17f);
        arc(s, 0f, 0f, 0.9f, 120f, 17f);
        arc(s, 0f, 0f, 0.9f, 150f, 17f);
        arc(s, 0f, 0f, 0.9f, 180f, 17f);
        arc(s, 0f, 0f, 0.9f, 210f, 17f);
        arc(s, 0f, 0f, 0.9f, 240f, 17f);
        arc(s, 0f, 0f, 0.9f, 270f, 17f);
        arc(s, 0f, 0f, 0.9f, 300f, 17f);
        arc(s, 0f, 0f, 0.9f, 330f, 17f);
        arc(s, 0f, 0f, 0.58f, 15f, 17f);
        arc(s, 0f, 0f, 0.58f, 45f, 17f);
        arc(s, 0f, 0f, 0.58f, 75f, 17f);
        arc(s, 0f, 0f, 0.58f, 105f, 17f);
        arc(s, 0f, 0f, 0.58f, 135f, 17f);
        arc(s, 0f, 0f, 0.58f, 165f, 17f);
        arc(s, 0f, 0f, 0.58f, 195f, 17f);
        arc(s, 0f, 0f, 0.58f, 225f, 17f);
        arc(s, 0f, 0f, 0.58f, 255f, 17f);
        arc(s, 0f, 0f, 0.58f, 285f, 17f);
        arc(s, 0f, 0f, 0.58f, 315f, 17f);
        arc(s, 0f, 0f, 0.58f, 345f, 17f);
    }

    // 14 Loops
    private static void i14(Path s, Path f) {
        poly(s, new float[]{0.267f, -0.913f, 0.366f, -0.859f, 0.458f, -0.789f, 0.542f, -0.703f, 0.615f, -0.605f, 0.675f, -0.495f, 0.723f, -0.376f, 0.757f, -0.25f, 0.776f, -0.119f, 0.78f, 0.013f, 0.768f, 0.145f, 0.742f, 0.274f, 0.701f, 0.396f, 0.647f, 0.511f, 0.58f, 0.616f, 0.501f, 0.708f, 0.413f, 0.786f, 0.317f, 0.848f, 0.215f, 0.893f, 0.109f, 0.921f, 0f, 0.93f, -0.109f, 0.921f, -0.215f, 0.893f, -0.317f, 0.848f, -0.413f, 0.786f, -0.501f, 0.708f, -0.58f, 0.616f, -0.647f, 0.511f, -0.701f, 0.396f, -0.742f, 0.274f, -0.768f, 0.145f, -0.78f, 0.013f, -0.776f, -0.119f, -0.757f, -0.25f, -0.723f, -0.376f, -0.675f, -0.495f, -0.615f, -0.605f, -0.542f, -0.703f, -0.458f, -0.789f, -0.366f, -0.859f, -0.267f, -0.913f}, false);
        poly(s, new float[]{0.197f, -0.681f, 0.271f, -0.641f, 0.339f, -0.589f, 0.401f, -0.526f, 0.455f, -0.453f, 0.5f, -0.371f, 0.535f, -0.283f, 0.56f, -0.19f, 0.574f, -0.093f, 0.577f, 0.005f, 0.568f, 0.102f, 0.549f, 0.197f, 0.519f, 0.288f, 0.479f, 0.373f, 0.429f, 0.45f, 0.371f, 0.519f, 0.306f, 0.576f, 0.235f, 0.622f, 0.159f, 0.656f, 0.08f, 0.676f, 0f, 0.683f, -0.08f, 0.676f, -0.159f, 0.656f, -0.235f, 0.622f, -0.306f, 0.576f, -0.371f, 0.519f, -0.429f, 0.45f, -0.479f, 0.373f, -0.519f, 0.288f, -0.549f, 0.197f, -0.568f, 0.102f, -0.577f, 0.005f, -0.574f, -0.093f, -0.56f, -0.19f, -0.535f, -0.283f, -0.5f, -0.372f, -0.455f, -0.453f, -0.401f, -0.526f, -0.339f, -0.589f, -0.271f, -0.641f, -0.197f, -0.681f}, false);
        poly(s, new float[]{0.128f, -0.448f, 0.176f, -0.423f, 0.22f, -0.389f, 0.26f, -0.348f, 0.295f, -0.301f, 0.324f, -0.248f, 0.347f, -0.191f, 0.363f, -0.13f, 0.372f, -0.068f, 0.374f, -0.004f, 0.369f, 0.059f, 0.356f, 0.121f, 0.337f, 0.18f, 0.31f, 0.235f, 0.278f, 0.285f, 0.241f, 0.329f, 0.198f, 0.367f, 0.152f, 0.397f, 0.103f, 0.418f, 0.052f, 0.432f, 0f, 0.436f, -0.052f, 0.432f, -0.103f, 0.418f, -0.152f, 0.397f, -0.198f, 0.367f, -0.241f, 0.329f, -0.278f, 0.285f, -0.31f, 0.235f, -0.337f, 0.18f, -0.356f, 0.121f, -0.369f, 0.059f, -0.374f, -0.004f, -0.372f, -0.068f, -0.363f, -0.13f, -0.347f, -0.191f, -0.324f, -0.248f, -0.295f, -0.301f, -0.26f, -0.348f, -0.22f, -0.389f, -0.176f, -0.423f, -0.128f, -0.448f}, false);
        poly(s, new float[]{0.059f, -0.216f, 0.081f, -0.205f, 0.101f, -0.189f, 0.119f, -0.17f, 0.135f, -0.149f, 0.149f, -0.124f, 0.159f, -0.098f, 0.167f, -0.071f, 0.171f, -0.042f, 0.171f, -0.013f, 0.169f, 0.016f, 0.163f, 0.045f, 0.154f, 0.072f, 0.142f, 0.097f, 0.128f, 0.12f, 0.11f, 0.14f, 0.091f, 0.157f, 0.07f, 0.171f, 0.047f, 0.181f, 0.024f, 0.187f, 0f, 0.189f, -0.024f, 0.187f, -0.047f, 0.181f, -0.07f, 0.171f, -0.091f, 0.157f, -0.11f, 0.14f, -0.128f, 0.12f, -0.142f, 0.097f, -0.154f, 0.072f, -0.163f, 0.045f, -0.169f, 0.016f, -0.171f, -0.013f, -0.171f, -0.042f, -0.167f, -0.071f, -0.159f, -0.098f, -0.149f, -0.125f, -0.135f, -0.149f, -0.119f, -0.17f, -0.101f, -0.189f, -0.081f, -0.205f, -0.059f, -0.216f}, false);
        line(s, 0f, 0.1f, 0f, 0.62f);
    }

    // 15 Waves
    private static void i15(Path s, Path f) {
        poly(s, new float[]{-0.636f, -0.601f, -0.616f, -0.551f, -0.597f, -0.501f, -0.58f, -0.451f, -0.566f, -0.401f, -0.554f, -0.351f, -0.545f, -0.301f, -0.541f, -0.25f, -0.54f, -0.2f, -0.544f, -0.15f, -0.551f, -0.1f, -0.562f, -0.05f, -0.576f, 0f, -0.592f, 0.05f, -0.611f, 0.1f, -0.63f, 0.15f, -0.65f, 0.2f, -0.67f, 0.25f, -0.688f, 0.301f, -0.705f, 0.351f, -0.719f, 0.401f, -0.729f, 0.451f, -0.736f, 0.501f, -0.74f, 0.551f, -0.739f, 0.601f}, false);
        poly(s, new float[]{-0.228f, -0.799f, -0.221f, -0.733f, -0.221f, -0.666f, -0.228f, -0.599f, -0.241f, -0.533f, -0.26f, -0.466f, -0.283f, -0.4f, -0.309f, -0.333f, -0.336f, -0.266f, -0.361f, -0.2f, -0.384f, -0.133f, -0.402f, -0.067f, -0.414f, 0f, -0.42f, 0.067f, -0.418f, 0.133f, -0.41f, 0.2f, -0.395f, 0.266f, -0.375f, 0.333f, -0.352f, 0.4f, -0.326f, 0.466f, -0.299f, 0.533f, -0.274f, 0.599f, -0.252f, 0.666f, -0.235f, 0.733f, -0.224f, 0.799f}, false);
        poly(s, new float[]{0.027f, -0.855f, -0.001f, -0.784f, -0.029f, -0.713f, -0.055f, -0.641f, -0.076f, -0.57f, -0.091f, -0.499f, -0.099f, -0.427f, -0.099f, -0.356f, -0.091f, -0.285f, -0.075f, -0.214f, -0.054f, -0.142f, -0.028f, -0.071f, 0f, 0f, 0.028f, 0.071f, 0.054f, 0.142f, 0.075f, 0.214f, 0.091f, 0.285f, 0.099f, 0.356f, 0.099f, 0.427f, 0.091f, 0.499f, 0.076f, 0.57f, 0.055f, 0.641f, 0.029f, 0.712f, 0.001f, 0.784f, -0.027f, 0.855f}, false);
        poly(s, new float[]{0.224f, -0.799f, 0.235f, -0.733f, 0.252f, -0.666f, 0.274f, -0.599f, 0.299f, -0.533f, 0.326f, -0.466f, 0.352f, -0.4f, 0.375f, -0.333f, 0.395f, -0.266f, 0.41f, -0.2f, 0.418f, -0.133f, 0.42f, -0.067f, 0.414f, 0f, 0.402f, 0.067f, 0.384f, 0.133f, 0.361f, 0.2f, 0.336f, 0.266f, 0.309f, 0.333f, 0.283f, 0.4f, 0.26f, 0.466f, 0.241f, 0.533f, 0.228f, 0.599f, 0.221f, 0.666f, 0.221f, 0.733f, 0.228f, 0.799f}, false);
        poly(s, new float[]{0.739f, -0.601f, 0.74f, -0.551f, 0.736f, -0.501f, 0.729f, -0.451f, 0.719f, -0.401f, 0.705f, -0.351f, 0.688f, -0.301f, 0.67f, -0.25f, 0.65f, -0.2f, 0.63f, -0.15f, 0.611f, -0.1f, 0.592f, -0.05f, 0.576f, 0f, 0.562f, 0.05f, 0.551f, 0.1f, 0.544f, 0.15f, 0.54f, 0.2f, 0.541f, 0.25f, 0.545f, 0.301f, 0.554f, 0.351f, 0.566f, 0.401f, 0.58f, 0.451f, 0.597f, 0.501f, 0.616f, 0.551f, 0.636f, 0.601f}, false);
    }

    // 16 Neon
    private static void i16(Path s, Path f) {
        arc(s, 0f, 0f, 0.9f, 320f, 260f);
        arc(s, 0f, 0f, 0.6f, 50f, 260f);
        f.addCircle(0f, 0f, 0.16f, Path.Direction.CW);
    }

    // 17 Heart
    private static void i17(Path s, Path f) {
        poly(s, new float[]{0f, -0.22f, 0.001f, -0.229f, 0.005f, -0.253f, 0.015f, -0.291f, 0.035f, -0.34f, 0.065f, -0.395f, 0.108f, -0.45f, 0.163f, -0.503f, 0.23f, -0.546f, 0.306f, -0.577f, 0.389f, -0.593f, 0.475f, -0.591f, 0.562f, -0.572f, 0.644f, -0.535f, 0.718f, -0.482f, 0.779f, -0.415f, 0.826f, -0.339f, 0.855f, -0.255f, 0.865f, -0.166f, 0.855f, -0.076f, 0.826f, 0.014f, 0.779f, 0.101f, 0.718f, 0.186f, 0.644f, 0.268f, 0.562f, 0.347f, 0.475f, 0.424f, 0.389f, 0.498f, 0.306f, 0.569f, 0.23f, 0.638f, 0.163f, 0.705f, 0.108f, 0.767f, 0.065f, 0.823f, 0.035f, 0.873f, 0.015f, 0.913f, 0.005f, 0.944f, 0.001f, 0.963f, 0f, 0.969f, -0.001f, 0.963f, -0.005f, 0.944f, -0.015f, 0.913f, -0.035f, 0.873f, -0.065f, 0.823f, -0.108f, 0.767f, -0.163f, 0.705f, -0.23f, 0.638f, -0.306f, 0.569f, -0.389f, 0.498f, -0.475f, 0.424f, -0.562f, 0.347f, -0.644f, 0.268f, -0.718f, 0.186f, -0.779f, 0.101f, -0.826f, 0.014f, -0.855f, -0.076f, -0.865f, -0.166f, -0.855f, -0.255f, -0.826f, -0.339f, -0.779f, -0.415f, -0.718f, -0.482f, -0.644f, -0.535f, -0.562f, -0.572f, -0.475f, -0.591f, -0.389f, -0.593f, -0.306f, -0.577f, -0.23f, -0.546f, -0.163f, -0.503f, -0.108f, -0.45f, -0.065f, -0.395f, -0.035f, -0.34f, -0.015f, -0.291f, -0.005f, -0.253f, -0.001f, -0.229f}, true);
        f.addCircle(0f, 0.02f, 0.07f, Path.Direction.CW);
    }

    // 18 Sunburst
    private static void i18(Path s, Path f) {
        line(s, 0.58f, 0f, 0.95f, 0f);
        line(s, 0.61f, 0.253f, 0.739f, 0.306f);
        line(s, 0.41f, 0.41f, 0.672f, 0.672f);
        line(s, 0.253f, 0.61f, 0.306f, 0.739f);
        line(s, 0f, 0.58f, 0f, 0.95f);
        line(s, -0.253f, 0.61f, -0.306f, 0.739f);
        line(s, -0.41f, 0.41f, -0.672f, 0.672f);
        line(s, -0.61f, 0.253f, -0.739f, 0.306f);
        line(s, -0.58f, 0f, -0.95f, 0f);
        line(s, -0.61f, -0.253f, -0.739f, -0.306f);
        line(s, -0.41f, -0.41f, -0.672f, -0.672f);
        line(s, -0.253f, -0.61f, -0.306f, -0.739f);
        line(s, 0f, -0.58f, 0f, -0.95f);
        line(s, 0.253f, -0.61f, 0.306f, -0.739f);
        line(s, 0.41f, -0.41f, 0.672f, -0.672f);
        line(s, 0.61f, -0.253f, 0.739f, -0.306f);
        s.addCircle(0f, 0f, 0.36f, Path.Direction.CW);
    }

    // 19 Orbit
    private static void i19(Path s, Path f) {
        s.addCircle(0f, 0f, 0.55f, Path.Direction.CW);
        f.addCircle(0f, 0.92f, 0.1f, Path.Direction.CW);
        f.addCircle(-0.797f, -0.46f, 0.1f, Path.Direction.CW);
        f.addCircle(0.797f, -0.46f, 0.1f, Path.Direction.CW);
        f.addCircle(0f, 0f, 0.09f, Path.Direction.CW);
    }

}
