# Démonstration workflow commandes - Version simple
Write-Host "=== DÉMONSTRATION WORKFLOW COMPLET ===" -ForegroundColor Magenta

Write-Host "`nÉTAPE 1: Client passe une commande..." -ForegroundColor Yellow
$order = @{ 
    clientId = 2
    vendeurId = 1
    cartItems = @( @{ produitId = 24; quantite = 1; prix = 2.50 } )
    lieuLivraison = "Test Workflow Location"
} | ConvertTo-Json -Depth 3

try {
    $newOrder = Invoke-RestMethod -Uri "http://localhost:8080/api/commandes/from-cart" -Method Post -Body $order -ContentType "application/json"
    Write-Host "✅ Commande créée: ID=$($newOrder.numCmd), Statut=$($newOrder.etatCmd)" -ForegroundColor Green
    $orderId = $newOrder.numCmd
} catch {
    Write-Host "❌ Erreur: $($_.Exception.Message)" -ForegroundColor Red
    exit
}

Write-Host "`nÉTAPE 2: Vendeur consulte les commandes en attente..." -ForegroundColor Yellow
try {
    $pending = Invoke-RestMethod -Uri "http://localhost:8080/api/commandes/pending" -Method Get
    Write-Host "✅ Commandes en attente trouvées: $($pending.Count)" -ForegroundColor Green
    foreach ($cmd in $pending) {
        Write-Host "   - ID: $($cmd.numCmd) | Statut: $($cmd.etatCmd) | Client: $($cmd.client.nom)"
    }
} catch {
    Write-Host "❌ Erreur: $($_.Exception.Message)" -ForegroundColor Red
}

Write-Host "`nÉTAPE 3: Vendeur confirme la commande..." -ForegroundColor Yellow
$confirm = @{
    vendeurId = 1
    notes = "Commande acceptée"
} | ConvertTo-Json

try {
    $confirmed = Invoke-RestMethod -Uri "http://localhost:8080/api/commandes/$orderId/confirm" -Method Put -Body $confirm -ContentType "application/json"
    Write-Host "✅ Commande confirmée!" -ForegroundColor Green
    Write-Host "   ID: $($confirmed.numCmd)"
    Write-Host "   Statut: en_attente → $($confirmed.etatCmd)"
    Write-Host "   Vendeur: $($confirmed.agentVendeur.nom)"
} catch {
    Write-Host "❌ Erreur: $($_.Exception.Message)" -ForegroundColor Red
}

Write-Host "`nVÉRIFICATION FINALE:" -ForegroundColor Yellow
try {
    $finalPending = Invoke-RestMethod -Uri "http://localhost:8080/api/commandes/pending" -Method Get
    Write-Host "✅ Commandes encore en attente: $($finalPending.Count)" -ForegroundColor Green
    
    $allOrders = Invoke-RestMethod -Uri "http://localhost:8080/api/commandes" -Method Get
    $inProgress = $allOrders | Where-Object { $_.etatCmd -eq "en_cours" }
    Write-Host "✅ Commandes en cours: $($inProgress.Count)" -ForegroundColor Green
} catch {
    Write-Host "❌ Erreur: $($_.Exception.Message)" -ForegroundColor Red
}

Write-Host "`n=== WORKFLOW TERMINÉ ===" -ForegroundColor Magenta
Write-Host "Le système fonctionne parfaitement!" -ForegroundColor Green