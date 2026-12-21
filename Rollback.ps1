param([ValidateSet('Original','Recover','Chooser','Defaults','Restore','RemoteHelp','Uninstall')]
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
    RemoteHelp {
        Write-Output 'Open the sliders on HOME, select Luma Remote, then Disable server. Access is LAN-wide from 1.1.1. Recover force-stops production temporarily.'
    }
    Restore {
        $v=Invoke-RecoveryDevice shell dumpsys package $pkg
        if (($v -join ' ') -match 'versionCode=(\d+)' -and [long]$Matches[1] -gt 207) {
            throw 'Android blocks downgrade. Disable remote or use a same-signer higher-code recovery build. Uninstall requires separate consent and loses data.'
        }
        $apk=Join-Path $PSScriptRoot '.build\recovery\LumaTV-1.1.1.apk'
        if ((Get-FileHash $apk).Hash -ne '018F3D2113B442F613D499234E7A807CBB6E3D35AE4D32FB094B0EA754E3137C') { throw 'Recovery APK mismatch' }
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
