package org.cosinus.launchertv.remote;

import org.cosinus.launchertv.BuildConfig;
import org.json.*;
import android.os.SystemClock;

/** Only debug builds return stage durations. No payloads or identifiers logged. */
final class Timing {
    private static final ThreadLocal<Timing> trace=new ThreadLocal<>();
    long start,connected,shell,dispatch=-1;
    boolean moved;
    static Timing current(){return trace.get();}
    static void reset(){
        if(BuildConfig.DEBUG){Timing t=new Timing();t.start=SystemClock.elapsedRealtime();trace.set(t);}
    }
    static void add(JSONObject o,long parse,long queue,long adapter)throws JSONException{
        if(!BuildConfig.DEBUG)return;
        Timing t=current();
        o.put("parse",parse).put("queue",queue).put("adapter",adapter);
        if(t.connected!=0)o.put("connect",t.connected-t.start);
        if(t.shell!=0)o.put("shell",t.shell-t.connected);
        if(t.dispatch>=0)o.put("dispatch",t.dispatch).put("moved",t.moved);
        trace.remove();
    }
}