param([ValidateSet('InitKey','Build','Sign','Verify','Install','Launch','Memory','Logs')]
    [string]$Action='Verify',[string]$Serial='192.168.1.5:5555',[string]$Sdk='C:\Android')
$ErrorActionPreference='Stop'
$keys=Join-Path $env:LOCALAPPDATA 'LumaTV\Signing'
$key=Join-Path $keys production.p12
$secret=Join-Path $keys password.dpapi
$tools=Join-Path $Sdk 'build-tools\37.0.0'
$out=Join-Path $PSScriptRoot 'launcher\build\outputs\apk\release'
$apk=Join-Path $out 'LumaTV-1.2.0.apk'
$pkg='com.lumatv.launcher'
function Invoke-Checked([string]$program) {
    & $program @args
    if ($LASTEXITCODE) { throw "$program failed ($LASTEXITCODE)" }
}
function Invoke-Television {
    Invoke-Checked "$Sdk\platform-tools\adb.exe" -s $Serial @args
}
if ($Action -eq 'InitKey') {
    if ((Test-Path $key) -or (Test-Path $secret)) { throw 'Signing directory exists. Never replace an existing key.' }
    New-Item -Type Directory $keys | Out-Null
    $sid=[Security.Principal.WindowsIdentity]::GetCurrent().User.Value
    Invoke-Checked icacls.exe $keys /inheritance:r /grant:r "*$($sid):(OI)(CI)F"
    $bytes=New-Object byte[] 36
    $rng=[Security.Cryptography.RandomNumberGenerator]::Create()
    $rng.GetBytes($bytes)
    $rng.Dispose()
    try {
        $env:LUMATV_KS=[Convert]::ToBase64String($bytes)
        ConvertTo-SecureString $env:LUMATV_KS -AsPlainText -Force | ConvertFrom-SecureString | Set-Content $secret
        Invoke-Checked keytool.exe -genkeypair -storetype PKCS12 -keystore $key -alias lumatv -keyalg RSA -keysize 3072 -validity 12000 -dname 'CN=LumaTV Release' '-storepass:env' LUMATV_KS
    } finally { $env:LUMATV_KS=$null }
    return
}
if ($Action -eq 'Build') {
    Invoke-Checked "$PSScriptRoot\gradlew.bat" -p $PSScriptRoot --max-workers=2 :launcher:assembleRelease
}
if ($Action -in 'Build','Sign') {
    $pass=Get-Content $secret | ConvertTo-SecureString
    try {
        $env:LUMATV_KS=([PSCredential]::new('lumatv',$pass)).GetNetworkCredential().Password
        Invoke-Checked "$tools\apksigner.bat" sign --ks $key --ks-key-alias lumatv --ks-pass env:LUMATV_KS --v1-signing-enabled true --v2-signing-enabled true --out $apk "$out\launcher-release-unsigned.apk"
    } finally { $env:LUMATV_KS=$null; $pass.Dispose() }
}
if ($Action -in 'Build','Sign','Install','Verify') {
    $info=Invoke-Checked "$tools\aapt.exe" dump badging $apk
    if (!($info -match "^package: name='com\.lumatv\.launcher' versionCode='208' versionName='1\.2\.0'") -or
        !($info -match "^sdkVersion:'14'") -or ($info -match '^application-debuggable')) { throw 'Unexpected release manifest' }
    $xml=(Invoke-Checked "$tools\aapt.exe" dump xmltree $apk AndroidManifest.xml) -join "`n"
    if ($xml -notmatch '(?s)E: application.*org\.cosinus\.launchertv\.Launcher.*android.intent.action.MAIN.*android.intent.category.HOME.*android.intent.category.DEFAULT') { throw 'Missing HOME' }
    $cert=Invoke-Checked "$tools\apksigner.bat" verify --verbose --print-certs $apk
    if (!($cert -match '^Verified using v1 scheme .*: true') -or !($cert -match '^Verified using v2 scheme .*: true')) { throw 'Signature verification failed' }
    $cert -match '^Verified using v[12] scheme|certificate SHA-256 digest'
    if (!($cert -match "certificate SHA-256 digest: a39821089eaf233476b10b2caa95a0764decb919849ec6c123d1d91dd9dabbf1$")) { throw "Unexpected signing identity" }
    Get-FileHash $apk | Format-List
}
switch ($Action) {
    Install {
        if ((Invoke-Television shell getprop ro.product.model).Trim() -ne 'CVTE_MSD338_1G') { throw 'Wrong TV' }
        if ((Get-FileHash (Join-Path $PSScriptRoot '.build\recovery\LumaTV-1.1.1.apk')).Hash -ne '018F3D2113B442F613D499234E7A807CBB6E3D35AE4D32FB094B0EA754E3137C') { throw 'Missing verified 1.1.1 recovery APK' }
        $result=Invoke-Television install -r $apk
        $result
        if (!($result -match 'Success')) { throw 'Installation failed' }
    }
    Launch { Invoke-Television shell am start -W -n "$pkg/org.cosinus.launchertv.Launcher" }
    Memory { Invoke-Television shell dumpsys meminfo $pkg }
    Logs { Invoke-Television logcat -d -v time AndroidRuntime:E ActivityManager:I '*:S' | Select-String 'lumatv|launchertv|FATAL' }
}
