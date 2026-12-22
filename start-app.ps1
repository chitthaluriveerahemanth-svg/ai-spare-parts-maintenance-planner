# Startup script for SmartFactory AI Spare Parts & Maintenance Planner
# Usage:
#   $env:MYSQL_USER = "root"
#   $env:MYSQL_PASSWORD = "your_mysql_password"
#   .\start-app.ps1

$ErrorActionPreference = "Stop"

if (-not $env:MYSQL_USER) { $env:MYSQL_USER = "root" }
if (-not $env:MYSQL_PASSWORD) {
    $sec = Read-Host "Enter MySQL password for user '$($env:MYSQL_USER)'" -AsSecureString
    $bstr = [System.Runtime.InteropServices.Marshal]::SecureStringToBSTR($sec)
    $env:MYSQL_PASSWORD = [System.Runtime.InteropServices.Marshal]::PtrToStringAuto($bstr)
}

Write-Host "1. Starting Python AI Service on http://localhost:8000 ..." -ForegroundColor Cyan
$pyExe = "C:\Users\VEERA HEMANTH\AppData\Local\Python\bin\python.exe"
if (-not (Test-Path $pyExe)) { $pyExe = "python" }
Start-Process -FilePath $pyExe -ArgumentList "-m uvicorn main:app --host 0.0.0.0 --port 8000" -WorkingDirectory "$PSScriptRoot\ai-service"

Write-Host "2. Starting Spring Boot Backend on http://localhost:8080 ..." -ForegroundColor Cyan
Start-Process -FilePath "mvn.cmd" -ArgumentList "spring-boot:run" -WorkingDirectory "$PSScriptRoot\backend"

Write-Host "3. Starting React Vite Frontend on http://localhost:5173 ..." -ForegroundColor Cyan
Start-Process -FilePath "npm.cmd" -ArgumentList "run dev" -WorkingDirectory "$PSScriptRoot\frontend"

Write-Host "All services launched! Open http://localhost:5173 in your browser." -ForegroundColor Green
