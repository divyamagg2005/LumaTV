package org.cosinus.launchertv.remote;

import android.app.*;
import android.os.*;
import android.view.*;
import java.lang.ref.WeakReference;
import java.util.concurrent.*;

/** Dispatch only inside our own resumed and focused window. Never replay a timed-out key. */
public final class Foreground implements Application.ActivityLifecycleCallbacks {
    private static final Handler main=new Handler(Looper.getMainLooper());
    private static volatile WeakReference<Activity> active=new WeakReference<>(null);
    public void onActivityResumed(Activity a){active=new WeakReference<>(a);}
    public void onActivityPaused(Activity a){if(active.get()==a)active.clear();}
    public void onActivityCreated(Activity a,Bundle state){}
    public void onActivityStarted(Activity a){}
    public void onActivityStopped(Activity a){}
    public void onActivityDestroyed(Activity a){onActivityPaused(a);}
    public void onActivitySaveInstanceState(Activity a,Bundle b){}

    // One bounded gesture at a time. Never sleep on the UI thread.
    static Boolean swipe(int[] p)throws Exception {
        Activity a=active.get();
        if(a==null)return null;
        Timing trace=Timing.current();
        CountDownLatch done=new CountDownLatch(1);
        class Gesture implements Runnable {
            long start;
            int[] offset=new int[2];
            volatile boolean cancelled;
            Boolean result;
            public void run(){
                boolean focused=active.get()==a && !a.isFinishing() && a.hasWindowFocus();
                long now=SystemClock.uptimeMillis();
                boolean first=start==0;
                if(first){
                    if(!focused||cancelled){done.countDown();return;}
                    start=now;
                    a.getWindow().getDecorView().getLocationOnScreen(offset);
                }
                float t=Math.min(1f,(now-start)/240f);
                int action=cancelled||!focused?MotionEvent.ACTION_CANCEL:first?MotionEvent.ACTION_DOWN:
                        t==1f?MotionEvent.ACTION_UP:MotionEvent.ACTION_MOVE;
                MotionEvent event=MotionEvent.obtain(start,now,action,p[0]+(p[2]-p[0])*t-offset[0],
                        p[1]+(p[3]-p[1])*t-offset[1],0);
                try{
                    boolean consumed=a.dispatchTouchEvent(event);
                    if(first)result=consumed;
                    if(action==MotionEvent.ACTION_CANCEL)result=false;
                    if(result && t<1f){main.postDelayed(this,25);return;}
                }catch(RuntimeException rejected){result=false;}
                finally{event.recycle();}
                if(trace!=null)trace.dispatch=now-start;
                done.countDown();
            }
        }
        Gesture g=new Gesture();
        main.post(g);
        if(!done.await(650,TimeUnit.MILLISECONDS)){g.cancelled=true;return false;}
        return g.result;
    }

    static Boolean dispatch(int key,int[] tap)throws Exception {
        Activity a=active.get();
        if(a==null || key==KeyEvent.KEYCODE_HOME)return null;
        Timing trace=Timing.current();
        FutureTask<Boolean> task=new FutureTask<>(()->{
            if(active.get()!=a || a.isFinishing() || !a.hasWindowFocus())return null;
            long start=SystemClock.elapsedRealtime();
            View before=a.getCurrentFocus();
            boolean handled;
            if(tap!=null){
                int[] offset=new int[2];
                a.getWindow().getDecorView().getLocationOnScreen(offset);
                long now=SystemClock.uptimeMillis();
                MotionEvent e=MotionEvent.obtain(now,now,MotionEvent.ACTION_DOWN,tap[0]-offset[0],tap[1]-offset[1],0);
                try{
                    handled=a.dispatchTouchEvent(e);
                    e.setAction(MotionEvent.ACTION_UP);
                    handled|=a.dispatchTouchEvent(e);
                }finally{e.recycle();}
            }else{
                handled=a.dispatchKeyEvent(new KeyEvent(KeyEvent.ACTION_DOWN,key));
                if(!handled && key>=19 && key<=22){
                    int dir=key==19?View.FOCUS_UP:key==20?View.FOCUS_DOWN:key==21?View.FOCUS_LEFT:View.FOCUS_RIGHT;
                    View target=before==null?a.getWindow().getDecorView():before.focusSearch(dir);
                    if(target!=null){if(target.isInTouchMode())target.requestFocusFromTouch();else target.requestFocus(dir);}
                    handled=true;
                }
                handled|=a.dispatchKeyEvent(new KeyEvent(KeyEvent.ACTION_UP,key));
            }
            if(trace!=null){
                trace.dispatch=SystemClock.elapsedRealtime()-start;
                trace.moved=a.getCurrentFocus()!=before;
                if(trace.moved){
                    View root=a.getWindow().getDecorView();
                    root.getViewTreeObserver().addOnPreDrawListener(new ViewTreeObserver.OnPreDrawListener(){
                        public boolean onPreDraw(){
                            root.getViewTreeObserver().removeOnPreDrawListener(this);
                            android.util.Log.i("LumaTiming","focus to pre-draw from dispatch ms="+(SystemClock.elapsedRealtime()-start));
                            return true;
                        }
                    });
                }
            }
            return handled;
        });
        main.post(task);
        try{return task.get(650,TimeUnit.MILLISECONDS);}
        finally{task.cancel(false);main.removeCallbacks(task);}
    }
}