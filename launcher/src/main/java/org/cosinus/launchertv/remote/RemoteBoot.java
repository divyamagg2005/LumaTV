package org.cosinus.launchertv.remote;

import android.content.*;
public final class RemoteBoot extends BroadcastReceiver {
    public void onReceive(Context c,Intent i){
        if(Intent.ACTION_BOOT_COMPLETED.equals(i.getAction())||Intent.ACTION_MY_PACKAGE_REPLACED.equals(i.getAction()))
            RemoteService.startEnabled(c);
    }
}