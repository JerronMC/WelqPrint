package com.welqprint.app;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.view.View;

/** Draws the ring, or an imported PNG, at a size given in dp. */
final class RingView extends View {
    private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final float d;
    private int sizeDp = Cfg.DEF_SIZE, stroke10 = Cfg.DEF_STROKE10;
    private Bitmap bm;

    RingView(Context c) {
        super(c);
        d = c.getResources().getDisplayMetrics().density;
        p.setStyle(Paint.Style.STROKE);
        p.setColor(0xFFFFFFFF);
    }

    void setState(int sizeDp, int stroke10, Bitmap bm) {
        this.sizeDp = sizeDp;
        this.stroke10 = stroke10;
        this.bm = bm;
        requestLayout();
        invalidate();
    }

    @Override protected void onMeasure(int w, int h) {
        int px = Math.round(sizeDp * d);
        setMeasuredDimension(px, px);
    }

    @Override protected void onDraw(Canvas c) {
        if (bm != null) {
            c.drawBitmap(bm, null, new RectF(0, 0, getWidth(), getHeight()), null);
            return;
        }
        float sw = stroke10 / 10f * d;
        p.setStrokeWidth(sw);
        c.drawCircle(getWidth() / 2f, getHeight() / 2f, getWidth() / 2f - sw, p);
    }
}
