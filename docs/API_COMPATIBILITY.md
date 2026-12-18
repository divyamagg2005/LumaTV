# Compatibility

The launcher module compiles and targets SDK 37 with Build Tools 37.0.0 and Java 8 source compatibility. Runtime floor remains 14. API 19 is the required TV test. Existing appcompat-v7 25.4.0 supplies support fragments and views. Checkstyle and Coveralls are build tools. Debug coverage instrumentation is off for memory comparisons.

Immersive flags start at 19. Generated view IDs use a pre-17 fallback. Leanback category queries use a string constant, while the launch method requires 21. Network has legacy enumeration below 21. Background uses the older wallpaper path below 24. Pinned shortcuts require 26 and legacy broadcasts remain separate. Diagnostics use framework APIs available by 14.

Run .\LumaTV.ps1 Build and Verify before deployment. Verify checks package, debug flag, SDK floor, activity categories and v1 with aapt and apksigner. A HOME query grants visibility on newer devices and does not register an activity. Release adds HOME via its source overlay. Verify any separately signed release before distribution. Modern target behavior and OEM settings handlers require separate testing.