$ErrorActionPreference = "Stop"

Write-Host "=== 1. TEST LOGIN ==="
$login = Invoke-RestMethod -Uri "http://localhost:8080/api/v1/auth/login" `
    -Method Post `
    -ContentType "application/json" `
    -Body '{"email":"check2026@test.com","password":"password123"}'
Write-Host "✅ Login OK! User: $($login.user.username), ID: $($login.user.id)"
$headers = @{ Authorization = "Bearer " + $login.token }

Write-Host "`n=== 2. TEST CREATE CATEGORY ==="
$cat = Invoke-RestMethod -Uri "http://localhost:8080/api/v1/categories" `
    -Method Post `
    -Headers $headers `
    -ContentType "application/json" `
    -Body '{"name":"Groceries","color":"#846EB2"}'
Write-Host "✅ Category Created: ID=$($cat.id), Name=$($cat.name)"

Write-Host "`n=== 3. TEST CREATE TASKS ==="
$task1 = Invoke-RestMethod -Uri "http://localhost:8080/api/v1/tasks" `
    -Method Post `
    -Headers $headers `
    -ContentType "application/json" `
    -Body (@{
        title = "Manuka honey"
        taskDate = "2026-10-31"
        taskTime = "10:00"
        priority = "HIGH"
        status = "TODO"
        categoryId = $cat.id
    } | ConvertTo-Json)
Write-Host "✅ Task 1 Created: ID=$($task1.id), Title=$($task1.title), Priority=$($task1.priority)"

$task2 = Invoke-RestMethod -Uri "http://localhost:8080/api/v1/tasks" `
    -Method Post `
    -Headers $headers `
    -ContentType "application/json" `
    -Body (@{
        title = "Peanut butter"
        taskDate = "2026-10-31"
        taskTime = "14:30"
        priority = "MEDIUM"
        status = "TODO"
        categoryId = $cat.id
    } | ConvertTo-Json)
Write-Host "✅ Task 2 Created: ID=$($task2.id), Title=$($task2.title), Priority=$($task2.priority)"

Write-Host "`n=== 4. TEST TOGGLE STATUS ==="
$statusRes = Invoke-RestMethod -Uri "http://localhost:8080/api/v1/tasks/$($task2.id)/status" `
    -Method Patch `
    -Headers $headers `
    -ContentType "application/json" `
    -Body '{"status":"DONE"}'
Write-Host "✅ Task 2 Status Changed to: $($statusRes.status)"

Write-Host "`n=== 5. TEST GET TASK LIST ==="
$list = Invoke-RestMethod -Uri "http://localhost:8080/api/v1/tasks" -Headers $headers
Write-Host "✅ Total tasks in list: $($list.Count)"

Write-Host "`n=== 6. TEST SUMMARY ==="
$sum = Invoke-RestMethod -Uri "http://localhost:8080/api/v1/dashboard/summary?date=2026-10-31" -Headers $headers
Write-Host "✅ Summary: Total=$($sum.total), Done=$($sum.done), Todo=$($sum.todo), Rate=$($sum.completionRate)%"

Write-Host "`n=== ALL API TESTS PASSED! ==="
