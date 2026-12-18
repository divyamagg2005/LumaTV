# Phase 02 report

LumaTV retains the upstream UI and Apache attribution. AppCatalog now isolates discovery and intent resolution. Debug adds one log sample per Launcher instance, with no service or periodic work. Release alone registers HOME. The original manufacturer launcher, defaults and upstream installation were left untouched.

## Reproduction

Run from the repository root in Windows PowerShell. The script defaults to the target TV. Supply -Serial or -Sdk to override paths as needed.

~~~powershell
.\LumaTV.ps1 Build
.\LumaTV.ps1 Verify
.\LumaTV.ps1 Install
.\LumaTV.ps1 Launch
.\LumaTV.ps1 Memory
.\LumaTV.ps1 Logs
~~~

Output is C:\Users\DIVYAM\Desktop\tv_upgrade\LumaTV\launcher\build\outputs\apk\debug\launcher-debug.apk (2,560,822 bytes). Logs reads buffered LumaTV and AndroidRuntime output without clearing it. AndroidRuntime can include unrelated processes. Check package and PID before sharing.

## Results and limits

- Wrapper assembleDebug and processReleaseMainManifest succeeded offline using the Windows user cache, 1 GiB heap and two workers. Java 8 deprecation and Gradle compatibility warnings remain. No full lint or release signing run.
- aapt confirmed LumaTV, com.lumatv.launcher.debug, minSdk 14 and no HOME under application. Release merged manifest confirmed com.lumatv.launcher and HOME. apksigner verified v1 and v2.
- Installed and launched debug on API 19. ADB activity dumps showed six slots, Down from Apps to slot one, Up to Apps, OK to populated ApplicationList, Right moving selection, Back to home with Settings focused and Left to Apps. Three list visits succeeded. No matching AndroidRuntime crash found in the sampled log.
- Back did not restore Apps focus on the first return. Review focus continuity before redesign. External app execution, physical remote long presses, protection, folder editing, shortcuts and wallpaper changes were not exercised. Upstream store and privacy links remain upstream references. Debug still exposes the inherited home settings shortcut, but cannot become HOME.
- See BASELINE_BENCHMARKS.md for post-discovery memory variation. Matched upstream testing remains outstanding. No Phase 03 changes.

## Rollback

Press Home to leave debug. Run .\LumaTV.ps1 Uninstall to remove only com.lumatv.launcher.debug and its private data. Uninstall was deliberately left unexecuted so the test build remains installed. If a future release is selected as HOME, first restore the original launcher in system settings or clear only LumaTV defaults and select the original on Home. Verify Home works before removing any LumaTV release. Never disable or remove the OEM launcher.