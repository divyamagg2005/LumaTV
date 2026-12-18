# Phase 07 • LumaTV v1.0.0

## Checkpoint and artifact identity

The initial tree was clean at 784432816a5f86601d25214f4e6fed51ee19df24. Reviewed AGENTS, code, existing Phase 02–06 reports and device integration notes. No separate 00/01 reports were present. The local ignored .build/recovery directory holds phase06-source.zip, phase06-debug.apk, two private preference snapshots and LumaTV-1.0.0.apk. APKs and keys are excluded from Git.

| Artifact | SHA-256 |
|---|---|
| Phase 06 debug, installed separately | 131C1585B3A244C6D0A48C37753A9D046E66E90F8DEA0DEF1AD24E5573F04C69 |
| 1.0.0 debug build | DF02BC84515C8C05F09032AF0CC610C62808CBA46CD4E0A95643683BE125CF8F |
| 1.0.0 release and recovery copy | 426A566930C531F04B91B80D04B1876D1A3C644DABAA2F2C5C090C88A8B83BFF |
| Production certificate | A39821089EAF233476B10B2CAA95A0764DECB919849EC6C123D1D91DD9DABBF1 |

Gradle built both variants with two workers. Release lint initially required explicit exported=true on the HOME overlay. Corrected and rebuilt with 0 errors, 12 warnings (see [Phase 06 review](PHASE_06_REPORT.md)). Both APKs use min SDK 14 and version code 203. Debug has no HOME filter. Production has MAIN/HOME/DEFAULT, is non-debuggable and uses the dedicated RSA key. APK v1 and v2 verified. The existing TV debug package was left at Phase 06. Production was installed via Release.ps1 and explicitly launched on CVTE_MSD338_1G, Android 4.4.4 API 19. Package manager confirmed version 1.0.0 and no DEBUGGABLE flag.

## Balanced comparison

| Observation | Phase 06 final | Production |
|---|---:|---:|
| APK | 4.14 MiB | 2,078,510 bytes (1.98 MiB) |
| ADB startup | 882 ms | 1,123 ms fresh, 819 ms after reinstall |
| Idle PSS | 7,350 KiB | 7,645 fresh, 7,043 after reinstall |
| Highest sampled inside three library visits | 18,347 KiB | 10,268 KiB |
| Settled PSS | 9,936 KiB | 9,941 KiB |

PID 30895 after recovery reinstall. Dalvik/native allocations 3,239/3,427 KiB at idle and 4,478/3,850 KiB settled. Early, populated and returned PSS readings in KiB were 9404/9791/12138, 10262/10268/10013 and 10192/10206/9874. A six-second settle followed. The return peak was higher than the library readings. Cold label spikes may fall between probes. These are spot samples, not a claim of a sustained reduction or another 30-cycle run. No FPS or long soak result.

[Installation and signing](INSTALLATION.md) · [Recovery](ROLLBACK.md) · [Release notes](RELEASE_NOTES.md)


## Functional and visual review

Physical 1280 × 720 screenshots were reviewed with the Apple Design Skill's focus, contrast and hierarchy guidance adapted to D-pad navigation. The [home screen](screens/phase07-home.png) retained the inset clock, dark six-tile dock and pale selection ring. All six existing favorites matched in order on the fresh profile. [Application discovery](screens/library-phase07.png) populated 24 visible positions. The distant [Settings tile](screens/phase07-selection.png) opened CVTE AndroidSettingActivity. Back restored Applications. [Recent](screens/phase07-recent.png) showed Settings. [Search](screens/phase07-search.png) filtered on A with one keyboard outline. Truncated long labels remain a limitation. No redesign was needed.

[Control Centre](screens/phase07-controls.png) showed Balanced, Wi-Fi and media level 18. The level changed to [17](screens/phase07-down.png), [zero](screens/phase07-mute.png) and [18](screens/phase07-restored.png) through mute, restore and step controls. This verifies media stream feedback, not acoustic output. The [OEM input overlay](screens/phase07-sources.png) opened com.cvte.tv.hotkey/.InputSourceActivity and Back closed it without switching. The OEM overlay had faint labels over the panel. [Global Launcher](screens/phase07-original.png) opened from Controls and explicit production relaunch restored focus to Controls. The built-in [system background](screens/phase07-system.png) was displayed via the local Twilight toggle. The system wallpaper itself was untouched. Custom photo import was not repeated for this release.

## Recovery checks

The pre-install HOME intent displayed the [Android resolver](screens/phase07-before.png). After installation and explicit launch, dumpsys package preferred-xml still showed an empty preferred-activities element. The OEM package was installed, unblocked and enabled by default. Rollback.ps1 Original and Recover verified its foreground window. Recover stopped production only. Restore successfully reinstalled the SHA-256 checked release with -r and the application launched again. No destructive removal or data clearing was tested. The production key and account-bound credential are outside the repository. No independent portable escrow was created.


## Preference migration and HOME

The debug profile stayed Enhanced. Per the user's choice production switched from [Balanced to Enhanced](screens/phase07-quality.png) and [back to Balanced](screens/phase07-balanced.png) during validation. Restored Twilight, names, date, Wi-Fi, normal motion, screen always on, dimming 0%, idle clock off and weather off. Recent and private history are independent. The [automatic clock](screens/phase07-clock.png) appeared after leaving [Settings focused](screens/phase07-waiting.png) at 19:09:59 until 19:13:05. Left dismissed it without moving focus. [Final preferences](screens/phase07-finalprefs.png) show the clock off again.

After explicit approval, the [native chooser](screens/phase07-chooser.png) opened [LumaTV](screens/phase07-select.png) once and still returned the resolver on the next HOME intent. The button bar was GONE. An injected Home key before preference selection reached CVTE TvSettingActivity. The package details URI could not resolve and the bare settings action opened generic settings. The tested alternative uses [Android PackageManager](INSTALLATION.md#native-kitkat-selection). The first read-only helper attempt aborted in a separate app_process before loading the class because the system Dalvik cache was unwritable. Temporary private cache staging resolved this without changing system permissions.

The shell reported the three candidates Global Launcher, upstream Simple TV Launcher and production LumaTV. Inspect resolved the Android chooser. SelectLuma recorded production. Rollback.ps1 Defaults returned resolution to ResolverActivity with an empty preference list. SelectLuma then restored production. Android preferred-xml contained com.lumatv.launcher/org.cosinus.launchertv.Launcher with HOME. Global Launcher remained explicitly accessible. An implicit HOME launch from it returned to production and [ADB KEYCODE_HOME from Applications](screens/phase07-homebutton.png) returned to the dock. The physical remote itself was not instrumented. Pre-reboot event logs showed no production crash or ANR. The prior debug replacement crash belongs to Phase 06.


## Deployment and reboot result

**Installed and preferred for standard Android HOME.** The user separately authorized preference selection and reboot. The reboot put this TV in standby. The user woke it with Power. ADB reconnected at 192.168.1.5:5555 with sys.boot_completed=1 and uptime 49.87 s. Before any explicit launch, [LumaTV was foreground](screens/phase07-boot.png) and preferred-xml retained the production HOME. Post-boot PSS was 7,834 KiB with Dalvik/native allocations 3,256/3,470 KiB. Available events showed one production process start (2070), no corresponding crash, ANR or process death through the final check. This is one boot observation.

[Preferences after wake](screens/phase07-persisted.png) and the six favorites matched the expected Balanced, Twilight and normal-motion profile with the clock disabled. Controls reopened the enabled OEM launcher. From that launcher the injected Home key triggered android.intent.category.TV_HOME at 19:22:53 and opened com.cvte.tv.setting/.TvSettingActivity. This vendor route is separate from Android HOME. A standard HOME intent returned to LumaTV, confirmed by foreground window and activity despite am reporting the previous task during the transition. [Final TV state](screens/phase07-final.png) has the first favorite focused. Both debug and production remain installed. ADB remained connected. No vendor key remapping, AC power adjustment, firmware change, network configuration or security hardening was performed.
