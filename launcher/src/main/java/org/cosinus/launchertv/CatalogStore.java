package org.cosinus.launchertv;

import android.app.Application;
import android.content.*;
import android.content.res.Configuration;
import android.graphics.Bitmap;
import android.util.LruCache;
import java.util.*;

/** Process scope. No Activity, View, Drawable or caller Context in the cache. */
public final class CatalogStore extends Application {
    private static final Map<String,AppInfo> packages = new LinkedHashMap<>();
    private static final Set<String> dirty = new HashSet<>();
    private static int generation;
    private static boolean initialized;
    private static final LruCache<AppInfo,Bitmap> icons = new LruCache<AppInfo,Bitmap>(1024 * 1024) {
        @Override protected int sizeOf(AppInfo app, Bitmap image) { return image.getByteCount(); }
    };

    private final BroadcastReceiver changes = new BroadcastReceiver() {
        @Override public void onReceive(Context context, Intent event) {
            String id = event.getData() == null ? null : event.getData().getSchemeSpecificPart();
            synchronized (CatalogStore.class) {
                if (id == null) clear();
                else {
                    generation++;
                    AppInfo stale = packages.remove(id);
                    if (stale != null) icons.remove(stale);
                    if (initialized) dirty.add(id);
                }
            }
            Runnable listener=observer==null ? null : observer.get();
            if (listener != null) listener.run();
        }
    };

    private java.lang.ref.WeakReference<Runnable> observer;
    public void observe(Runnable callback) {
        observer = callback == null ? null : new java.lang.ref.WeakReference<>(callback);
    }

    @Override public void onCreate() {
        super.onCreate();
        registerActivityLifecycleCallbacks(new org.cosinus.launchertv.remote.Foreground());
        IntentFilter filter = new IntentFilter(Intent.ACTION_PACKAGE_ADDED);
        filter.addAction(Intent.ACTION_PACKAGE_CHANGED);
        filter.addAction(Intent.ACTION_PACKAGE_REPLACED);
        filter.addAction(Intent.ACTION_PACKAGE_REMOVED);
        filter.addDataScheme("package");
        registerReceiver(changes, filter);
        IntentFilter storage = new IntentFilter(Intent.ACTION_EXTERNAL_APPLICATIONS_AVAILABLE);
        storage.addAction(Intent.ACTION_EXTERNAL_APPLICATIONS_UNAVAILABLE);
        storage.addAction(Intent.ACTION_LOCALE_CHANGED);
        registerReceiver(changes, storage);
    }

    @Override public void onConfigurationChanged(Configuration configuration) {
        super.onConfigurationChanged(configuration);
        clear();
    }

    @Override public void onTrimMemory(int level) {
        super.onTrimMemory(level);
        if (level >= 40 || (level >= 10 && level < 20)) clear();
    }

    @Override public void onLowMemory() {
        super.onLowMemory();
        clear();
    }

    public static synchronized void clear() {
        generation++;
        initialized = false;
        packages.clear();
        dirty.clear();
        icons.evictAll();
    }

    public static synchronized int bytes() { return icons.size(); }
    public static Bitmap icon(AppInfo item) { return icons.get(item); }
    public static synchronized void remember(AppInfo item, Bitmap bitmap) {
        if (packages.get(item.getId()) == item) icons.put(item,bitmap);
    }

    public static List<AppInfo> snapshot(Context context) {
        for (;;) {
            int token;
            String[] refresh;
            synchronized (CatalogStore.class) {
                if (initialized && dirty.isEmpty()) return new ArrayList<>(packages.values());
                token = generation;
                refresh = initialized ? dirty.toArray(new String[0]) : new String[]{null};
            }
            // Binder queries and localized label loading never hold the cache lock.
            Map<String,AppInfo> updates = new LinkedHashMap<>();
            for (String id : refresh) {
                for (AppInfo item : AppCatalog.query(context.getApplicationContext(),id))
                    updates.put(item.getId(),item);
                if (Thread.currentThread().isInterrupted()) return new ArrayList<>();
            }
            synchronized (CatalogStore.class) {
                if (token != generation) continue;
                packages.putAll(updates);
                dirty.clear();
                initialized = true;
                return new ArrayList<>(packages.values());
            }
        }
    }
}