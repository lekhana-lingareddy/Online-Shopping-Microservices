$root = Split-Path -Parent $MyInvocation.MyCommand.Path
$pidsFile = Join-Path $root "logs\service-pids.json"

if (-not (Test-Path $pidsFile)) {
    Write-Host "No service-pids.json found at $pidsFile." -ForegroundColor Yellow
    exit 0
}

$entries = Get-Content $pidsFile | ConvertFrom-Json
foreach ($entry in $entries) {
    $proc = Get-Process -Id $entry.Pid -ErrorAction SilentlyContinue
    if ($proc) {
        Write-Host "Stopping $($entry.Name) (PID $($entry.Pid))..." -ForegroundColor Yellow
        Stop-Process -Id $entry.Pid -Force -ErrorAction SilentlyContinue
    } else {
        Write-Host "$($entry.Name) (PID $($entry.Pid)) is already stopped." -ForegroundColor DarkGray
    }
}

Remove-Item $pidsFile -Force -ErrorAction SilentlyContinue
Write-Host "All tracked services stopped." -ForegroundColor Green
