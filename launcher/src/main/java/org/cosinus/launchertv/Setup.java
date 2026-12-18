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

import android.content.Context;
import android.content.SharedPreferences;
import android.preference.PreferenceManager;
import android.text.TextUtils;



import org.cosinus.launchertv.views.ApplicationView;

import org.cosinus.launchertv.activities.Preferences;

import static org.cosinus.launchertv.activities.Preferences.PREFERENCE_DEFAULT_TRANSPARENCY;
import static org.cosinus.launchertv.activities.Preferences.PREFERENCE_TRANSPARENCY;


public class Setup {
	public static final String APPLICATIONS_NAME = "applications";
	private static final String DEFAULTS_INITIALIZED = "defaults_initialized";
	private static final int DEFAULT_GRID_X = 6;
	private static final int DEFAULT_GRID_Y = 1;
	private static final int DEFAULT_MARGIN_X = 5;
	private static final int DEFAULT_MARGIN_Y = 5;

	private final Context mContext;
	private SharedPreferences mPreferences;

	public Setup(Context context) {
		mContext = context;
	}

	public void initializeApplications() {
		// LumaTV migrates only a pristine profile, including Phase 02's empty marker.
		SharedPreferences slots = mContext.getSharedPreferences(APPLICATIONS_NAME, Context.MODE_PRIVATE);
		if (slots.getBoolean("dock_initialized", false)) return;
		SharedPreferences.Editor editor = slots.edit();
		int marker = slots.contains(DEFAULTS_INITIALIZED) ? 1 : 0;
		if (slots.getAll().size() == marker && getPreferences().getAll().isEmpty()) {
			android.content.pm.PackageManager pm = mContext.getPackageManager();
			java.util.Set<String> candidates = new java.util.LinkedHashSet<>();
			java.util.Collections.addAll(candidates, "com.google.android.youtube.tv",
					"com.google.android.youtube.googletv", "com.netflix.mediaclient",
					"com.amazon.avod.thirdpartyclient", "in.startv.hotstar", "com.gaana", "com.cvte.tv.media");
			for (String category : new String[]{AppCatalog.LEANBACK,
					android.content.Intent.CATEGORY_LAUNCHER}) {
				android.content.Intent query = new android.content.Intent(android.content.Intent.ACTION_MAIN);
				for (android.content.pm.ResolveInfo item : pm.queryIntentActivities(query.addCategory(category), 0))
					candidates.add(item.activityInfo.packageName);
			}
			int index = 0;
			Protection protection = new Protection(mContext);
			for (String id : candidates) {
				if (id.equals(mContext.getPackageName()) || protection.isHidden(id)
						|| (pm.getLaunchIntentForPackage(id) == null && (android.os.Build.VERSION.SDK_INT < 21
								|| pm.getLeanbackLaunchIntentForPackage(id) == null))) continue;
				editor.putString(ApplicationView.getPreferenceKey(index++), id);
				if (index == getGridX()*getGridY()) break;
			}
		}
		editor.putBoolean(DEFAULTS_INITIALIZED, true).putBoolean("dock_initialized", true).apply();
	}

	public boolean twilight() {
		return getPreferences().getBoolean("twilight", !getPreferences().contains(Preferences.PREFERENCE_SHOW_WALLPAPER));
	}

	private SharedPreferences getPreferences() {
		if (mPreferences == null) {
			mPreferences = PreferenceManager.getDefaultSharedPreferences(mContext);
		}
		return (mPreferences);
	}

	private int getInt(String name, int defaultValue) {
		try {
			String value = getPreferences().getString(name, null);
			if (value != null)
				return (Integer.parseInt(value));
		} catch (Exception e) {
			e.printStackTrace();
		}
		return (defaultValue);
	}

	@SuppressWarnings("BooleanMethodIsAlwaysInverted")
	public boolean isDefaultTransparency() {
		try {
			return (getPreferences().getBoolean(PREFERENCE_DEFAULT_TRANSPARENCY, true));
		} catch (Exception e) {
			e.printStackTrace();
		}
		return (true);
	}

	public float getTransparency() {
		float defaultValue = Float.parseFloat(mContext.getString(R.string.transparency_default));
		try {
			return (getPreferences().getFloat(PREFERENCE_TRANSPARENCY, defaultValue));
		} catch (Exception e) {
			e.printStackTrace();
		}
		return (defaultValue);
	}

	public boolean showNetwork() {
		try {
			return (getPreferences().getBoolean(Preferences.PREFERENCE_SHOW_NETWORK, true));
		} catch (Exception e) {
			e.printStackTrace();
		}
		return (false);
	}

	public boolean showIp() {
		boolean defaultValue = mContext.getResources().getBoolean(R.bool.show_ip_default);
		try {
			return (getPreferences().getBoolean(Preferences.PREFERENCE_SHOW_IP, defaultValue));
		} catch (Exception e) {
			e.printStackTrace();
		}
		return (defaultValue);
	}

	public boolean useHomeImage() {
		try {
			return (getPreferences().getBoolean(Preferences.PREFERENCE_HOME_IMAGE, false));
		} catch (Exception e) {
			e.printStackTrace();
		}
		return (false);
	}

	public boolean fitHomeImage() {
		try {
			return (!"crop".equals(getPreferences().getString(Preferences.PREFERENCE_IMAGE_SCALE, "fit")));
		} catch (Exception e) {
			e.printStackTrace();
		}
		return (true);
	}

	public boolean showWallpaper() {
		boolean defaultValue = mContext.getResources().getBoolean(R.bool.show_wallpaper_default);
		try {
			return (getPreferences().getBoolean(Preferences.PREFERENCE_SHOW_WALLPAPER, defaultValue));
		} catch (Exception e) {
			e.printStackTrace();
		}
		return (defaultValue);
	}

	public boolean keepScreenOn() {
		try {
			return (getPreferences().getBoolean(Preferences.PREFERENCE_SCREEN_ON, false));
		} catch (Exception e) {
			e.printStackTrace();
		}
		return (false);
	}

	public boolean iconsLocked() {
		try {
			return (getPreferences().getBoolean(Preferences.PREFERENCE_LOCKED, false));
		} catch (Exception e) {
			e.printStackTrace();
		}
		return (false);
	}

	public boolean showDate() {
		boolean defaultValue = mContext.getResources().getBoolean(R.bool.show_date_default);
		try {
			return (getPreferences().getBoolean(Preferences.PREFERENCE_SHOW_DATE, defaultValue));
		} catch (Exception e) {
			e.printStackTrace();
		}
		return (defaultValue);
	}

	public boolean showBattery() {
		try {
			return (getPreferences().getBoolean(Preferences.PREFERENCE_SHOW_BATTERY, false));
		} catch (Exception e) {
			e.printStackTrace();
		}
		return (false);
	}

	public boolean showNames() {
		try {
			return (getPreferences().getBoolean(Preferences.PREFERENCE_SHOW_NAME, true));
		} catch (Exception e) {
			e.printStackTrace();
		}
		return (true);
	}


	public int getGridX() {
		return getInt(Preferences.PREFERENCE_GRID_X, DEFAULT_GRID_X);
	}

	public int getGridY() {
		return getInt(Preferences.PREFERENCE_GRID_Y, DEFAULT_GRID_Y);
	}

	public int getMarginX() {
		return getInt(Preferences.PREFERENCE_MARGIN_X, DEFAULT_MARGIN_X);
	}

	public int getMarginY() {
		return getInt(Preferences.PREFERENCE_MARGIN_Y, DEFAULT_MARGIN_Y);
	}
}
