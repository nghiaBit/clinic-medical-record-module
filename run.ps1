$ErrorActionPreference = "Stop"
Set-Location $PSScriptRoot
[Console]::OutputEncoding = [System.Text.Encoding]::UTF8

New-Item -ItemType Directory -Force -Path "out" | Out-Null
Write-Host "[1/2] Đang biên dịch mã nguồn Java..." -ForegroundColor Cyan
$files = Get-ChildItem -Path "src\main\java" -Recurse -Filter "*.java" | ForEach-Object { $_.FullName }
& javac -encoding UTF-8 -cp "lib\*" -d out $files

Write-Host "[2/2] Đang khởi chạy ClinicWebServer tại http://localhost:8080 ..." -ForegroundColor Green
& java "-Dfile.encoding=UTF-8" -cp "out;lib\*" app.ClinicWebServer
