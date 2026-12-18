package org.cosinus.launchertv;

import android.app.Activity;
import android.app.ActivityManager;
import android.os.Build;
import android.os.Debug;
import android.os.SystemClock;
import android.util.DisplayMetrics;
import android.util.Log;

final class DeviceDiagnostics {
	static void report(Activity activity, long started) {
		long elapsed = SystemClock.uptimeMillis() - started;
		DisplayMetrics screen = new DisplayMetrics();
		activity.getWindowManager().getDefaultDisplay().getMetrics(screen);
		ActivityManager manager = (ActivityManager) activity.getSystemService(Activity.ACTIVITY_SERVICE);
		Debug.MemoryInfo memory = new Debug.MemoryInfo();
		Debug.getMemoryInfo(memory);
		Log.i("LumaTV", "model=" + Build.MODEL + " android=" + Build.VERSION.RELEASE
				+ " api=" + Build.VERSION.SDK_INT + " display=" + screen.widthPixels + "x" + screen.heightPixels
				+ " dpi=" + screen.densityDpi + " memoryClassMiB=" + manager.getMemoryClass()
				+ " accelerated=" + activity.getWindow().getDecorView().isHardwareAccelerated()
				+ " createToFocusMs=" + elapsed + " pssKiB=" + memory.getTotalPss());
	}
}