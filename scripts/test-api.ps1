$ErrorActionPreference = 'Continue'
$b = 'http://localhost:8080/api/v1'
function Call($method, $url, $body, $token) {
  $h = @{}
  if ($token) { $h['Authorization'] = "Bearer $token" }
  try {
    $args2 = @{ Method = $method; Uri = $url; Headers = $h; UseBasicParsing = $true }
    if ($body) { $args2.Body = [Text.Encoding]::UTF8.GetBytes($body); $args2.ContentType = 'application/json; charset=utf-8' }
    $r = Invoke-WebRequest @args2
    "$method $url -> $($r.StatusCode) $($r.Content)"
  } catch {
    $resp = $_.Exception.Response
    $c = ''
    if ($resp) { $c = (New-Object IO.StreamReader($resp.GetResponseStream())).ReadToEnd() }
    "$method $url -> $([int]$resp.StatusCode) $c"
  }
}
$u = "t" + (Get-Random -Maximum 99999)
Call GET "$b/health"
Call GET "$b/tasks"
Call POST "$b/auth/register" "{`"username`":`"$u`",`"email`":`"$u@x.com`",`"password`":`"Pass@123`",`"fullName`":`"Test`"}"
Call POST "$b/auth/register" "{`"username`":`"$u`",`"email`":`"$u@x.com`",`"password`":`"Pass@123`"}"
Call POST "$b/auth/register" "{`"username`":`"a`",`"email`":`"bad`",`"password`":`"1`"}"
Call POST "$b/auth/login" "{`"email`":`"$u@x.com`",`"password`":`"sai`"}"
$login = Invoke-RestMethod -Method POST -Uri "$b/auth/login" -ContentType 'application/json' -Body "{`"email`":`"$u@x.com`",`"password`":`"Pass@123`"}"
$t = $login.token
"TOKEN len: $($t.Length)"
Call GET "$b/users/me" $null $t
Call GET "$b/categories" $null $t
$created = Invoke-RestMethod -Method POST -Uri "$b/tasks" -Headers @{ Authorization = "Bearer $t" } -ContentType 'application/json; charset=utf-8' -Body '{"title":"Hoc Spring","taskDate":"2026-10-26","taskTime":"14:30:00","priority":"HIGH","categoryId":null}'
$tid = $created.id
"POST $b/tasks -> 201 id=$tid"
Call POST "$b/tasks" '{"title":"","taskDate":"2026-10-26"}' $t
Call POST "$b/tasks" '{"title":"x","taskDate":"2026-10-26","priority":"ABC"}' $t
Call GET "$b/tasks?date=2026-10-26&status=TODO" $null $t
Call PATCH "$b/tasks/$tid/status" '{"status":"DONE"}' $t
Call GET "$b/dashboard/summary?date=2026-10-26" $null $t
Call GET "$b/tasks/999999" $null $t
Call DELETE "$b/tasks/$tid" $null $t
Call GET "$b/tasks" $null "token.gia.mao"
