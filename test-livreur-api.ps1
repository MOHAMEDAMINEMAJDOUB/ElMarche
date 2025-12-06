Write-Host "=== TEST API LIVREUR ===" -ForegroundColor Cyan

# Test endpoint ready-for-delivery
Write-Host "Test endpoint ready-for-delivery..." -ForegroundColor Yellow
try {
    $readyOrders = Invoke-RestMethod -Uri "http://localhost:8080/api/commandes/ready-for-delivery" -Method Get
    Write-Host "Commandes en_cours trouvees: $($readyOrders.Count)" -ForegroundColor Green
    foreach($order in $readyOrders) {
        Write-Host "   - ID: $($order.numCmd) | Statut: $($order.etatCmd)" -ForegroundColor White
        if ($order.client) {
            Write-Host "     Client: $($order.client.nom) $($order.client.prenom)" -ForegroundColor White
        } else {
            Write-Host "     Client: Invite" -ForegroundColor White
        }
        Write-Host "     Livraison: $($order.lieuLivraison)" -ForegroundColor White
    }
} catch {
    Write-Host "Erreur: $($_.Exception.Message)" -ForegroundColor Red
}

Write-Host "=== FIN TEST ===" -ForegroundColor Cyan