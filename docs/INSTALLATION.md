# Installing LumaTV on CVTE

Use Windows PowerShell, the existing JDK and wrapper, Android SDK at C:\Android and Build Tools 37.0.0. Run scripts from this directory's parent. If local policy requires it, invoke scripts with powershell -NoProfile -ExecutionPolicy Bypass -File .\Release.ps1 Verify. The target defaults to 192.168.1.5:5555.

## Signing and builds

- Release.ps1 InitKey is for first-time provisioning only. It has already run. The private PKCS12 and DPAPI password are in %LOCALAPPDATA%\LumaTV\Signing, restricted to the Windows user. Keep both files private. The password file requires this Windows profile. A copy of it alone cannot recover the key on another machine. Before replacing the laptop or profile, export a separately encrypted recovery copy using a trusted password manager and verify recovery against the certificate digest. Never print passwords into logs. No portable backup is included here.
- Run .\Release.ps1 Build for an unsigned Gradle release followed by signing and verification. Use Sign only with a known fresh unsigned build. Verify checks identity, version, min SDK, debug flag, HOME and signatures. The production artifact is launcher\build\outputs\apk\release\LumaTV-1.0.0.apk. Update the version checks, archive names and digest pins deliberately for future releases.
- Run .\LumaTV.ps1 Build for the separate development APK. Never use a debug certificate to update production. Version code 203 follows inherited 202 even though the public LumaTV version now starts at 1.0.0.
- Verify the target with C:\Android\platform-tools\adb.exe -s 192.168.1.5:5555 shell getprop ro.product.model. Run .\Release.ps1 Install then .\Release.ps1 Launch. The explicit activity launch does not select a HOME default. Use Memory and Logs for spot checks.
- Only with approval, inspect using .\HomePreference.ps1 Inspect and run .\HomePreference.ps1 SelectLuma on this exact firmware when the resolver is active. Confirm with adb shell dumpsys package preferred-xml and a standard HOME intent. Use [recovery](ROLLBACK.md) to reverse it. Reboot requires separate coordination.

## Manual preference migration

The production sandbox cannot read debug preferences. Compare the two interfaces and reproduce choices using the remote. No shared storage bridge, exported importer or debug credentials are needed. Private Phase 06 snapshots under .build\recovery are reference only. Never copy raw XML into production.

Set a six-by-one dock, names visible, margins 5. Hold OK on a favorite to replace or move it. Restore YouTube, Netflix, Prime Video, Hotstar, Gaana and Multimedia in that order. Use Twilight, zero dimming and no custom image. For a custom photo select the original again in Wallpaper and photos and choose Fit. The system wallpaper does not need to change. Keep date and network visible, battery and IP hidden, screen always on, motion enabled, automatic clock and weather off. The user chose Balanced for production. Debug remains Enhanced. Recreate any private folders, PIN and shortcuts manually. Recent history is per installation. Do not migrate session data or cached weather.


## Native KitKat selection

The chooser on this CVTE build hides the Always and Just once button bar. Selecting the row alone opens LumaTV once. The installed pm command lacks a HOME selector. The shell UID 2000 already has android.permission.SET_PREFERRED_APPLICATIONS. HomePreference.ps1 uses the installed JDK, API 19 android.jar and D8 to build a one-shot shell utility from tools/HomePreference.java. No additional app, permission grant, root or service is installed.

The helper uses app_process and reflects ActivityThread to obtain a Context. Package operations use public KitKat PackageManager methods. A temporary per-process ANDROID_DATA directory in /data/local/tmp provides a writable Dalvik cache. The script removes its unique staging directory after execution. No global environment or system partition is modified.

Inspect queries all matching HOME components. SelectLuma checks model, OS, shell identity, existing permission, resolver, OEM candidate and non-debuggable production component before using addPreferredActivity with all candidates and the best match. ClearLuma requires production to be the current HOME and calls clearPackagePreferredActivities only for com.lumatv.launcher. That clears any preferred intents for this package. Only HOME was recorded on the tested device. Both actions check resolution afterward. Adding or removing another HOME candidate can invalidate Android's saved choice.
