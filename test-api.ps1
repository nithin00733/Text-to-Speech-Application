$ErrorActionPreference = 'Stop'
$base = 'http://localhost:8080/api'
$health = Invoke-RestMethod "$base/health"
if ($health.status -ne 'UP' -or $health.mode -ne 'demo') { throw 'Start corrected backend in demo mode first.' }
Write-Host 'PASS: health' -ForegroundColor Green
$voices = Invoke-RestMethod "$base/voices"
if (-not $voices.languages.'en-US') { throw 'English missing' }
Write-Host 'PASS: voices' -ForegroundColor Green
$body = @{text='This is a demo.';language='en-US';voice='female'} | ConvertTo-Json
$r = Invoke-RestMethod "$base/tts" -Method Post -ContentType 'application/json' -Body $body
if (-not $r.success -or $r.audioUrl -notlike 'data:audio/mpeg;base64,*') { throw 'Demo response invalid' }
[IO.File]::WriteAllBytes((Join-Path $PWD 'demo-test.mp3'),[Convert]::FromBase64String($r.audioUrl.Split(',')[1]))
Write-Host 'PASS: demo audio saved to demo-test.mp3' -ForegroundColor Green
$invalid = @{text='';language='en-US';voice='female'} | ConvertTo-Json
try { Invoke-RestMethod "$base/tts" -Method Post -ContentType 'application/json' -Body $invalid; throw 'Invalid input accepted' } catch { if (-not $_.Exception.Response -or [int]$_.Exception.Response.StatusCode -ne 400) { throw } }
Write-Host 'PASS: empty input rejected' -ForegroundColor Green
