# LumaTV system integrations · Phase 05

## CVTE intent inventory

Read-only checks on CVTE_MSD338_1G used adb shell dumpsys package, pm path and aapt dump xmltree on the installed system APK manifests. Local inspection copies were kept out of the source tree. No hidden binder calls, firmware changes, default changes or privileged settings are required.

| Entry | Advertised contract | TV observation |
|---|---|---|
| TV sources | android.intent.action.INPUTSOURCE with DEFAULT, com.cvte.tv.hotkey/.InputSourceActivity | Opened the OEM input picker. Back dismissed it without switching. |
| Original TV launcher | MAIN with HOME, com.cvte.tv.inspire.oversea/.InspireMainActivity | Opened the original source card screen explicitly. No chooser or preferred-activity change. |
| Wi-Fi | android.settings.WIFI_SETTINGS | CVTE AndroidSettingActivity with NetworkMenuCard focused. Use OK to continue. |
| System settings | android.settings.SETTINGS | Same root activity and network card on this firmware. |
| Image picker | ACTION_OPEN_DOCUMENT on 19+, GET_CONTENT on 14–18, OPENABLE image/* | DocumentsUI returned a readable URI on KitKat. |

No verified public port-selection or live TV action was identified. The modern TV Input Framework is outside this runtime. Control Centre checks resolution, exported status, absence of a required permission and, for CVTE entries, the system app flag and exact component. It hides missing or protected targets. Other TVs may omit these entries. LumaTV debug has no HOME filter.

## Volume and network

Media volume uses the public AudioManager music stream, with Left/Right to step and OK to save the current positive level and set zero. Restore uses the previous level clamped to the current maximum. This is a media volume operation, not hardware mute detection. Unsupported or fixed streams fall back to a status label where identifiable. MODIFY_AUDIO_SETTINGS is a normal permission. No Wi-Fi toggling or network provisioning is performed. The network label describes the active transport, without claiming internet reachability.

## Optional weather

Off by default. Settings offers seven city presets. On opening Control Centre with a city selected, its coarse coordinates are sent to the [Open-Meteo forecast API](https://open-meteo.com/en/docs) for current temperature in Celsius. No device location permission or location sensor is used. The INTERNET permission is declared. For distribution review the provider terms, attribution and the inherited upstream privacy page before release.

At most one attempt per city per hour with a 24-hour labeled fallback. Only an active panel can accept the result. Cached values are private preferences. The request uses platform HttpsURLConnection, no redirects, six-second connect and read timeouts, and an 8 KiB character limit. No custom trust manager or hostname verifier is installed. KitKat TLS negotiation or trust failures, network errors and invalid responses leave cached or unavailable text. No persistent polling or background service.

## Private data and rollback

History is a separate SharedPreferences file with eight package names maximum, ordered by last accepted LumaTV launch request. It is not system task history. Reopening routes through normal protection and discovery checks. The image picker copies up to 32 MiB privately, validates before replacement and requires no continuing URI grant. A disabled photo remains available locally. Choosing Twilight or the system wallpaper changes the LumaTV presentation. The upstream explicit system wallpaper actions remain separate.

Press Home to leave debug. LumaTV.ps1 Uninstall removes only com.lumatv.launcher.debug and its private data. Keep the manufacturer launcher enabled.
