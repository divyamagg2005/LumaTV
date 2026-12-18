# CVTE AC power recovery audit

18 December 2026 · CVTE_MSD338_1G · 192.168.1.5:5555 · Read-only

**The installed firmware implements an AC power-on selector. The strongest candidate for automatic startup is GENERAL SETTING → POWER MODE → Bootup in the manufacturer's factory menu.** The control, its three choices and the underlying AC power handler are present on this TV. No one opened the factory menu during this audit. The live selection, visibility on this particular unit and physical response to AC restoration remain unverified.

The owner reports a red indicator on AC restoration and a green indicator only after infrared Power. That is consistent with standby, but could also reflect a remembered off state or a board-specific override. It does not establish the saved mode. Android HOME selection happens later. Changing LumaTV or a screen timeout would not establish how the board starts when mains power returns.

## Device identification

| Evidence | Observed value |
|---|---|
| Manufacturer, brand and model | CVTE, meplna, CVTE_MSD338_1G |
| Board configuration | ro.cvte.boardname, ro.cvte.boardstr and ro.CVT_DEF_STR_BOARD all report BD_TP_MS338_PC821 |
| Product and platform | CVTE_MSD338_1G_PC821, messi, mstar_6a338, armeabi-v7a, EMMC |
| Firmware | Android 4.4.4, API 19, incremental 1.0.0, user/test-keys |
| Build and OTA | ee5f9fc0_20171207_132626, meplna_1.0.0_8G_ee5f9fc0_20171207_132626, OTA 20171207_132626 |
| Build date and kernel | 7 December 2017 13:35:39 CST, Linux 3.10.40 #20 |
| Display | Android wm size reports 1280 × 720. Firmware panel profile FullHD_CMO216_H1L01 and sys.panel dimensions 1920 × 1080 describe a different layer. |
| Android HOME | preferred-xml still identifies com.lumatv.launcher/org.cosinus.launchertv.Launcher |

These are firmware identifiers. There was no enclosure inspection. The build fingerprint contains CVTE_MSD338_512M despite the 1G model and PC821 product properties. Neither that discrepancy nor the display profile is a reason to change a board or panel setting.

## Evidence from this exact firmware

The TV was awake. I used targeted ADB reads of properties, package metadata, services, existing logs, power state and readable files. I copied the installed system APKs and framework files to a temporary Windows directory for offline inspection with SDK aapt, dexdump and read-only DEX table analysis. Method names describing writes below are static evidence only. No TV process was started to execute manufacturer code.

### The control exists in working code

1. The enabled package com.cvte.tv.factorymenu v1.0.0 is installed at /system/app/cvte-ui-factorymenu.apk. Its RootFragment adds generalSetting. RootFragment$12.clickTargtFragment resolves to GeneralSettingFragment. English resources 0x7f06010b and 0x7f06006d label it GENERAL SETTING.
2. GeneralSettingFragment.onAttach creates powerMode with label POWER MODE (0x7f060080). Its initItems adds that row only if CvteFacAPI.isEnable_agingApi() succeeds. That check is for a non-null TV service interface. **Do not enable board aging or aging mode.** The implementation is registered by the installed TV service and that service was running. Actual binding in a newly opened factory menu was not tested.
3. GeneralSettingFragment$1 reads and changes the selection through SystemAgingGetPowerMode and SystemAgingSetPowerMode. Its range is str_arr_power_mode (0x7f05000c). The API wrapper uses the EnumAcPowerMode ordinal. The installed cn.cvte.tv.api.odex enum initializer has the corresponding order, Standby, Bootup, Memory. The APK's separate assets/facmenu_config.xml lists direct, second and memory in a different order. The displayed control uses the resource array.
4. In /system/app/cvte-tv-service.apk, TVApiFactoryAutoTestImpl.eventSystemAgingGetPowerMode reads the vendor environment entry CEnv_PowerMode. The getter compares strings and returns the named AC power enum. The paired setter also references that entry. The values below are for interpreting the code only.

| Displayed English text | Service enum suffix | Environment string in getter | Expected behavior |
|---|---|---|---|
| Stanby (firmware spelling) | STANDBY | 2 | Remain in standby awaiting Power, comparable to Secondary |
| Bootup | BOOTUP | 0 | Request startup on AC restoration, comparable to Direct |
| Memory | MEMORY | 1 | Likely recall the preceding power state. Exact persistence rules unknown. |

**Do not use the array index or the firmware default as an environment value.** The menu index, service string and build property are distinct. The mappings above establish firmware intent. They cannot prove what the power controller or bootloader will honor after loss of AC.

### Current power state and limits

- Both getprop and /system/cvte.prop show ro.CVT_DEF_POWERON_MODE=3. The service getter above handles 0, 1 and 2. No verified translation from the build default 3 to the live selection was established. getprop CEnv_PowerMode returned blank. The filtered kernel command line and recent logs did not disclose the current mode. No environment tool, raw partition read or vendor Binder call was used.
- Other properties include ro.CVT_DEF_BOOT_MODE=2, ro.CVT_DEF_SOURCE_MODE=2, ro.bootmode=unknown, ro.CVT_EN_TCL_FACTORY_SETTING=0, mstar.str.enable=false, mstar.pvr.standby.recording=false and both persist.sys.AgingMode and persist.sys.BoardAgingMode at 0. None independently identifies the current AC recovery policy.
- dumpsys power showed Awake, screen on, mIsPowered=true, mStayOn=false and screen-off timeout −1. Settings reads confirmed system screen_off_timeout=−1 and global stay_on_while_plugged_in=0. This KitKat settings command lacks namespace listing. Reading /sys/power/state was permission denied and was not retried with elevated access.
- /config/ui_config/menu_tree.xml contains a sleep timer, a commented auto-standby timer and HDMI-CEC power controls. No equivalent AC-restoration selector surfaced in the reviewed consumer menu files. The CEC settings, sleep timers and suspend-to-RAM option serve different purposes.

### Software inventory and engineering access

| Component | Finding |
|---|---|
| com.cvte.tv.setting / mepl_tvsetting.apk | TV menu and MainMenuFragment numeric key handler |
| com.cvte.tv.hotkey / mepl_tvhotkey.apk | CvteFactoryManager includes customer-specific key handling. persist.sys.EnterCusFacMenuStep was blank. No alternative sequence verified. |
| com.cvte.tv.factorymenu | RootActivity advertises cvte.factory.intent.action.FactorymenuActivity with DEFAULT. The same package has calibration and product information actions. None was invoked. |
| com.cvte.tv.api.impl | Running com.cvte.tv.api.TvApiService, with middleware registration for TVApiFactoryAutoTestImpl |
| Other installed packages | cn.cvte.tv.factory.autotest, com.cvte.tv.ucservice, com.cvte.tv.androidsetting, com.mstar.miscsetting, com.mstar.tv.service and com.mstar.android.providers.tv |
| Service registry | Android power, MStar tv, mstar.FactoryManager, mstar.TvManager, mstar.TimerManager, mstar.databasemanager, mstar.cecmanager and mstar.pvrmanager |
| MStar framework | com.mstar.android.odex contains AC power-mode symbols. No MStar manager method was called. |

**Most strongly supported remote route, untested:** use the manufacturer's TV main menu and enter **1 1 4 7** on the numeric remote. The relevant screen is the TV menu handled by MainMenuFragment. LumaTV Settings and the separate Android settings dashboard do not establish that context. MainMenuFragment.onCreate obtains factory_password with fallback 1147. The packaged assets/setting.properties agrees. The readable /config/ui_config/setting.properties contains no factory_password override. MainMenuFragment.onKeyDown collects numeric keys, compares the configured sequence and resolves the factory action registered by RootActivity. Physical key routing and menu availability remain unverified. No key sequence was transmitted.

The [4PDA MSD338 discussion](https://4pda.to/forum/index.php?showtopic=848333&st=2080) describes a Russian build with User Settings → Power On Mode and distinguishes STR from AC startup. It is a useful lead for a related board. [Electronica PT's TP.MS338.PC821 listing](https://www.electronica-pt.com/service-mode?chassis=TP.MS338.PC821) lists multiple codes, including Menu → 1147. The installed handler and resource labels are stronger evidence for this unit. There is no reason to try additional codes during this audit.

## Does standby keep Android or ADB alive?

**Do not depend on ADB being reachable in red-light standby.** During the [previously authorized Phase 07 reboot](PHASE_07_REPORT.md#deployment-and-reboot-result), the TV entered standby, network ADB was unavailable and the owner woke it with the remote. ADB reconnected with boot completed and uptime 49.87 seconds. That history and mstar.str.enable=false are consistent with a cold-start path. A reboot into standby is different from ordinary infrared standby. Loss of Wi-Fi alone cannot establish whether Android was powered down, suspended or running without networking. This audit sampled only the awake state and cannot settle that distinction.

## Proposed reversible trial — pending separate approval

1. First authorize inspection only. With the original remote, verify the TV main menu and the sequence above. Photograph the original GENERAL SETTING → POWER MODE value before pressing any adjustment key. A selection can take effect immediately. If the path or labels differ, the value is unclear or Bootup is already selected, stop and exit without changes.
2. Only after explicit change approval, select **Bootup** on that single row. Leave STR, aging, panel, calibration, resets, startup input and all other controls untouched. Exit normally and check the displayed choice again. No direct storage writes or automated factory intents are proposed.
3. A separate approved AC-restoration test is required to establish behavior. Record the previous operating state, indicator sequence, whether Power was required and whether Android then reaches LumaTV. A software reboot alone cannot verify AC recovery.
4. To reverse the trial, use the same menu to restore the photographed value exactly and verify it. Do not assume the original selection was Stanby. If access is lost or the menu is different, stop and obtain manufacturer service guidance. A factory reset is not a rollback procedure.

## Evidence fingerprints

SHA-256 of the installed packages inspected locally:

- cvte-ui-factorymenu.apk — 8A7071FB55C4D0858E86B90E8F58195E0A01A46F270140D336B6D3A3E99B6E03
- mepl_tvsetting.apk — F71087D73941849DFFB2626601D11201A8022BD2C8108B7B8981DC84830049A1
- cvte-tv-service.apk — 07F3194CCA3893517070F2B622AD2703485CB5FFC9DA892B722E1CDECD08FBB4
- mepl_tvhotkey.apk — 0EB726D8124B442853B9B1ECC1F35EA6F262FEC676AE422AA4F3263284014644

The final read showed the TV awake with LumaTV still preferred for Android HOME. No settings, network, ADB, launcher, firmware, power state or persistent device storage changes were made by this investigation. No reboot, standby, menu activation or AC test was performed.
