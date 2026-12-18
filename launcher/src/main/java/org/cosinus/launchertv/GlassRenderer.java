package org.cosinus.launchertv;

import android.app.ActivityManager;
import android.content.Context;
import android.graphics.Bitmap;
import android.os.Build;
import android.preference.PreferenceManager;
import android.view.View;
import android.view.animation.DecelerateInterpolator;
import android.util.Log;

/** Activity-scoped material policy, cache key and quality fallback. */
public final class GlassRenderer implements View.OnLayoutChangeListener {
    private final Launcher home;
    private View dock, status;
    private GlassSurface dockGlass, statusGlass;
    private WallpaperCache pending;
    private Bitmap source;
    private boolean fit, twilight, limited;
    private int requested=-1;
    private int width,height,quality=-1;
    private int slowSamples;

    GlassRenderer(Launcher home) { this.home=home; }

    public static int preferred(Context c) {
        String q=PreferenceManager.getDefaultSharedPreferences(c).getString("glass_quality","balanced");
        if ("performance".equals(q)) return 0;
        ActivityManager am=(ActivityManager)c.getSystemService(Context.ACTIVITY_SERVICE);
        return "enhanced".equals(q) && am.getMemoryClass()>=40 ? 2 : 1;
    }

    public static boolean reduced(Context c) {
        return PreferenceManager.getDefaultSharedPreferences(c).getBoolean("reduce_motion",false);
    }

    public static void panel(View v, GlassSurface.Kind kind) {
        int q=preferred(v.getContext());
        v.setBackgroundDrawable(new GlassSurface(v,kind,q));
        if (q>0 && !reduced(v.getContext())) {
            v.setTranslationY(10*v.getResources().getDisplayMetrics().density);
            v.animate().translationY(0).setDuration(145).setInterpolator(new DecelerateInterpolator());
        }
    }

    public void attach(View dock, View status) {
        detach();
        this.dock=dock;
        this.status=status;
        home.getWindow().getDecorView().addOnLayoutChangeListener(this);
        refresh();
    }

    public void detach() {
        home.getWindow().getDecorView().removeOnLayoutChangeListener(this);
        release();
        dock=status=null;
        dockGlass=statusGlass=null;
        source=null;
        quality=-1;
    }

    private void release() {
        if (pending!=null) pending.cancel(false);
        pending=null;
        if (dockGlass!=null) {
            dockGlass.sample(null,0,0);
            statusGlass.sample(null,0,0);
        }
    }

    public void pressure() {
        limited=true;
        refresh();
    }

    @Override public void onLayoutChange(View v,int l,int t,int r,int b,int ol,int ot,int or,int ob) {
        refresh();
    }

    void refresh() {
        if (dock==null) return;
        View root=home.getWindow().getDecorView();
        int w=root.getWidth(), h=root.getHeight();
        int choice=preferred(home);
        if (choice!=requested) {
            requested=choice;
            slowSamples=0;
            limited=false;
        }
        int q=limited ? 0 : choice;
        boolean scene=home.findViewById(R.id.twilight).getVisibility()==View.VISIBLE;
        Bitmap photo=home.homeBitmap();
        boolean contain=new Setup(home).fitHomeImage();
        if (width==w && height==h && q==quality && source==photo && fit==contain && twilight==scene) return;
        release();
        width=w; height=h; quality=q; source=photo; fit=contain; twilight=scene;
        dockGlass=new GlassSurface(dock,GlassSurface.Kind.DOCK,q);
        statusGlass=new GlassSurface(status,GlassSurface.Kind.STATUS,q);
        dock.setBackgroundDrawable(dockGlass);
        status.setBackgroundDrawable(statusGlass);
        if (BuildConfig.DEBUG) Log.i("LumaTV","quality="+q+" twilight="+scene+" reduced="+reduced(home));
        if (q>0 && w>0 && h>0 && (scene || photo!=null)) {
            pending=new WallpaperCache(this,photo,fit,w,h,q);
            pending.execute();
        }
    }

    void publish(WallpaperCache job,Bitmap result) {
        if (job!=pending) return;
        pending=null;
        if (result==null) { pressure(); return; }
        dockGlass.sample(result,width,height);
        statusGlass.sample(result,width,height);
        if (BuildConfig.DEBUG) Log.i("LumaTV","glass sample="+result.getWidth()+"x"+result.getHeight());
    }

    public boolean motion() { return quality>0 && !reduced(home); }

    public void probe() {
        if (Build.VERSION.SDK_INT>=16 && (quality==2 || (BuildConfig.DEBUG && quality>0)) && home.hasWindowFocus())
            FrameProbe.start(this);
    }

    void frames(int count,long elapsed,long worst) {
        if (BuildConfig.DEBUG) Log.i("LumaTV","focus q="+quality+" intervals="+count+" elapsedUs="+elapsed/1000+" maxUs="+worst/1000);
        if (quality==2 && count>0) {
            slowSamples=elapsed/count>40000000L ? slowSamples+1 : 0;
            if (slowSamples>=3) pressure();
        }
    }
}