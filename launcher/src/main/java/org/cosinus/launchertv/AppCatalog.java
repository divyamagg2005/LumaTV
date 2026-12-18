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
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.os.Build;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Iterator;
import java.util.Set;
import java.util.HashSet;

// LumaTV separates package resolution from display utilities.
public final class AppCatalog {
	// Intent categories are strings. Querying this on KitKat also finds backported TV apps.
	static final String LEANBACK = "android.intent.category.LEANBACK_LAUNCHER";
	public static List<AppInfo> loadApplications(Context context) {
		return (loadApplications(context, false));
	}

	static List<AppInfo> query(Context context, String packageId) {
		PackageManager packageManager = context.getPackageManager();
		boolean debug = (context.getApplicationInfo().flags & android.content.pm.ApplicationInfo.FLAG_DEBUGGABLE) != 0;
		long start = debug ? android.os.Debug.getNativeHeapAllocatedSize() : 0;

		Intent mainIntent = new Intent(Intent.ACTION_MAIN, null);
		mainIntent.addCategory(Intent.CATEGORY_HOME);
		List<ResolveInfo> intentActivities = packageManager.queryIntentActivities(mainIntent.setPackage(packageId), 0);
		List<ResolveInfo> fallbackHomes = new ArrayList<>();
		for (ResolveInfo activity : intentActivities) {
			if (activity.priority < 0)
				fallbackHomes.add(activity);
		}
		intentActivities.removeAll(fallbackHomes);

		mainIntent = new Intent(Intent.ACTION_MAIN, null);
		mainIntent.addCategory(Intent.CATEGORY_LAUNCHER);
		intentActivities.addAll(packageManager.queryIntentActivities(mainIntent.setPackage(packageId), 0));

		mainIntent = new Intent(Intent.ACTION_MAIN, null);
		mainIntent.addCategory(LEANBACK);
		intentActivities.addAll(packageManager.queryIntentActivities(mainIntent.setPackage(packageId), 0));

		intentActivities.addAll(fallbackHomes);
		Set<String> knownPackages = new HashSet<>();
		List<AppInfo> entries = new ArrayList<>();

		long queried = debug ? android.os.Debug.getNativeHeapAllocatedSize() : 0;
		long high = queried;
		if (intentActivities != null) {
			for (ResolveInfo resolveInfo : intentActivities) {
				if (Thread.currentThread().isInterrupted()) break;
				if (!context.getPackageName().equals(resolveInfo.activityInfo.packageName) &&
					(BuildConfig.DEBUG || !"com.lumatv.launcher.debug".equals(resolveInfo.activityInfo.packageName)) &&
					!knownPackages.contains(resolveInfo.activityInfo.packageName)) {
					entries.add(new AppInfo(packageManager, resolveInfo));
					if (debug) high = Math.max(high,android.os.Debug.getNativeHeapAllocatedSize());
					knownPackages.add(resolveInfo.activityInfo.packageName);
				}
			}
		}

		if (debug) android.util.Log.i("LumaTV", "catalog native KiB start=" + start/1024
				+ " queried=" + queried/1024 + " labelHigh=" + high/1024
				+ " end=" + android.os.Debug.getNativeHeapAllocatedSize()/1024);
		return entries;
	}

	public static List<AppInfo> loadApplications(Context context, boolean includeHidden) {
		List<AppInfo> entries = CatalogStore.snapshot(context);
		if (Thread.currentThread().isInterrupted()) return entries;
		entries.addAll(new Shortcuts(context).load());
		entries.addAll(new Folders(context).load());
		if (!includeHidden) {
			Protection protection = new Protection(context);
			Iterator<AppInfo> items = entries.iterator();
			while (items.hasNext()) {
				if (protection.isHidden(items.next().getId()))
					items.remove();
			}
		}
		Collections.sort(entries, new Comparator<AppInfo>() {
			@Override
			public int compare(AppInfo lhs, AppInfo rhs) {
				return lhs.getName().compareToIgnoreCase(rhs.getName());
			}
		});
		return entries;
	}

	public static Intent getLaunchIntentForPackage(Context context, String packageName) {
		PackageManager pm = context.getPackageManager();
		Intent launchIntent = getHomeIntent(context, packageName, false);
		if (launchIntent == null)
			launchIntent = pm.getLaunchIntentForPackage(packageName);

		if (launchIntent == null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
			launchIntent = pm.getLeanbackLaunchIntentForPackage(packageName);
		}

		if (launchIntent == null)
			launchIntent = getHomeIntent(context, packageName, true);
		return launchIntent;
	}

	private static Intent getHomeIntent(Context context, String packageName, boolean fallback) {
		Intent intent = new Intent(Intent.ACTION_MAIN);
		intent.addCategory(Intent.CATEGORY_HOME);
		intent.setPackage(packageName);
		List<ResolveInfo> activities = context.getPackageManager().queryIntentActivities(intent, 0);
		for (ResolveInfo activity : activities) {
			if (fallback || activity.priority >= 0) {
				intent.setClassName(activity.activityInfo.packageName, activity.activityInfo.name);
				intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED);
				return (intent);
			}
		}
		return (null);
	}
}
