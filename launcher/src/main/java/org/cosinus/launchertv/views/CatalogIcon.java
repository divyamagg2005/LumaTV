package org.cosinus.launchertv.views;

import android.content.Context;
import android.graphics.*;
import android.graphics.drawable.Drawable;
import android.os.AsyncTask;
import android.util.AttributeSet;
import android.support.v7.widget.AppCompatImageView;
import java.lang.ref.WeakReference;
import org.cosinus.launchertv.AppInfo;
import org.cosinus.launchertv.CatalogStore;
import org.cosinus.launchertv.Utils;

/** Grid measurement can call getView for invisible rows. Wait for attachment. */
public final class CatalogIcon extends AppCompatImageView {
    private AppInfo item;
    private Load pending;
    private boolean attached;

    public CatalogIcon(Context context, AttributeSet attrs) { super(context,attrs); }

    public void bind(AppInfo next) {
        if (item == next) return;
        cancel();
        item = next;
        setImageDrawable(null);
        if (attached) display();
    }

    @Override protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        attached = true;
        display();
    }

    @Override protected void onDetachedFromWindow() {
        attached = false;
        cancel();
        super.onDetachedFromWindow();
    }

    private void cancel() {
        if (pending != null) pending.cancel(false);
        pending = null;
    }

    private void display() {
        if (item == null || pending != null) return;
        if (!item.isPackageEntry()) {
            setImageDrawable(item.getIcon());
            return;
        }
        Bitmap cached = CatalogStore.icon(item);
        if (cached != null) setImageBitmap(cached);
        else {
            pending = new Load(this);
            pending.execute();
        }
    }

    private static final class Load extends AsyncTask<Void,Void,Bitmap> {
        private final WeakReference<CatalogIcon> owner;
        private final AppInfo item;
        private final Context app;
        Load(CatalogIcon view) {
            owner = new WeakReference<>(view);
            item = view.item;
            app = view.getContext().getApplicationContext();
        }

        @Override protected Bitmap doInBackground(Void... unused) {
            if (isCancelled()) return null;
            Bitmap cached = CatalogStore.icon(item);
            if (cached != null) return cached;
            try {
                Drawable icon = item.loadIcon(app.getPackageManager()).mutate();
                if (isCancelled()) return null;
                int side = Math.min(192, Math.max(1,Utils.getPixelFromDp(app,68)));
                int width = Math.max(1,icon.getIntrinsicWidth());
                int height = Math.max(1,icon.getIntrinsicHeight());
                float scale = (float)side / Math.max(width,height);
                int x = (side - Math.round(width*scale))/2;
                int y = (side - Math.round(height*scale))/2;
                Bitmap bitmap = Bitmap.createBitmap(side,side,Bitmap.Config.ARGB_8888);
                bitmap.setDensity(app.getResources().getDisplayMetrics().densityDpi);
                icon.setBounds(x,y,side-x,side-y);
                icon.draw(new Canvas(bitmap));
                if (!isCancelled()) CatalogStore.remember(item,bitmap);
                return bitmap;
            } catch (RuntimeException missing) {
                return null;
            } catch (OutOfMemoryError pressure) {
                CatalogStore.clear();
                return null;
            }
        }

        @Override protected void onPostExecute(Bitmap result) {
            CatalogIcon view = owner.get();
            if (view == null || view.pending != this || view.item != item) return;
            view.pending = null;
            if (result != null) view.setImageBitmap(result);
            else view.setImageDrawable(app.getPackageManager().getDefaultActivityIcon());
        }
    }
}