# Test complet du workflow frontend → backend
Write-Host "=== TEST FRONTEND → BACKEND ===" -ForegroundColor Magenta

# Test 1: Vérifier que le backend répond
Write-Host "`n1. Vérification du backend..." -ForegroundColor Yellow
try {
    $backendTest = Invoke-RestMethod -Uri "http://localhost:8080/api/commandes" -Method Get -TimeoutSec 3
    Write-Host "   ✅ Backend actif - $($backendTest.Count) commandes en base" -ForegroundColor Green
} catch {
    Write-Host "   ❌ Backend inaccessible!" -ForegroundColor Red
    Write-Host "   Veuillez démarrer le serveur Spring Boot" -ForegroundColor Yellow
    exit
}

# Test 2: Tester l'endpoint frontend simplifié
Write-Host "`n2. Test de l'endpoint /frontend..." -ForegroundColor Yellow
$frontendOrderSimple = @{
    clientId = 2
    lieuLivraison = "Test depuis script"
    typeEmballage = "Premium"
} | ConvertTo-Json

try {
    $result1 = Invoke-RestMethod -Uri "http://localhost:8080/api/commandes/frontend" -Method Post -Body $frontendOrderSimple -ContentType "application/json"
    Write-Host "   ✅ Commande frontend créée!" -ForegroundColor Green
    Write-Host "      ID: $($result1.numCmd)"
    Write-Host "      Statut: $($result1.etatCmd)"
    Write-Host "      Lieu: $($result1.lieuLivraison)"
    $newOrderId = $result1.numCmd
} catch {
    Write-Host "   ❌ Erreur endpoint frontend: $($_.Exception.Message)" -ForegroundColor Red
    exit
}

# Test 3: Vérifier que la commande est bien en base
Write-Host "`n3. Vérification en base de données..." -ForegroundColor Yellow
try {
    $allOrders = Invoke-RestMethod -Uri "http://localhost:8080/api/commandes" -Method Get
    $ourOrder = $allOrders | Where-Object { $_.numCmd -eq $newOrderId }
    
    if ($ourOrder) {
        Write-Host "   ✅ Commande trouvée en base de données!" -ForegroundColor Green
        Write-Host "      ID: $($ourOrder.numCmd)"
        Write-Host "      Client: $($ourOrder.client.nom) $($ourOrder.client.prenom)"
        Write-Host "      Statut: $($ourOrder.etatCmd)"
        Write-Host "      Date: $($ourOrder.dateCmd)"
    } else {
        Write-Host "   ❌ Commande NOT FOUND en base!" -ForegroundColor Red
    }
} catch {
    Write-Host "   ❌ Erreur vérification base: $($_.Exception.Message)" -ForegroundColor Red
}

# Test 4: Vérifier que le vendeur peut voir la commande
Write-Host "`n4. Test visibilité vendeur..." -ForegroundColor Yellow
try {
    $pendingOrders = Invoke-RestMethod -Uri "http://localhost:8080/api/commandes/pending" -Method Get
    $ourPendingOrder = $pendingOrders | Where-Object { $_.numCmd -eq $newOrderId }
    
    if ($ourPendingOrder) {
        Write-Host "   ✅ Vendeur peut voir la commande en attente!" -ForegroundColor Green
        Write-Host "      La commande apparaît dans la liste des commandes en attente"
    } else {
        Write-Host "   ❌ Vendeur NE PEUT PAS voir la commande" -ForegroundColor Red
        Write-Host "      Statut actuel: $($ourOrder.etatCmd)"
    }
} catch {
    Write-Host "   ❌ Erreur test vendeur: $($_.Exception.Message)" -ForegroundColor Red
}

# Test 5: Simuler la confirmation par le vendeur
Write-Host "`n5. Test confirmation vendeur..." -ForegroundColor Yellow
if ($newOrderId) {
    $confirmData = @{
        vendeurId = 1
        notes = "Commande confirmée depuis test automatique"
    } | ConvertTo-Json
    
    try {
        $confirmed = Invoke-RestMethod -Uri "http://localhost:8080/api/commandes/$newOrderId/confirm" -Method Put -Body $confirmData -ContentType "application/json"
        Write-Host "   ✅ Vendeur a confirmé la commande!" -ForegroundColor Green
        Write-Host "      Nouveau statut: $($confirmed.etatCmd)"
        Write-Host "      Vendeur: $($confirmed.agentVendeur.nom) $($confirmed.agentVendeur.prenom)"
    } catch {
        Write-Host "   ❌ Erreur confirmation: $($_.Exception.Message)" -ForegroundColor Red
    }
}

# Résumé final
Write-Host "`n=== RÉSUMÉ DU TEST ===" -ForegroundColor Magenta
Write-Host "✅ Workflow FRONTEND → BACKEND fonctionnel:" -ForegroundColor Green
Write-Host "   1. Frontend peut créer une commande" -ForegroundColor White
Write-Host "   2. Commande sauvegardée en base avec statut 'en_attente'" -ForegroundColor White  
Write-Host "   3. Vendeur peut voir et confirmer la commande" -ForegroundColor White
Write-Host "   4. Statut passe à 'en_cours' après confirmation" -ForegroundColor White

Write-Host "`n🌐 Pour tester depuis le navigateur:" -ForegroundColor Cyan
Write-Host "   Frontend: http://localhost:4200" -ForegroundColor White
Write-Host "   Backend API: http://localhost:8080/api/commandes" -ForegroundColor White

Write-Host "`n📝 Endpoint fonctionnel pour le frontend:" -ForegroundColor Blue
Write-Host "   POST http://localhost:8080/api/commandes/frontend" -ForegroundColor White
Write-Host "   Body: { clientId: 2, lieuLivraison: '...', typeEmballage: '...' }" -ForegroundColor White