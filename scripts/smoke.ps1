# Boots every supported version's dedicated server headlessly and checks
# that it reaches "Done" with no deathnote errors or recipe parse failures
# in the log. Usage:
#   .\scripts\smoke.ps1                 # all versions, all builds
#   .\scripts\smoke.ps1 -Only 1.21.1,1.12.2,26.3
param(
    [string[]]$Only,
    [int]$TimeoutSec = 300
)

$ErrorActionPreference = 'Continue'
$root = Split-Path $PSScriptRoot -Parent
if (-not $env:JAVA_HOME) {
    foreach ($base in @('C:\Program Files\Android\Android Studio\jbr', 'C:\Program Files\Eclipse Adoptium', 'C:\Program Files\Java')) {
        if (-not (Test-Path $base)) { continue }
        $java = Get-ChildItem $base -Recurse -Filter 'java.exe' -ErrorAction SilentlyContinue |
            Where-Object { $_.FullName -like '*\bin\java.exe' } |
            Sort-Object FullName | Select-Object -First 1
        if ($java) {
            $env:JAVA_HOME = Split-Path (Split-Path $java.FullName -Parent) -Parent
            break
        }
    }
}
if (-not $env:JAVA_HOME) {
    Write-Host 'JAVA_HOME is not set and no JDK was found under Android Studio, Eclipse Adoptium, or Program Files\Java.'
    Write-Host 'Install a JDK 25+ or set JAVA_HOME manually, e.g.:'
    Write-Host "  `$env:JAVA_HOME = 'C:\Program Files\Android\Android Studio\jbr'"
    exit 1
}

$builds = @(
    @{ Dir = '.';      Toml = 'stonecutter.properties.toml' },
    @{ Dir = 'modern'; Toml = 'modern/stonecutter.properties.toml' },
    @{ Dir = 'legacy'; Toml = 'legacy/stonecutter.properties.toml' }
)

function Get-Versions($tomlPath) {
    (Select-String -Path $tomlPath -Pattern 'minecraft_version = "([^"]+)"').Matches |
        ForEach-Object { $_.Groups[1].Value }
}

function Stop-ServerProcesses {
    Get-CimInstance Win32_Process -Filter "Name='java.exe'" -ErrorAction SilentlyContinue |
        Where-Object { $_.CommandLine -like '*KnotServer*' } |
        ForEach-Object { Stop-Process -Id $_.ProcessId -Force -ErrorAction SilentlyContinue }
}

$results = @()
foreach ($build in $builds) {
    $buildDir = Join-Path $root $build.Dir
    $versions = Get-Versions (Join-Path $root $build.Toml)
    foreach ($v in $versions) {
        if ($Only -and $v -notin $Only) { continue }
        $label = if ($build.Dir -eq '.') { $v } else { "$v ($($build.Dir))" }
        Write-Host "== $label ==" -ForegroundColor Cyan

        foreach ($runDir in @((Join-Path $buildDir 'run'), (Join-Path $buildDir "versions/$v/run"))) {
            New-Item -ItemType Directory -Force -Path $runDir | Out-Null
            $eula = Join-Path $runDir 'eula.txt'
            if (-not (Test-Path $eula)) { Set-Content -Path $eula -Value 'eula=true' }
        }

        $log = Join-Path $env:TEMP "deathnote-smoke-$($v -replace '/','_').log"
        Remove-Item $log -ErrorAction SilentlyContinue
        $cmd = ".\gradlew.bat :${v}:runServer --console=plain > `"$log`" 2>&1"
        $proc = Start-Process cmd -ArgumentList '/c', $cmd -WorkingDirectory $buildDir -PassThru -NoNewWindow

        $booted = $false
        $deadline = (Get-Date).AddSeconds($TimeoutSec)
        while ((Get-Date) -lt $deadline) {
            Start-Sleep -Seconds 5
            if (Test-Path $log) {
                $text = Get-Content $log -Raw -ErrorAction SilentlyContinue
                if ($text -match 'Done \(') { $booted = $true; break }
                if ($text -match 'BUILD FAILED|Minecraft has crashed|Mod resolution failed') { break }
            }
            if ($proc.HasExited) { break }
        }

        Stop-ServerProcesses
        if (-not $proc.HasExited) {
            & taskkill /PID $proc.Id /T /F 2>$null | Out-Null
        }
        Start-Sleep -Seconds 2

        $text = ''
        if (Test-Path $log) { $text = Get-Content $log -Raw }
        $errors = @()
        if (-not $booted) { $errors += 'never reached Done' }
        if ($text -match '\(deathnote\)[^\n]*(ERROR|Exception)') { $errors += 'deathnote error in log' }
        if ($text -match 'Parsing error loading recipe deathnote') { $errors += 'recipe parse error' }
        if ($text -match 'Could not execute entrypoint') { $errors += 'entrypoint crash' }

        $ok = $errors.Count -eq 0
        $results += [pscustomobject]@{ Version = $label; Ok = $ok; Note = ($errors -join '; ') }
        Write-Host ($(if ($ok) { 'PASS' } else { 'FAIL: ' + ($errors -join '; ') })) -ForegroundColor $(if ($ok) { 'Green' } else { 'Red' })
    }
}

Write-Host "`n=== Summary ===" -ForegroundColor Cyan
$results | Format-Table Version, Ok, Note -AutoSize | Out-String | Write-Host
$failed = @($results | Where-Object { -not $_.Ok })
Write-Host "$($results.Count - $failed.Count)/$($results.Count) passed"
exit $(if ($failed.Count -gt 0) { 1 } else { 0 })
