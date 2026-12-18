# LumaTV Phase 06. Start on Applications in the debug launcher.
param([ValidateRange(1,30)][int]$Cycles=30,[string]$Serial='192.168.1.5:5555')
$ErrorActionPreference='Stop'
$package='com.lumatv.launcher.debug'
$log=Join-Path $PSScriptRoot 'build\endurance.csv'
function Invoke-TvShell {
    $result = & 'C:\Android\platform-tools\adb.exe' -s $Serial shell @args
    if ($LASTEXITCODE) { throw 'ADB disconnected' }
    $result
}
function Assert-Screen([bool]$expectHome) {
    $top=Invoke-TvShell dumpsys activity top
    if ($expectHome) {
        if (!($top -match 'ACTIVITY com\.lumatv\.launcher\.debug/org\.cosinus\.launchertv\.Launcher ') -or
            !($top -match ' F\.\. .*id/application_grid')) { throw 'Applications button is not focused' }
    } elseif (!($top -match 'ACTIVITY com\.lumatv\.launcher\.debug/org\.cosinus\.launchertv\.activities\.ApplicationList ') -or
        !($top -match 'id/application_name')) { throw 'Library did not populate' }
}
function Measure-Process($cycle,$stage) {
    $m=Invoke-TvShell dumpsys meminfo $package
    $line=($m -cmatch 'TOTAL')[0].Trim() -split '\s+'
    $dalvik=($m -match 'Dalvik Heap')[0].Trim() -split '\s+'
    $native=($m -match 'Native Heap')[0].Trim() -split '\s+'
    $processId=[regex]::Match(($m -join ' '),'pid (\d+)').Groups[1].Value
    if (!$processId -or !$line[1]) { throw 'Missing process memory data' }
    $entry=[pscustomobject]@{cycle=$cycle;stage=$stage;process=$processId;pss=[int]$line[1];dalvik=[int]$dalvik[-2];native=[int]$native[-2];dirty=[int]$line[2];clean=[int]$line[3]}
    if ($cycle -eq 0) { $entry | Export-Csv $log -NoTypeInformation }
    else { $entry | Export-Csv $log -NoTypeInformation -Append }
    if ($cycle % 5 -eq 0 -or $cycle -le 3) { "$cycle $stage $processId PSS=$($entry.pss) Dalvik=$($entry.dalvik) native=$($entry.native)" }
}
Assert-Screen $true
Measure-Process 0 initial
foreach ($i in 1..$Cycles) {
    Invoke-TvShell input keyevent 23
    Start-Sleep -Milliseconds 900
    Measure-Process $i open
    Start-Sleep -Seconds 2
    Assert-Screen $false
    if ($i % 5 -eq 0 -or $i -eq 2) {
        Invoke-TvShell input keyevent 20
        Invoke-TvShell input keyevent 19
    }
    Measure-Process $i populated
    Invoke-TvShell input keyevent 4
    Start-Sleep -Seconds 1
    Assert-Screen $true
    Measure-Process $i home
    if ($i -eq 3 -or $i % 10 -eq 0) {
        Start-Sleep -Seconds 6
        Measure-Process $i settled
    }
}