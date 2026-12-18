package org.cosinus.launchertv;

import android.graphics.*;
import android.os.AsyncTask;
import java.lang.ref.WeakReference;
import org.cosinus.launchertv.views.TwilightView;

/** One pending serial job. Only GlassRenderer owns the published texture. */
final class WallpaperCache extends AsyncTask<Void,Void,Bitmap> {
    private final WeakReference<GlassRenderer> owner;
    private final Bitmap image;
    private final boolean fit;
    private final int w,h,quality;

    WallpaperCache(GlassRenderer renderer, Bitmap image, boolean fit, int width, int height, int q) {
        owner = new WeakReference<>(renderer);
        this.image = image;
        this.fit = fit;
        quality = q;
        float scale = Math.min(1f,(q == 2 ? 256f : 160f)/Math.max(width,height));
        w = Math.max(1,Math.round(width*scale));
        h = Math.max(1,Math.round(height*scale));
    }

    @Override protected Bitmap doInBackground(Void... unused) {
        if (isCancelled()) return null;
        try {
            Bitmap result = Bitmap.createBitmap(w,h,Bitmap.Config.ARGB_8888);
            Canvas canvas = new Canvas(result);
            if (image == null) {
                new TwilightView.Scene().draw(canvas,w,h);
            } else {
                canvas.drawColor(Color.BLACK);
                float x = (float)w/image.getWidth(), y = (float)h/image.getHeight();
                float s = fit ? Math.min(x,y) : Math.max(x,y);
                float dx = (w-image.getWidth()*s)/2, dy = (h-image.getHeight()*s)/2;
                canvas.drawBitmap(image,null,new RectF(dx,dy,w-dx,h-dy),new Paint(Paint.FILTER_BITMAP_FLAG));
            }
            int[] a = new int[w*h], b = new int[w*h];
            result.getPixels(a,0,w,0,0,w,h);
            for (int pass=0; pass<2 && !isCancelled(); pass++) {
                blur(a,b,w,h,1,w);
                blur(b,a,h,w,w,1);
            }
            result.setPixels(a,0,w,0,0,w,h);
            return result;
        } catch (OutOfMemoryError | RuntimeException failure) {
            android.util.Log.w("LumaTV","Using tint fallback",failure);
            return null;
        }
    }

    // Separable sliding box filter. Both source types have opaque backgrounds.
    private void blur(int[] in,int[] out,int length,int lines,int stride,int step) {
        int r = quality == 2 ? 5 : 3, n = 2*r+1;
        for (int row=0;row<lines;row++) {
            int base=row*step, red=0, green=0, blue=0;
            for (int i=-r;i<length+r;i++) {
                int p=in[base+Math.max(0,Math.min(length-1,i))*stride];
                red+=(p>>16)&255; green+=(p>>8)&255; blue+=p&255;
                if (i<r) continue;
                out[base+(i-r)*stride]=0xff000000 | (red/n<<16) | (green/n<<8) | blue/n;
                p=in[base+Math.max(0,i-2*r)*stride];
                red-=(p>>16)&255; green-=(p>>8)&255; blue-=p&255;
            }
        }
    }

    @Override protected void onPostExecute(Bitmap result) {
        GlassRenderer renderer=owner.get();
        if (renderer != null) renderer.publish(this,result);
    }
}