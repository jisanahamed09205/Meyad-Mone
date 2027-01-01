package com.meyad.mone;

import android.graphics.*;
import android.graphics.drawable.Drawable;

// আর্ট ডেকো ফ্রেম: কাটা কোণা, সোনালি জোড়া রেখা, সূর্যরশ্মি
class Deco extends Drawable {
    static final int GOLD = 0xFFC9A54C;
    private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final int fill;
    private final float cut, dp;
    private final boolean rays;
    Deco(int fill, float cut, float dp, boolean rays) { this.fill = fill; this.cut = cut; this.dp = dp; this.rays = rays; }

    private Path shape(float in) {
        RectF r = new RectF(getBounds());
        r.inset(in, in);
        float c = Math.min(cut, r.height() / 3);
        Path s = new Path();
        s.moveTo(r.left + c, r.top); s.lineTo(r.right - c, r.top); s.lineTo(r.right, r.top + c);
        s.lineTo(r.right, r.bottom - c); s.lineTo(r.right - c, r.bottom); s.lineTo(r.left + c, r.bottom);
        s.lineTo(r.left, r.bottom - c); s.lineTo(r.left, r.top + c); s.close();
        return s;
    }

    @Override public void draw(Canvas canvas) {
        p.setStyle(Paint.Style.FILL); p.setColor(fill);
        canvas.drawPath(shape(0), p);
        p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(dp);
        if (rays) {
            Rect b = getBounds();
            p.setColor(0x30C9A54C);
            for (int a = 180; a <= 360; a += 10) {
                double q = Math.toRadians(a);
                canvas.drawLine(b.exactCenterX(), b.bottom, b.exactCenterX() + (float) Math.cos(q) * b.width(), b.bottom + (float) Math.sin(q) * b.width(), p);
            }
        }
        p.setColor(GOLD);
        canvas.drawPath(shape(dp), p);
        p.setColor(0x66C9A54C);
        canvas.drawPath(shape(4 * dp), p);
    }
    @Override public void setAlpha(int a) { }
    @Override public void setColorFilter(ColorFilter f) { }
    @Override public int getOpacity() { return PixelFormat.TRANSLUCENT; }
}
