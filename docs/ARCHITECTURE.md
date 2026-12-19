# LumaTV architecture

Derived from [LauncherTV](https://github.com/alescdb/LauncherTV) by Alexandre Del Bigio. Retain LICENSE and NOTICE with distributions. Java and resource namespace remains org.cosinus.launchertv. Android installation and private data use the variant application ID.

## Entry and lifecycle

Launcher (support FragmentActivity) initializes Setup defaults once, inflates activity_launcher and installs ApplicationFragment only for a fresh state. Resume restores immersive mode and background. Destroy releases HomeImage. The fragment refreshes slots and clock and registers preference, package, storage and optional battery/network updates on resume. Pause stops observers and clock callbacks. DeviceDiagnostics samples only on first focused window per debug activity instance.

## Ownership and flow

- AppCatalog owns PackageManager queries and intent resolution extracted from Utils. It combines MAIN HOME, LAUNCHER and LEANBACK_LAUNCHER, defers negative-priority homes, excludes self and duplicates by package, adds Shortcuts and Folders, filters hidden entries and sorts by name. ProtectionSettings can include hidden entries. AppInfo represents each item.
- ApplicationList loads entries asynchronously and binds ApplicationAdapter. ApplicationFragment and Folder dispatch selections. Package resolution tries explicit preferred HOME, normal launch, API 21+ Leanback then fallback HOME. Folder and shortcut IDs have separate dispatch paths. No CVTE-specific APIs or package allowlist found. OEM home discovery uses standard intents.
- ApplicationFragment owns grid construction and setApplicationOrder. Four explicit next-focus IDs link weighted cells to neighbors, apps, settings and optional IP. Refresh restores position or a surviving view with settings as fallback. ApplicationView delegates Menu to its listener and other keys to framework handling. Click and long-click remain fragment actions. XML selectors render focus and press states. Utils converts dp.
- Setup reads default SharedPreferences and seeds private slot preferences from an empty default array. Folders and Shortcuts share slot storage. Protection uses separate protection preferences with Unlock and ProtectionSettings. Preferences and SliderPreference control layout, indicators and background. No automatic migration across package IDs.
- HomeImage imports through a temporary file and samples a private files/home_image for fit or crop. Launcher controls wallpaper visibility. Background handles explicit system wallpaper changes. Network owns connectivity and IP reporting. ShortcutReceiver handles legacy installs and AddShortcut handles confirmation with PinShortcut for newer devices. Treat exported inputs as untrusted.

Keep focus policy in the fragment and rendering in views. Package resolution, device sampling and storage need no service or injection framework.

## Phase 05 · Local TV features

ApplicationFragment keeps the active launch origin for Search, Recent and Applications. These routes reuse ApplicationList, its lifecycle-bound LoadTask and the same AppInfo objects for every filter update. Search keeps a view-local query and supports a three-row Latin keyboard. Recent joins LaunchHistory package IDs to the current visible catalog. Folder and home launch paths record accepted startActivity calls. History contains no intent extras, shortcuts or system task data.

ControlCentre is an internal Activity. Its launch shortcuts resolve exported components at runtime. PanelWidgets binds time, network transport, process memory and optional weather to a visible panel. It removes its minute callback on pause and cancels the optional request. Weather uses a weak owner, bounded input and a per-city timestamp. No service is added.

Launcher owns a single delayed idle callback. Only a focused, resumed home may enter the black clock overlay. An incoming key dismisses it and its key-up is consumed. The original focused view is retained while the overlay exists. The home clock callback pauses beneath the overlay. Leaving the activity removes it. HomeImage owns private imports and sampled decode. The dim layer sits between image and controls so text stays bright. See [system integrations](SYSTEM_INTEGRATIONS.md).
## Luma Remote

The optional API 19 service starts from the launcher or a system broadcast after explicit opt-in. RemoteSettings manages the server and displays active connections. From 1.1.1, enabled service access is open to the whole private subnet without pairing. Local browser assets in launcher/src/main/assets/remote use the same protocol as the test client. See [service architecture](REMOTE_ARCHITECTURE.md), [protocol](REMOTE_PROTOCOL.md) and [input limits](REMOTE_INPUT_ENGINE.md). ZXing provides local QR encoding. No internet, Node runtime, desktop ADB client or external server is needed during use.