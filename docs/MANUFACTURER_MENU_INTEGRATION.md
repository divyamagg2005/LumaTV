# CVTE TV Menu integration

## Evidence

CVTE_MSD338_1G, API 19. The MStar IR receiver's active key layout maps Linux 139 to Android MENU. In the video activity, a standard input keyevent 82 produced the accessibility text “TV Setting”, “1/4”, “Picture”, “Sound”, “Time”, “Setting”. Right moved to 2/4, Left returned to 1/4. No adjustments were made. Available categories depend on the input. No tuner tab appeared here. This is distinct from the Android settings application, the launcher Control Centre and app-specific Menu.

## Invocation

Advertise television.menu only on this tested model and API when the existing watch adapter resolves the system handler com.cvte.tv.setting/.TvSettingActivity. Open MAIN with TV_HOME, wait five seconds on the serial worker with connection cancellation checks, then send one allowlisted MENU key using the existing transport. No factory intent or vendor binder. A second generic Menu remains context-sensitive. Source selection still uses the original Inspire source card. Disconnect the development ADB client for external keys.

Immediate delivery and a 2.4 s delay both failed during video launch. ViewRootImpl logged a dropped Menu due to missing window focus. No automatic retry because Menu toggles state. In the revised debug build a Chrome TV Menu tap from LumaTV completed in 6844.7 ms including transition. The accessibility tree showed TV Setting, Picture, Sound, Time and Setting. The fixed wait is a device-specific mitigation, not a guarantee of focus on a heavily loaded TV.

## Manual entry only

One tap on 1 followed the menu command. At 11:21:32 CVTE HotkeyService recorded root, KEYCODE_MENU. At 11:21:34 it recorded main_menu, KEYCODE_1. WindowManager marked the digit unhandled and the menu stayed visible. This proves ordered arrival at the manufacturer service. It does not establish acceptance of a service sequence. No code was requested, stored or run. Timing thresholds and physical IR equivalence remain unknown. Wait for the menu before entering digits. No factory changes, power operations or Bootup checks that write to the TV.