## Version 1.1.1 update

The original evidence below is historical. Native focused-window navigation, tap and swipe now precede the external KitKat adapter. HOME uses the default Android HOME intent. The Sources button opens the manufacturer Source card to avoid the reproduced hotkey timeout. No PIN or bearer token. See [current measurements](REMOTE_OPTIMIZATION_REPORT.md).

# Luma Remote capability matrix

A shell process and a package UID have different authority. The bridge below means a local, fixed-command request to the already enabled KitKat daemon. The app itself has no INJECT_EVENTS permission. An accepted key does not prove a particular receiving app consumed it.

| Feature | Execution method | Required permissions | ADB shell result | Android application process result | Physical TV verification | Supported / Partial / Unsupported | Limitations |
|---|---|---|---|---|---|---|---|
| D-pad | Fixed key events | Existing shell session via loopback, INTERNET | Navigation observed | Debug UID 10047 sent four directions | Dock changed, Settings Network → Time | Supported | Laptop ADB connection competes |
| OK | Key 23 | Same | Prior visits | Opened production library | ApplicationList in foreground | Supported | Focus dependent |
| Back | Key 4 | Same | Returned from Settings | Returned from library | Activity event log | Supported | Firmware controls task history |
| Home | Key 3 | Same | Phase 07 | Sent and production HOME observed | Yes | Partial | TV_HOME vendor routing varies |
| Menu | Key 82 | Same | Accepted | Sent | No independent effect established on all targets | Partial | Contextual |
| Audio ± and mute | AudioManager | MODIFY_AUDIO_SETTINGS | No shell required | Existing ControlCentre verified | Phase 07 stream 18,17,0,18 | Supported | Zero and restore, not hardware mute |
| Launch and source picker | Explicit resolved intents | Exported unprotected system components | am start works | Existing app works | Settings and HDMI 1.0.2 | Supported | Select with OK |
| Channels | Channel keys | Receiver support | No tuned broadcast test | Unverified | None | Unsupported | Cannot control an HDMI set-top box this way |
| Media | Media keys | Active receiver | No safe configured playback target | Unverified | None | Unsupported | Do not promise playback |
| Keyboard | input text or keyevent | Shell only | Help lists text | Pending input tests | None in A | Unsupported | No Unicode assumption |
| Tap and swipe | touch coordinates | Shell only | Syntax present | Pending input tests | None in A | Unsupported | No raw coordinate endpoint |
| Pointer, double click, drag, right click, scroll | MCE IR mouse, shell roll | No app injection permission | Relative device only | No proven pointer control | No active mouse verified | Unsupported | Roll is not proof of system cursor |
| Screenshots | screencap | Shell or protected permission | Prior PNG captures | Not available to unprivileged UID | Phase 07 home screenshots | Partial | No remote capture |
| Standby, sleep, wake | Firmware | No validated safe API | Deliberately omitted | None | Prior ADB outage | Unsupported | No network wake promise |

09D supersedes pending rows above.

| Feature | Method | Permission | Shell | App | Physical | Status | Limits |
|---|---|---|---|---|---|---|---|
| Keyboard | fixed text and delete | existing loopback | space encoding passed | passed | exact field | Partial | English URL sample |
| Touch | tap, swipe | existing loopback | syntax | passed | fixture events | Partial | no mouse |

09F correction: mark OEM source picker Partial. The app launched the picker and the window gained focus. A subsequent delayed CVTE callback crashed inside the vendor process. See PHASE_09F_REPORT.md. Android HOME resolves correctly but firmware can toggle TV_HOME on Home key.