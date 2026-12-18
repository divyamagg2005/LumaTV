param(
    [ValidateSet('Build','Verify','Install','Launch','Memory','Logs','Uninstall')]
    [string]$Action = 'Build',
    [string]$Serial = '192.168.1.5:5555',
    [string]$Sdk = 'C:\Android'
)
$ErrorActionPreference = 'Stop'
$package = 'com.lumatv.launcher.debug'
$apk = Join-Path $PSScriptRoot 'launcher\build\outputs\apk\debug\launcher-debug.apk'
$tools = Join-Path $Sdk 'build-tools\37.0.0'

function Invoke-Device {
    & "$Sdk\platform-tools\adb.exe" -s $Serial @args
    if ($LASTEXITCODE) { throw 'ADB command failed' }
}

function Test-DebugApk {
    $info = & "$tools\aapt.exe" dump badging $apk
    if ($LASTEXITCODE -or !($info -match "^package: name='com\.lumatv\.launcher\.debug'") -or
        !($info -match "^sdkVersion:'14'") -or !($info -match '^application-debuggable')) {
        throw 'Unexpected APK identity, debug flag or minimum SDK'
    }
    $info -match '^(package:|sdkVersion:|application-label:|launchable-activity:)'
    $tree = & "$tools\aapt.exe" dump xmltree $apk AndroidManifest.xml
    if ($LASTEXITCODE -or !(($tree -join "\n") -match '(?s)E: application.*android.intent.category.LAUNCHER') -or
        (($tree -join "\n") -match '(?s)E: application.*android.intent.category.HOME')) {
        throw 'Check launcher filters'
    }
    $signature = & "$tools\apksigner.bat" verify --verbose $apk
    if ($LASTEXITCODE -or !($signature -match '^Verified using v1 scheme .*: true') -or !($signature -match '^Verified using v2 scheme .*: true')) { throw 'APK v1/v2 verification failed' }
    $signature -match '^Verified using'
    $apk
}

switch ($Action) {
    Build {
        & "$PSScriptRoot\gradlew.bat" -p $PSScriptRoot --max-workers=2 :launcher:assembleDebug
        if ($LASTEXITCODE) { throw 'Gradle build failed' }
        Test-DebugApk
    }
    Verify { Test-DebugApk }
    Install {
        Test-DebugApk
        $result = Invoke-Device install -r $apk
        $result
        if (!($result -match 'Success')) { throw 'Install failed' }
    }
    Launch {
        $result = Invoke-Device shell am start -W -n "$package/org.cosinus.launchertv.Launcher"
        $result
        if (!($result -match 'Status: ok')) { throw 'Launch failed' }
    }
    Memory { Invoke-Device shell dumpsys meminfo $package }
    Logs { Invoke-Device logcat -d -v time 'LumaTV:I' 'AndroidRuntime:E' '*:S' }
    Uninstall {
        $result = Invoke-Device uninstall $package
        $result
        if (!($result -match 'Success')) { throw 'Uninstall failed' }
    }
}