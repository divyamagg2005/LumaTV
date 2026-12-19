param([ValidateSet('Original','Recover','Chooser','Defaults','Restore','Uninstall')]
    [string]$Action='Original',[string]$Serial='192.168.1.5:5555',[string]$Sdk='C:\Android')
$ErrorActionPreference='Stop'
$pkg='com.lumatv.launcher'
function Invoke-RecoveryDevice {
    & "$Sdk\platform-tools\adb.exe" -s $Serial @args
    if ($LASTEXITCODE) { throw 'ADB operation failed' }
}
function Open-Original {
    $result=Invoke-RecoveryDevice shell am start -W -a android.intent.action.MAIN -c android.intent.category.HOME -n com.cvte.tv.inspire.oversea/.InspireMainActivity
    $result
    if (!($result -match 'Status: ok') -or !((Invoke-RecoveryDevice shell dumpsys window windows) -match 'mCurrentFocus=.*com\.cvte\.tv\.inspire\.oversea/')) { throw 'Original launcher not confirmed' }
}
switch ($Action) {
    Original { Open-Original }
    Recover {
        Open-Original
        Invoke-RecoveryDevice shell am force-stop $pkg
    }
    Chooser { Invoke-RecoveryDevice shell am start -W -a android.intent.action.MAIN -c android.intent.category.HOME }
    Defaults { & "$PSScriptRoot\HomePreference.ps1" ClearLuma -Serial $Serial -Sdk $Sdk }
    Restore {
        $apk=Join-Path $PSScriptRoot '.build\recovery\LumaTV-1.0.2.apk'
        if ((Get-FileHash $apk).Hash -ne 'B82B4CE980131D08478A67DFD8875D71F64BBA88C6CD7B03D907D3D8A262A837') { throw 'Recovery APK mismatch' }
        $result=Invoke-RecoveryDevice install -r $apk
        $result
        if (!($result -match 'Success')) { throw 'Reinstall refused. Check certificate and version code.' }
    }
    Uninstall {
        Open-Original
        if ((Read-Host "This deletes production data. Type REMOVE $pkg to continue") -cne "REMOVE $pkg") { throw 'Cancelled' }
        $result=Invoke-RecoveryDevice uninstall $pkg
        $result
        if (!($result -match 'Success')) { throw 'Removal failed' }
    }
}
