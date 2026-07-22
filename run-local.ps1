# Starts PostgreSQL + Tomcat and deploys the app to http://localhost:8080
# Usage:  powershell -ExecutionPolicy Bypass -File run-local.ps1        (start everything)
#         powershell -ExecutionPolicy Bypass -File run-local.ps1 -Stop  (stop everything)
param([switch]$Stop, [switch]$SkipBuild)

$ErrorActionPreference = 'Stop'

$JAVA   = 'C:\Program Files\Android\openjdk\jdk-21.0.8'
$MAVEN  = 'C:\Users\shiva\tools\apache-maven-3.9.11'
$TOMCAT = 'C:\Users\shiva\tools\apache-tomcat-10.1.57'
$PGBIN  = 'C:\Users\shiva\tools\pgsql\bin'
$PGDATA = 'C:\Users\shiva\tools\pgdata'
$REPO   = 'C:\Users\shiva\source\cleaning-inventory-system'

$env:JAVA_HOME     = $JAVA
$env:CATALINA_HOME = $TOMCAT
$env:Path          = "$JAVA\bin;$MAVEN\bin;$PGBIN;$env:Path"

if ($Stop) {
    Write-Host "Stopping Tomcat..." -ForegroundColor Yellow
    & "$TOMCAT\bin\shutdown.bat" 2>&1 | Out-Null
    Start-Sleep -Seconds 3
    Get-Process java -ErrorAction SilentlyContinue | Stop-Process -Force -ErrorAction SilentlyContinue
    Write-Host "Stopping PostgreSQL..." -ForegroundColor Yellow
    & "$PGBIN\pg_ctl.exe" -D $PGDATA stop -m fast 2>&1 | Out-Null
    Write-Host "Stopped." -ForegroundColor Green
    return
}

# --- PostgreSQL ---
$status = & "$PGBIN\pg_ctl.exe" -D $PGDATA status 2>&1 | Out-String
if ($status -match 'server is running') {
    Write-Host "PostgreSQL already running." -ForegroundColor Green
} else {
    Write-Host "Starting PostgreSQL..." -ForegroundColor Cyan
    & "$PGBIN\pg_ctl.exe" -D $PGDATA -o "-p 5432" -l "$PGDATA\server.log" start | Out-Null
    Start-Sleep -Seconds 4
}

# --- Build + deploy ---
if (-not $SkipBuild) {
    Write-Host "Building WAR..." -ForegroundColor Cyan
    Push-Location $REPO
    mvn -B -ntp clean package | Select-String 'BUILD'
    Pop-Location
}
Write-Host "Deploying..." -ForegroundColor Cyan
Remove-Item "$TOMCAT\webapps\ROOT" -Recurse -Force -ErrorAction SilentlyContinue
Remove-Item "$TOMCAT\webapps\ROOT.war" -Force -ErrorAction SilentlyContinue
Copy-Item "$REPO\target\cleaninv.war" "$TOMCAT\webapps\ROOT.war" -Force

# --- Tomcat ---
Write-Host "Starting Tomcat..." -ForegroundColor Cyan
Start-Process -FilePath "$TOMCAT\bin\catalina.bat" -ArgumentList 'run' `
    -WorkingDirectory "$TOMCAT\bin" -WindowStyle Hidden `
    -RedirectStandardOutput "$TOMCAT\logs\stdout.log" `
    -RedirectStandardError  "$TOMCAT\logs\stderr.log"

foreach ($i in 1..40) {
    Start-Sleep -Seconds 2
    try {
        Invoke-WebRequest 'http://localhost:8080/' -UseBasicParsing -TimeoutSec 5 | Out-Null
        Write-Host "`n  App is up:  http://localhost:8080" -ForegroundColor Green
        Write-Host "  Login:      shivaan / Password123`n" -ForegroundColor Green
        return
    } catch { }
}
Write-Host "Tomcat did not respond - check $TOMCAT\logs\stderr.log" -ForegroundColor Red
