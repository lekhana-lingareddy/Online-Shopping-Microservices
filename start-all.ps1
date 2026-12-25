param(
    [ValidateSet("mysql", "h2")]
    [string]$Profile = "mysql"
)

$ErrorActionPreference = "Stop"
$root = Split-Path -Parent $MyInvocation.MyCommand.Path
$logsDir = Join-Path $root "logs"
$pidsFile = Join-Path $logsDir "service-pids.json"

New-Item -ItemType Directory -Force -Path $logsDir | Out-Null

$services = @(
    @{ Name = "discovery-server"; Port = 8761; WaitSec = 10 },
    @{ Name = "product-service";  Port = 8081; WaitSec = 4  },
    @{ Name = "user-service";     Port = 8082; WaitSec = 4  },
    @{ Name = "payment-service";  Port = 8084; WaitSec = 4  },
    @{ Name = "order-service";    Port = 8083; WaitSec = 4  },
    @{ Name = "api-gateway";      Port = 8080; WaitSec = 4  }
)

$started = @()

foreach ($svc in $services) {
    $jar = Get-ChildItem -Path (Join-Path $root "$($svc.Name)\target") -Filter "*.jar" -ErrorAction SilentlyContinue |
           Where-Object { $_.Name -notlike "*.original" } |
           Select-Object -First 1

    if (-not $jar) {
        throw "JAR not found for $($svc.Name). Run 'mvn clean package -DskipTests' inside $($svc.Name) first."
    }

    $argList = @("-jar", "`"$($jar.FullName)`"")
    if ($Profile -eq "h2" -and $svc.Name -notin @("discovery-server", "api-gateway")) {
        $argList += "--spring.profiles.active=h2"
    }

    $outLog = Join-Path $logsDir "$($svc.Name).out.log"
    $errLog = Join-Path $logsDir "$($svc.Name).err.log"

    Write-Host "Starting $($svc.Name) on port $($svc.Port) (profile: $Profile)..." -ForegroundColor Cyan
    $proc = Start-Process -FilePath "java" -ArgumentList $argList -RedirectStandardOutput $outLog -RedirectStandardError $errLog -PassThru -WindowStyle Hidden
    $started += @{ Name = $svc.Name; Port = $svc.Port; Pid = $proc.Id }
    Start-Sleep -Seconds $svc.WaitSec
}

$started | ConvertTo-Json | Set-Content -Path $pidsFile
Write-Host ""
Write-Host "All 6 microservices launched! PIDs saved to $pidsFile" -ForegroundColor Green
Write-Host "  Eureka Dashboard : http://localhost:8761"
Write-Host "  API Gateway      : http://localhost:8080"
Write-Host "  Run .\stop-all.ps1 to stop all services."
