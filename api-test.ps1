Write-Host "1) Creating first user..."
$user1 = @{
    name = "Deniz"
    email = "deniz@example.com"
    role = "USER"
} | ConvertTo-Json

Invoke-RestMethod -Uri "http://localhost:8080/api/users" -Method Post -ContentType "application/json" -Body $user1


Write-Host "`n2) Creating second user..."
$user2 = @{
    name = "Ahmet"
    email = "ahmet@example.com"
    role = "ADMIN"
} | ConvertTo-Json

Invoke-RestMethod -Uri "http://localhost:8080/api/users" -Method Post -ContentType "application/json" -Body $user2


Write-Host "`n3) Listing users..."
Invoke-RestMethod -Uri "http://localhost:8080/api/users" -Method Get


Write-Host "`n4) Creating task with userIds [1, 2]..."
$taskBody = @{
    title = "Rapor hazirla"
    description = "Analiz dokumanini guncelle"
    status = "TODO"
    userIds = @(1, 2)
} | ConvertTo-Json

Invoke-RestMethod -Uri "http://localhost:8080/api/tasks" -Method Post -ContentType "application/json" -Body $taskBody | ConvertTo-Json -Depth 5


Write-Host "`n5) Listing tasks..."
Invoke-RestMethod -Uri "http://localhost:8080/api/tasks" -Method Get | ConvertTo-Json -Depth 5


Write-Host "`n6) Updating task 1..."
$updateBody = @{
    title = "Rapor hazirla guncellendi"
    description = "Implementation asamasi yapilacak"
    status = "IN_PROGRESS"
    userIds = @(1)
} | ConvertTo-Json

Invoke-RestMethod -Uri "http://localhost:8080/api/tasks/1" -Method Put -ContentType "application/json" -Body $updateBody | ConvertTo-Json -Depth 5


Write-Host "`n7) Listing tasks after update..."
Invoke-RestMethod -Uri "http://localhost:8080/api/tasks" -Method Get | ConvertTo-Json -Depth 5


Write-Host "`nAPI test finished."