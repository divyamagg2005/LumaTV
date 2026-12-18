package org.cosinus.launchertv;

import android.support.annotation.RequiresApi;
import android.view.Choreographer;
import java.lang.ref.WeakReference;

/** Short focus-only callback sample. No screen capture or continuous render loop. */
@RequiresApi(16)
final class FrameProbe implements Choreographer.FrameCallback {
    private static FrameProbe active;
    private final WeakReference<GlassRenderer> owner;
    private long first, last, worst;
    private int count;
    private FrameProbe(GlassRenderer renderer) { owner=new WeakReference<>(renderer); }
    static void start(GlassRenderer owner) {
        if (active!=null) return;
        active=new FrameProbe(owner);
        Choreographer.getInstance().postFrameCallback(active);
    }
    @Override public void doFrame(long time) {
        if (last!=0) {
            worst=Math.max(worst,time-last);
            count++;
        } else first=time;
        last=time;
        GlassRenderer renderer=owner.get();
        if (renderer!=null && time-first<125000000L && count<12) {
            Choreographer.getInstance().postFrameCallback(this);
        } else {
            active=null;
            if (renderer!=null) renderer.frames(count,time-first,worst);
        }
    }
}