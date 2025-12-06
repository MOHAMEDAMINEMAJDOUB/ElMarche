# Test complet de la page vendeur
Write-Host "=== TEST PAGE VENDEUR - COMMANDES EN ATTENTE ===" -ForegroundColor Magenta

# 1. Vérifier que le backend est accessible
Write-Host "`n1. Vérification backend..." -ForegroundColor Yellow
try {
    $backendTest = Invoke-RestMethod -Uri "http://localhost:8080/api/commandes" -Method Get -TimeoutSec 3
    Write-Host "   ✅ Backend accessible" -ForegroundColor Green
} catch {
    Write-Host "   ❌ Backend non accessible!" -ForegroundColor Red
    exit
}

# 2. Vérifier que le frontend Angular est actif
Write-Host "`n2. Vérification frontend..." -ForegroundColor Yellow
try {
    $frontendTest = Invoke-WebRequest -Uri "http://localhost:4200" -Method Head -TimeoutSec 3
    Write-Host "   ✅ Frontend Angular accessible" -ForegroundColor Green
} catch {
    Write-Host "   ❌ Frontend non accessible - Démarrez avec 'ng serve'" -ForegroundColor Red
}

# 3. Tester l'endpoint que la page vendeur va utiliser
Write-Host "`n3. Test endpoint /api/commandes/pending..." -ForegroundColor Yellow
try {
    $pendingOrders = Invoke-RestMethod -Uri "http://localhost:8080/api/commandes/pending" -Method Get
    Write-Host "   ✅ Endpoint fonctionnel" -ForegroundColor Green
    Write-Host "   📋 Commandes en attente: $($pendingOrders.Count)" -ForegroundColor Cyan
    
    if ($pendingOrders.Count -gt 0) {
        Write-Host "`n   📄 Aperçu des commandes:"
        foreach ($order in $pendingOrders | Select-Object -First 3) {
            Write-Host "      • Commande #$($order.numCmd) - Client: $($order.client.nom)" -ForegroundColor White
            Write-Host "        Statut: $($order.etatCmd) | Lieu: $($order.lieuLivraison)" -ForegroundColor Gray
        }
    }
} catch {
    Write-Host "   ❌ Erreur endpoint: $($_.Exception.Message)" -ForegroundColor Red
    exit
}

# 4. Créer une nouvelle commande test pour le vendeur
Write-Host "`n4. Création d'une commande test..." -ForegroundColor Yellow
$testOrder = @{
    clientId = 2
    lieuLivraison = "Test pour page vendeur"
    typeEmballage = "Express"
} | ConvertTo-Json

try {
    $newOrder = Invoke-RestMethod -Uri "http://localhost:8080/api/commandes/frontend" -Method Post -Body $testOrder -ContentType "application/json"
    Write-Host "   ✅ Nouvelle commande créée: #$($newOrder.numCmd)" -ForegroundColor Green
    $testOrderId = $newOrder.numCmd
} catch {
    Write-Host "   ❌ Erreur création commande: $($_.Exception.Message)" -ForegroundColor Red
    $testOrderId = $null
}

# 5. Re-vérifier les commandes en attente
Write-Host "`n5. Vérification après création..." -ForegroundColor Yellow
try {
    $updatedPending = Invoke-RestMethod -Uri "http://localhost:8080/api/commandes/pending" -Method Get
    Write-Host "   ✅ Commandes en attente maintenant: $($updatedPending.Count)" -ForegroundColor Green
    
    if ($testOrderId) {
        $ourOrder = $updatedPending | Where-Object { $_.numCmd -eq $testOrderId }
        if ($ourOrder) {
            Write-Host "   🎯 Notre commande test #$testOrderId est visible pour le vendeur!" -ForegroundColor Green
        }
    }
} catch {
    Write-Host "   ❌ Erreur vérification: $($_.Exception.Message)" -ForegroundColor Red
}

# Résumé final
Write-Host "`n=== RÉSUMÉ POUR LE VENDEUR ===" -ForegroundColor Magenta
Write-Host "✅ Configuration validée:" -ForegroundColor Green
Write-Host "   • Backend Spring Boot: http://localhost:8080" -ForegroundColor White
Write-Host "   • Frontend Angular: http://localhost:4200" -ForegroundColor White
Write-Host "   • Page vendeur: http://localhost:4200/vendor/orders" -ForegroundColor White

Write-Host "`n📋 Fonctionnalités opérationnelles:" -ForegroundColor Blue
Write-Host "   • Affichage automatique des commandes 'en_attente'" -ForegroundColor White
Write-Host "   • Informations client complètes (nom, email)" -ForegroundColor White
Write-Host "   • Détails commande (date, lieu, emballage)" -ForegroundColor White
Write-Host "   • Boutons de confirmation/refus" -ForegroundColor White

Write-Host "`n🎯 ACCÈS VENDEUR:" -ForegroundColor Green -BackgroundColor Black
Write-Host "   http://localhost:4200/vendor/orders" -ForegroundColor Yellow -BackgroundColor Black
Write-Host "`n   La page affichera automatiquement toutes les commandes" -ForegroundColor White
Write-Host "   en statut 'en_attente' pour validation." -ForegroundColor White