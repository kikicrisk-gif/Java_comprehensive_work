# ??????????????????????????????
$ErrorActionPreference = 'Stop'
$bin = 'C:\Program Files\MySQL\MySQL Server 8.4\bin'
$dir = Join-Path (Split-Path $PSScriptRoot -Parent) 'data\mysql-demo'
if (!(Test-Path "$dir\app.ini")) { throw 'Missing local MySQL configuration. See sql/README.md.' }
$listener = Get-NetTCPConnection -LocalPort 3307 -State Listen -ErrorAction SilentlyContinue
if (!$listener) {
    Start-Process -FilePath "$bin\mysqld.exe" -ArgumentList "--defaults-file=$dir\my.ini" -WindowStyle Hidden
    for ($i=0; $i -lt 30; $i++) {
        Start-Sleep -Milliseconds 500
        $listener = Get-NetTCPConnection -LocalPort 3307 -State Listen -ErrorAction SilentlyContinue
        if ($listener) { break }
    }
}
if (!$listener -or !(Test-Path "$dir\demo.pid") -or $listener.OwningProcess -ne [int](Get-Content "$dir\demo.pid")) {
    throw 'MySQL 3307 instance mismatch or startup failure.'
}
$OutputEncoding = [Console]::OutputEncoding = [Text.Encoding]::UTF8
Get-Content "$PSScriptRoot\03-check.sql" -Raw -Encoding utf8 | & "$bin\mysql.exe" "--defaults-file=$dir\app.ini" --connect-timeout=5
if ($LASTEXITCODE -ne 0) { throw 'Database check failed' }
