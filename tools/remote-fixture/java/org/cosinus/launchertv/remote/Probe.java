package org.cosinus.launchertv.remote;
import java.io.*;
import android.app.Service;
import android.content.Intent;
import android.os.IBinder;
import android.util.Log;

/** Developer-only DUMP-protected test fixture. Removed before distribution. */
public final class Probe extends Service {
    public IBinder onBind(Intent i){return null;}
    public int onStartCommand(Intent i,int flags,int startId){
        boolean enable=!i.getBooleanExtra("stop",false);
        RemoteService.prefs(this).edit().putBoolean("enabled",enable).apply();
        deleteFile("probe");
        if(enable) {
            RemoteService.startEnabled(this);
        }else stopService(new Intent(this,RemoteService.class));
        Log.i("LumaProbe","test enabled="+enable);
        stopSelf();
        return START_NOT_STICKY;
    }
}