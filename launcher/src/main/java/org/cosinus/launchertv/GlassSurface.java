package org.cosinus.launchertv;

import android.graphics.*;
import android.graphics.drawable.Drawable;
import android.view.View;

/** Local material with a shared, screen-aligned wallpaper sample. */
public final class GlassSurface extends Drawable {
    public enum Kind { DOCK, STATUS, PANEL, MENU }
    private final View host;
    private final Kind kind;
    private final float dp;
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
    private final RectF rect = new RectF();
    private final Matrix transform = new Matrix();
    private final int[] origin = new int[2];
    private final int[] root = new int[2];
    private final int quality;
    private BitmapShader sample;
    private Shader wash;
    private float sx, sy;
    private int lastX, lastY;
    private boolean aligned;

    public GlassSurface(View host, Kind kind, int quality) {
        this.host = host;
        this.kind = kind;
        this.quality = quality;
        dp = host.getResources().getDisplayMetrics().density;
    }

    void sample(Bitmap image, int w, int h) {
        aligned = false;
        sample = image == null ? null : new BitmapShader(image, Shader.TileMode.CLAMP, Shader.TileMode.CLAMP);
        if (image != null) {
            sx = (float) w / image.getWidth();
            sy = (float) h / image.getHeight();
        }
        paint.setShader(null);
        invalidateSelf();
    }

    @Override protected void onBoundsChange(Rect b) {
        rect.set(b);
        rect.inset(dp, dp);
        boolean panel = kind == Kind.MENU || kind == Kind.PANEL;
        int top = panel ? 0xfa293850 : kind == Kind.STATUS ? 0xb523324c : 0xa849627e;
        int bottom = panel ? 0xfc10192c : 0xd0101930;
        wash = quality == 0 ? null : new LinearGradient(0,0,0,Math.max(1,b.height()),
                top,bottom,Shader.TileMode.CLAMP);
    }

    @Override public void draw(Canvas c) {
        float radius = (kind == Kind.DOCK ? 28 : 20)*dp;
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(Color.WHITE);
        if (sample != null) {
            host.getLocationInWindow(origin);
            host.getRootView().getLocationInWindow(root);
            int x=root[0]-origin[0], y=root[1]-origin[1];
            if (!aligned || x!=lastX || y!=lastY) {
                transform.setScale(sx,sy);
                transform.postTranslate(x,y);
                sample.setLocalMatrix(transform);
                lastX=x;
                lastY=y;
                aligned=true;
            }
            paint.setShader(sample);
            c.drawRoundRect(rect,radius,radius,paint);
        }
        paint.setShader(wash);
        if (wash == null) paint.setColor(0xec19263c);
        c.drawRoundRect(rect,radius,radius,paint);
        paint.setShader(null);
        if (quality > 0) {
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(dp);
            paint.setColor(quality == 2 ? 0x67dbfaff : 0x30d5eaff);
            c.drawRoundRect(rect,radius,radius,paint);
            if (quality == 2) {
                paint.setColor(0x80e9ffff);
                c.drawLine(rect.left+radius,rect.top,rect.right-radius,rect.top,paint);
            }
        }
    }

    @Override public int getOpacity() { return PixelFormat.TRANSLUCENT; }
    @Override public void setAlpha(int alpha) { paint.setAlpha(alpha); }
    @Override public void setColorFilter(ColorFilter filter) { paint.setColorFilter(filter); }
}