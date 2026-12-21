# CVTE recovery for LumaTV 1.0.2

Before installation, [Android offered Global Launcher and Simple TV Launcher](screens/phase07-before.png). No permanent winner was observed for the standard HOME intent. Global Launcher is com.cvte.tv.inspire.oversea/.InspireMainActivity. Leave that package enabled throughout.

Run the following from Windows PowerShell at the project root with the existing TV connection.

1. For immediate access use Controls → Original TV launcher or run .\Rollback.ps1 Original. This starts the manufacturer activity explicitly and checks foreground focus. It does not set a preference.
2. If unresponsive, use .\Rollback.ps1 Recover. It verifies the OEM window before stopping only com.lumatv.launcher. Launch again with .\Release.ps1 Launch.
3. Run .\Rollback.ps1 Defaults to clear the LumaTV package preference only. This restores the previous Android resolver without deleting data. Run .\Rollback.ps1 Chooser and select Global Launcher or run Original. On this firmware Chooser sends a normal HOME intent, so it opens the preferred app directly while a preference exists. The chooser hides Always and Just once. The vendor settings screen did not resolve the package details URI. Do not rely on a Clear defaults button.
4. For removal, first record settings and verify OEM access. Run .\Rollback.ps1 Uninstall and read the typed confirmation. This targets production alone and erases its private files, local history, photos and protection settings. Debug and the upstream launcher are separate.
5. For recovery use .\Rollback.ps1 Restore with the archived, hash-pinned production APK. It requests a data-preserving reinstall. Android requires matching signing identity and normally a nondecreasing version code. For an older code, rebuild the stable source with a higher code using the same key, or explicitly uninstall first and accept data loss. Never force a downgrade. The Phase 06 APK is a debug-only fallback, not a production update.

See [installation](INSTALLATION.md) for manual preference restoration. In-place updates retain preferences. Protect local recovery files independently of Git and Gradle clean. No reset, root, partition changes or network changes are needed.


After reboot the CVTE Home key from Global Launcher invoked TV_HOME. It can open the vendor TV interface even when Android HOME is set correctly. Use .\Release.ps1 Launch for deterministic production access or .\Rollback.ps1 Original for Global Launcher. The Defaults action was tested on this TV and returned Android to its pre-install chooser. It requires the helper source, JDK, Android 19 SDK and Build Tools described in INSTALLATION.md. It does not clear user data.

## Luma Remote 1.2.0

Open the sliders icon → Luma Remote → Disable server. This stops LAN control and future automatic startup without changing the launcher profile. There are no individual pairings. Rollback.ps1 RemoteHelp prints the same steps. Recover opens Global Launcher and stops LumaTV temporarily. Reopening an enabled launcher can start the service again.

The verified signed recovery copy is .build/recovery/LumaTV-1.1.1.apk, SHA-256 018F3D2113B442F613D499234E7A807CBB6E3D35AE4D32FB094B0EA754E3137C. Restore checks its hash and refuses to install 207 over 208. For a data-preserving reversal use verified 1.1.1 source, the existing signing identity and a version code higher than the installed code. Update release verification pins for that build and test debug first. To install the exact older APK, explicit uninstall and loss of production data and defaults are required. Never force downgrade or remove manufacturer packages. Disable LAN control before rollback and verify LAN access after recovery.