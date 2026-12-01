$ErrorActionPreference = 'Stop'
$docs = 'C:\Users\zikor\OneDrive\Bureau\dental\docs'
$md   = Join-Path $docs 'Dossier-specification-Chapitres-1-2.md'
$md3  = Join-Path $docs 'Dossier-specification-Chapitre-3.md'
$html = Join-Path $docs '_tmp-dossier.html'
$out  = Join-Path $docs 'Dossier-specification-DentalSoft.docx'

function Esc([string]$s) {
  $s -replace '&','&amp;' -replace '<','&lt;' -replace '>','&gt;'
}
function Inline([string]$s) {
  $s = Esc $s
  $s = [regex]::Replace($s, '!\[([^\]]*)\]\(([^)]+)\)', '<img src="$2" alt="$1" style="max-width:100%">')
  $s = [regex]::Replace($s, '\[([^\]]+)\]\(([^)]+)\)', '<a href="$2">$1</a>')
  $s = [regex]::Replace($s, '`([^`]+)`', '<code>$1</code>')
  $s = [regex]::Replace($s, '\*\*([^*]+)\*\*', '<b>$1</b>')
  $s = [regex]::Replace($s, '(?<!\*)\*([^*\n]+)\*(?!\*)', '<i>$1</i>')
  return $s
}

$sb = New-Object System.Text.StringBuilder
$lines = Get-Content -Encoding UTF8 $md
$lines += Get-Content -Encoding UTF8 $md3

$i = 0
while ($i -lt $lines.Count) {
  $l = $lines[$i]

  if ($l -match '^```') {
    $code = New-Object System.Collections.Generic.List[string]
    $i++
    while ($i -lt $lines.Count -and $lines[$i] -notmatch '^```') { $code.Add((Esc $lines[$i])); $i++ }
    [void]$sb.Append('<pre>' + ($code -join "`n") + "</pre>`n")
    $i++; continue
  }
  if ($l -match '^(#{1,6})\s+(.*)$') {
    $lvl = $Matches[1].Length
    if ($lvl -le 4) { [void]$sb.Append("<h$lvl>" + (Inline $Matches[2]) + "</h$lvl>`n") }
    $i++; continue
  }
  if ($l -match '^\|') {
    $rows = New-Object System.Collections.Generic.List[string]
    while ($i -lt $lines.Count -and $lines[$i] -match '^\|') { $rows.Add($lines[$i]); $i++ }
    [void]$sb.Append("<table>`n<thead>`n")
    $hdr = $rows[0] -split '\|' | ForEach-Object { $_.Trim() } | Select-Object -Skip 1 | Select-Object -SkipLast 1
    foreach ($c in $hdr) { [void]$sb.Append('<th>' + (Inline $c) + '</th>') }
    [void]$sb.Append("</thead>`n<tbody>`n")
    for ($r = 1; $r -lt $rows.Count; $r++) {
      if ($rows[$r] -match '^\|[\s:\-\|]+\|$') { continue }
      $cells = $rows[$r] -split '\|' | ForEach-Object { $_.Trim() } | Select-Object -Skip 1 | Select-Object -SkipLast 1
      [void]$sb.Append('<tr>')
      foreach ($c in $cells) { [void]$sb.Append('<td>' + (Inline $c) + '</td>') }
      [void]$sb.Append("</tr>`n")
    }
    [void]$sb.Append("</tbody></table>`n")
    continue
  }
  if ($l -match '^\s*-\s+(.*)$') {
    [void]$sb.Append("<ul>`n")
    while ($i -lt $lines.Count -and $lines[$i] -match '^\s*-\s+(.*)$') {
      [void]$sb.Append('<li>' + (Inline $Matches[1]) + "</li>`n"); $i++
    }
    [void]$sb.Append("</ul>`n"); continue
  }
  if ($l -match '^\s*\d+\.\s+(.*)$') {
    [void]$sb.Append("<ol>`n")
    while ($i -lt $lines.Count -and $lines[$i] -match '^\s*\d+\.\s+(.*)$') {
      [void]$sb.Append('<li>' + (Inline $Matches[1]) + "</li>`n"); $i++
    }
    [void]$sb.Append("</ol>`n"); continue
  }
  if ($l -match '^>\s?(.*)$') {
    [void]$sb.Append("<blockquote>`n")
    while ($i -lt $lines.Count -and $lines[$i] -match '^>\s?(.*)$') {
      [void]$sb.Append('<p>' + (Inline $Matches[1]) + "</p>`n"); $i++
    }
    [void]$sb.Append("</blockquote>`n"); continue
  }
  if ($l -match '^---\s*$') { [void]$sb.Append("<hr>`n"); $i++; continue }
  if ($l.Trim() -eq '') { $i++; continue }

  $para = New-Object System.Collections.Generic.List[string]
  while ($i -lt $lines.Count -and $lines[$i].Trim() -ne '' -and
         $lines[$i] -notmatch '^(#{1,6}\s|\||```|>\s?|---\s*$|\s*-\s|\s*\d+\.\s)') {
    $para.Add($lines[$i]); $i++
  }
  [void]$sb.Append('<p>' + (Inline ($para -join ' ')) + "</p>`n")
}

$css = @'
<!DOCTYPE html><html lang="fr"><head><meta charset="utf-8"><title>Dossier de specification - DentalSoft</title>
<style>
body{font-family:"Segoe UI",Calibri,Arial,sans-serif;font-size:10.5pt;line-height:1.45;color:#0F172A;margin:2cm}
h1{font-size:19pt;color:#12515B;border-bottom:2px solid #1B6E7A;padding-bottom:5pt;margin:22pt 0 10pt}
h2{font-size:14pt;color:#12515B;margin:18pt 0 8pt}
h3{font-size:12pt;color:#1B6E7A;margin:14pt 0 6pt}
h4{font-size:11pt;color:#475569;margin:12pt 0 5pt}
p{margin:6pt 0}
table{border-collapse:collapse;width:100%;margin:8pt 0;font-size:9.5pt}
th{background:#F2F9FA;color:#12515B;text-align:left;font-weight:650}
th,td{border:1px solid #D8E3E6;padding:5pt 7pt;vertical-align:top}
tbody tr:nth-child(even) td{background:#FAFCFC}
code{font-family:Consolas,"Cascadia Mono",monospace;font-size:9.5pt;background:#F1F5F7;padding:0 3pt;color:#12515B}
pre{font-family:Consolas,"Cascadia Mono",monospace;font-size:9pt;background:#F6F8FA;border:1px solid #E2E8F0;
    border-left:4px solid #1B6E7A;padding:9pt 11pt;white-space:pre-wrap;line-height:1.3}
blockquote{border-left:4px solid #F2A65A;background:#FFFBF4;margin:9pt 0;padding:6pt 12pt}
blockquote p{margin:3pt 0}
img{max-width:100%;border:1px solid #E2E8F0;margin:6pt 0}
hr{border:0;border-top:1px solid #D8E3E6;margin:16pt 0}
b{color:#0F172A}
</style></head><body>
'@

Set-Content -Path $html -Value ($css + $sb.ToString() + "`n</body></html>") -Encoding UTF8
Write-Output ("HTML genere: {0} ko" -f [math]::Round((Get-Item $html).Length/1kb,1))

$word = New-Object -ComObject Word.Application
$word.Visible = $false
$word.DisplayAlerts = 0
$doc = $word.Documents.Open($html, $false, $false)
$doc.SaveAs2($out, 16)   # wdFormatXMLDocument = .docx
$doc.Close($false)
$word.Quit()
[System.Runtime.Interopservices.Marshal]::ReleaseComObject($word) | Out-Null

Remove-Item $html -Force
$f = Get-Item $out
Write-Output ("DOCX OK: {0}  {1} ko" -f $f.Name, [math]::Round($f.Length/1kb,1))
