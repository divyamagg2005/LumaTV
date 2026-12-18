param([ValidateSet('Inspect','SelectLuma','ClearLuma')][string]$Action='Inspect',
    [string]$Serial='192.168.1.5:5555',[string]$Sdk='C:\Android')
$ErrorActionPreference='Stop'
$android=Join-Path $Sdk platforms\android-19\android.jar
$work=Join-Path $PSScriptRoot 'build\home19'
New-Item -ItemType Directory -Force $work | Out-Null
& javac.exe -source 8 -target 8 -classpath $android -d $work "$PSScriptRoot\tools\HomePreference.java"
if ($LASTEXITCODE) { throw 'Java compilation failed' }
& "$Sdk\build-tools\37.0.0\d8.bat" --min-api 19 --lib $android --output "$work\home.jar" "$work\HomePreference.class"
if ($LASTEXITCODE) { throw 'Dex compilation failed' }
function Invoke-HomeDevice {
    & "$Sdk\platform-tools\adb.exe" -s $Serial @args
    if ($LASTEXITCODE) { throw 'ADB failed' }
}
$remote='/data/local/tmp/lumatv-home-'+[guid]::NewGuid().ToString('N')+'.jar'
$cache=$remote+'.work'
$remote="$cache/home.jar"
Invoke-HomeDevice shell "umask 077 && mkdir $cache"
try {
    Invoke-HomeDevice shell mkdir "$cache/dalvik-cache"
    Invoke-HomeDevice push "$work\home.jar" $remote
    $result=Invoke-HomeDevice shell "ANDROID_DATA=$cache CLASSPATH=$remote app_process /system/bin HomePreference $Action"
    $result
    if (!($result -match '^Resolved ') -or ($Action -ne 'Inspect' -and !($result -match '^Verified '))) { throw 'HOME operation unconfirmed' }
} finally {
    Invoke-HomeDevice shell rm $remote
    if ($cache -cmatch '^/data/local/tmp/lumatv-home-[a-f0-9]{32}\.jar\.work$') {
        Invoke-HomeDevice shell rm -r $cache
    }
}
