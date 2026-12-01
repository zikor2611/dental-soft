$ErrorActionPreference = 'Stop'
# Instance isolée déjà initialisée pour la démonstration sur ce poste.
function Test-DemoServer {
    $client = [Net.Sockets.TcpClient]::new()
    try { $client.Connect('127.0.0.1', 33316); return $true }
    catch { return $false }
    finally { $client.Dispose() }
}
if (Test-DemoServer) { exit 0 }
$base = Join-Path $env:ProgramFiles 'MySQL/MySQL Server 8.0'
$data = Join-Path $env:LOCALAPPDATA 'DentalPro/assessment-mysql'
if (-not (Test-Path (Join-Path $data 'auto.cnf'))) { throw 'Instance locale absente. Consulter le README.' }
$server = Start-Process (Join-Path $base 'bin/mysqld.exe') -WindowStyle Hidden -PassThru -ArgumentList @(
    '--no-defaults', ('--basedir="' + $base + '"'), ('--datadir="' + $data + '"'),
    '--port=33316', '--bind-address=127.0.0.1', '--mysqlx=0'
)
for ($i=0; $i -lt 30; $i++) {
    if (Test-DemoServer) { exit 0 }
    if ($server.HasExited) { break }
    Start-Sleep -Milliseconds 500
}
throw 'Le serveur de démonstration ne répond pas sur le port 33316.'
