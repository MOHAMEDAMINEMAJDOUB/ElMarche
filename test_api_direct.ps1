
try {
    Write-Output "Testing API directly..."
    $orders = Invoke-RestMethod -Uri "http://localhost:8080/api/commandes/ready-for-delivery" -Method Get
    Write-Output "Orders count: $($orders.Count)"
    Write-Output "`nOrders details:"
    foreach ($o in $orders) {
        Write-Output "  - Order #$($o.numCmd): $($o.etatCmd) | Client: $($o.client.nom) | Livreur: $($o.livreur.nom)"
    }
} catch {
    Write-Output "API call failed: $_"
}
