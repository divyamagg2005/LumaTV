/*
 * Simple TV Launcher
 * Copyright 2017 Alexandre Del Bigio
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package org.cosinus.launchertv;

import android.os.Build;
import android.os.Bundle;
import android.support.v4.app.FragmentActivity;
import android.view.View;
import android.view.WindowManager;
import android.widget.ImageView;

import org.cosinus.launchertv.fragments.ApplicationFragment;

public class Launcher extends FragmentActivity {
	private HomeImage mHomeImage;
	private final GlassRenderer glass = new GlassRenderer(this);

	public GlassRenderer glass() { return glass; }
	android.graphics.Bitmap homeBitmap() { return mHomeImage == null ? null : mHomeImage.bitmap(); }

	@Override public void onTrimMemory(int level) {
		super.onTrimMemory(level);
		if (level >= 40 || (level >= 10 && level < 20)) glass.pressure();
	}

	@Override public void onLowMemory() {
		super.onLowMemory();
		glass.pressure();
	}
	private long started;
	private final android.os.Handler timer = new android.os.Handler();
	private boolean active, preview;
	private View previous;
	private android.widget.TextView clock;
	private int exitKey = -1;
	private static final int[] CLOCK_POSITIONS = {51,53,85,83};
	private final Runnable idle = new Runnable() {
		@Override public void run() {
			if (!active || !hasWindowFocus()) return;
			preview=false;
			if (clock == null) {
				previous=getCurrentFocus();
				homeClock(false);
				clock=new android.widget.TextView(Launcher.this);
				clock.setBackgroundColor(android.graphics.Color.BLACK);
				clock.setTextColor(0xff9aa9ba);
				clock.setTextSize(50);
				clock.setFocusable(true);
				addContentView(clock,new android.view.ViewGroup.LayoutParams(-1,-1));
				clock.requestFocus();
				if (BuildConfig.DEBUG) android.util.Log.i("LumaTV","Clock visible");
			}
			long now=System.currentTimeMillis();

			int pad=Utils.getPixelFromDp(Launcher.this,90);
			clock.setPadding(pad,pad,pad,pad);
			clock.setGravity(CLOCK_POSITIONS[(int)((now/60000)%4)]);
			clock.setText(android.text.format.DateFormat.getTimeFormat(Launcher.this).format(new java.util.Date()));
			timer.postDelayed(this,60000-now%60000);
		}
	};

	public void previewClock() { preview=true; schedule(); }
	private void schedule() {
		timer.removeCallbacks(idle);
		if (!active || !hasWindowFocus()) return;
		if (preview || clock!=null) timer.post(idle);
		else if (android.preference.PreferenceManager.getDefaultSharedPreferences(this).getBoolean("idle_clock",false))
			timer.postDelayed(idle,180000);
	}
	private void homeClock(boolean visible) {
		ApplicationFragment f=(ApplicationFragment)getSupportFragmentManager().findFragmentByTag(ApplicationFragment.TAG);
		if (f!=null) f.showClock(visible);
	}
	private void dismissClock() {
		timer.removeCallbacks(idle);
		if (clock!=null) {
			((android.view.ViewGroup)clock.getParent()).removeView(clock);
			clock=null;
			if (BuildConfig.DEBUG) android.util.Log.i("LumaTV","Clock dismissed");
			if (active) homeClock(true);
			if (previous!=null) previous.requestFocus();
			previous=null;
		}
	}
	@Override public boolean dispatchKeyEvent(android.view.KeyEvent event) {
		int key=event.getKeyCode();
		if (clock!=null || exitKey==key) {
			exitKey=event.getAction()==android.view.KeyEvent.ACTION_UP ? -1 : key;
			dismissClock();
			schedule();
			return true;
		}
		// Debug-only local test keys. No exported components or system state changes.
		if (BuildConfig.DEBUG &&
				(key==android.view.KeyEvent.KEYCODE_F8 || key==android.view.KeyEvent.KEYCODE_F9)) {
			if (event.getAction()==android.view.KeyEvent.ACTION_DOWN && event.getRepeatCount()==0) {
				if (key==android.view.KeyEvent.KEYCODE_F8 && Build.VERSION.SDK_INT>=16) {
					int before=CatalogStore.bytes();
					((CatalogStore)getApplication()).onTrimMemory(TRIM_MEMORY_RUNNING_LOW);
					onTrimMemory(TRIM_MEMORY_RUNNING_LOW);
					android.util.Log.i("LumaTV","simulated trim icon bytes "+before+" -> "+CatalogStore.bytes());
				} else {
					Network.toggleSimulation();
					android.util.Log.i("LumaTV","offline simulation="+Network.simulated());
					android.widget.Toast.makeText(this,Network.simulated()?"Simulated offline":"Network detection restored",android.widget.Toast.LENGTH_SHORT).show();
				}
			}
			return true;
		}
		schedule();
		return super.dispatchKeyEvent(event);
	}

	@Override protected void onPause() {
		active=false;
		dismissClock();
		exitKey=-1;
		super.onPause();
	}

	@Override
	public void onWindowFocusChanged(boolean focused) {
		super.onWindowFocusChanged(focused);
		schedule();
		if (focused) {
			ApplicationFragment home = (ApplicationFragment) getSupportFragmentManager()
					.findFragmentByTag(ApplicationFragment.TAG);
			if (home != null) home.restoreLibraryFocus();
		}
		if (focused && started != 0) {
			if ((getApplicationInfo().flags & android.content.pm.ApplicationInfo.FLAG_DEBUGGABLE) != 0)
				DeviceDiagnostics.report(this, started);
			started = 0;
		}
	}

	@Override
	protected void onCreate(Bundle savedInstanceState) {
		// LumaTV measures activity creation through first window focus.
		if (BuildConfig.DEBUG) started = android.os.SystemClock.uptimeMillis();
		super.onCreate(savedInstanceState);
		org.cosinus.launchertv.remote.RemoteService.startEnabled(this);

		new Setup(this).initializeApplications();

		setFullScreen();
		setContentView(R.layout.activity_launcher);
		mHomeImage = new HomeImage((ImageView) findViewById(R.id.home_image), glass);
		setWallpaper();

		if (savedInstanceState == null) {
			getSupportFragmentManager().beginTransaction()
					.replace(R.id.container, ApplicationFragment.newInstance(), ApplicationFragment.TAG)
					.commit();
		}
	}

	@Override
	protected void onResume() {
		super.onResume();
		active=true;
		schedule();
		setFullScreen();
		setWallpaper();
	}

	@Override
	protected void onDestroy() {
		glass.detach();
		mHomeImage.clear();
		super.onDestroy();
	}

	private void setWallpaper() {
		Setup setup = new Setup(this);
		String dim=android.preference.PreferenceManager.getDefaultSharedPreferences(this).getString("dim","0%");
		int alpha="60%".equals(dim)?153:"40%".equals(dim)?102:"20%".equals(dim)?51:0;
		findViewById(R.id.dimmer).setBackgroundColor(alpha<<24);
		boolean visible = setup.showWallpaper();
		boolean twilight = visible && !setup.useHomeImage() && setup.twilight();
		findViewById(R.id.twilight).setVisibility(twilight ? View.VISIBLE : View.GONE);
		mHomeImage.show(visible && setup.useHomeImage(), setup.fitHomeImage());
		glass.refresh();
		getWindow().setFlags(visible && !twilight ? WindowManager.LayoutParams.FLAG_SHOW_WALLPAPER : 0,
				WindowManager.LayoutParams.FLAG_SHOW_WALLPAPER);
		getWindow().setBackgroundDrawableResource(visible ? android.R.color.transparent : android.R.color.black);
	}

	private void setFullScreen() {
		try {
			if (Build.VERSION.SDK_INT < 19) {
				getWindow().setFlags(
						WindowManager.LayoutParams.FLAG_FULLSCREEN,
						WindowManager.LayoutParams.FLAG_FULLSCREEN
				);
			} else {
				View decorView = getWindow().getDecorView();

				int uiOptions = View.SYSTEM_UI_FLAG_LAYOUT_STABLE
						| View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
						| View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
						| View.SYSTEM_UI_FLAG_HIDE_NAVIGATION // hide nav bar
						| View.SYSTEM_UI_FLAG_FULLSCREEN // hide status bar
						| View.SYSTEM_UI_FLAG_IMMERSIVE;

				decorView.setSystemUiVisibility(uiOptions);
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
	}
}
