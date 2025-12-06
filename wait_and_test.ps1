
Write-Output "Waiting for Spring Boot DevTools to reload..."
Start-Sleep -Seconds 10

Write-Output "Testing API..."
try {
    $count = Invoke-RestMethod -Uri "http://localhost:8080/api/commandes/count" -Method Get
    Write-Output "SUCCESS! Order count: $count"
    
    Write-Output "`nTesting ready-for-delivery..."
    $orders = Invoke-RestMethod -Uri "http://localhost:8080/api/commandes/ready-for-delivery" -Method Get
    Write-Output "SUCCESS! Found $($orders.Count) orders ready for delivery"
    $orders | ConvertTo-Json -Depth 3
} catch {
    Write-Output "FAILED - Server still returning errors"
    Write-Output "Status: $($_.Exception.Response.StatusCode)"
}
