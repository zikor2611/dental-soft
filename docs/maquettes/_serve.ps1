# Serveur statique minimal pour rendu des maquettes DentalSoft.
# TcpListener (pas d'HttpListener) : aucune reservation d'URL ni droits admin requis.
$root = 'C:\Users\zikor\OneDrive\Bureau\dental\docs\maquettes'
$port = 8899

$mime = @{
  '.html' = 'text/html; charset=utf-8'
  '.css'  = 'text/css; charset=utf-8'
  '.svg'  = 'image/svg+xml'
  '.png'  = 'image/png'
  '.js'   = 'text/javascript; charset=utf-8'
}

$rootFull = [System.IO.Path]::GetFullPath($root)
$listener = New-Object System.Net.Sockets.TcpListener([System.Net.IPAddress]::Loopback, $port)
$listener.Start()
Write-Output "SERVEUR Pret sur http://localhost:$port/ racine=$rootFull"

while ($true) {
  $client = $listener.AcceptTcpClient()
  try {
    $stream = $client.GetStream()
    $reader = New-Object System.IO.StreamReader($stream, [System.Text.Encoding]::ASCII)
    $requestLine = $reader.ReadLine()
    while ($true) {
      $h = $reader.ReadLine()
      if ($null -eq $h -or $h -eq '') { break }
    }

    $bytes = $null
    $status = '200 OK'
    $ct = 'application/octet-stream'

    if ($requestLine -match '^\w+\s+(\S+)') {
      $raw = [System.Uri]::UnescapeDataString($Matches[1].Split('?')[0])
      $rel = $raw.TrimStart('/')
      if ($rel -eq '') { $rel = 'index.html' }
      $full = [System.IO.Path]::GetFullPath((Join-Path $rootFull $rel))
      if ($full.StartsWith($rootFull) -and (Test-Path $full -PathType Leaf)) {
        $bytes = [System.IO.File]::ReadAllBytes($full)
        $ext = [System.IO.Path]::GetExtension($full).ToLower()
        if ($mime.ContainsKey($ext)) { $ct = $mime[$ext] }
      } else {
        $status = '404 Not Found'
        $bytes = [byte[]][char[]]'404'
        $ct = 'text/plain; charset=utf-8'
      }
    } else {
      $status = '400 Bad Request'
      $bytes = [byte[]][char[]]'400'
      $ct = 'text/plain; charset=utf-8'
    }

    $head = "HTTP/1.1 $status`r`nContent-Type: $ct`r`nContent-Length: $($bytes.Length)`r`nConnection: close`r`nCache-Control: no-store`r`n`r`n"
    $hb = [System.Text.Encoding]::ASCII.GetBytes($head)
    $stream.Write($hb, 0, $hb.Length)
    $stream.Write($bytes, 0, $bytes.Length)
    $stream.Flush()
  } catch {
    Write-Output ("ERREUR " + $_.Exception.Message)
  } finally {
    try { $client.Close() } catch {}
  }
}
