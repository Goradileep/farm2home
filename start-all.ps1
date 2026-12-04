# Starts every Farm2Home microservice in its own PowerShell window.
# Usage (from this folder):   powershell -ExecutionPolicy Bypass -File .\start-all.ps1
# Add -Build to rebuild first:  .\start-all.ps1 -Build
param([switch]$Build)

$root = $PSScriptRoot

# First run after cloning: create the private config files from their examples
if (-not (Test-Path "$root\auth-service\password.properties")) {
    Copy-Item "$root\auth-service\password.properties.example" "$root\auth-service\password.properties"
    Write-Host "Created auth-service\password.properties (admin / change-me) - CHANGE THE PASSWORD!" -ForegroundColor Yellow
}

function Find-Artifact($dir) {
    Get-ChildItem "$root\$dir\target" -File -ErrorAction SilentlyContinue |
        Where-Object { $_.Extension -in '.jar', '.war' -and $_.Name -notmatch '\.original$' } |
        Sort-Object LastWriteTime -Descending | Select-Object -First 1
}

$modules = 'discovery-server', 'auth-service', 'product-service', 'order-service', 'delivery_to_home', 'web-ui', 'api-gateway'
if ($Build -or ($modules | Where-Object { -not (Find-Artifact $_) })) {
    Write-Host "Building all modules..." -ForegroundColor Cyan
    & "$root\mvnw.cmd" -B -q -DskipTests package
    if ($LASTEXITCODE -ne 0) { Write-Host "Build failed" -ForegroundColor Red; exit 1 }
}

function Start-Service2($title, $dir) {
    $file = (Find-Artifact $dir).Name
    $cmd = "`$host.UI.RawUI.WindowTitle = '$title'; Set-Location '$root\$dir'; java -jar 'target\$file'"
    Start-Process powershell -ArgumentList '-NoExit', '-Command', $cmd | Out-Null
    Write-Host "Started $title ($file)" -ForegroundColor Green
}

Start-Service2 'discovery-server :8761' 'discovery-server'
Write-Host "Waiting for Eureka to come up..."
Start-Sleep -Seconds 15

Start-Service2 'auth-service :8084'     'auth-service'
Start-Service2 'product-service :8081'  'product-service'
Start-Service2 'order-service :8082'    'order-service'
Start-Service2 'delivery-service :8083' 'delivery_to_home'
Start-Service2 'web-ui :8090'           'web-ui'
Start-Service2 'api-gateway :8080'      'api-gateway'

Write-Host ""
Write-Host "Give it ~60 seconds for everything to register, then open:" -ForegroundColor Cyan
Write-Host "  Website : http://localhost:8080"
Write-Host "  Eureka  : http://localhost:8761"
