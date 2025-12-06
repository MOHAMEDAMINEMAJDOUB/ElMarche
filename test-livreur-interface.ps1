#!/usr/bin/env pwsh
# Test complet de l'interface livreur

Write-Host "=== TEST INTERFACE LIVREUR ===" -ForegroundColor Cyan
Write-Host ""

# 1. Vérifier les commandes existantes
Write-Host "1. État actuel des commandes:" -ForegroundColor Yellow
try {
    $allOrders = Invoke-RestMethod -Uri "http://localhost:8080/api/commandes" -Method Get
    Write-Host "   Total commandes: $($allOrders.Count)" -ForegroundColor Green
    
    foreach ($cmd in $allOrders) {
        $clientInfo = if ($cmd.client) { $cmd.client.nom } else { "Invité" }
        Write-Host "   - ID: $($cmd.numCmd) | Statut: $($cmd.etatCmd) | Client: $clientInfo"
    }
} catch {
    Write-Host "   ❌ Erreur récupération commandes: $($_.Exception.Message)" -ForegroundColor Red
}

Write-Host ""

# 2. Test endpoint commandes prêtes pour livraison
Write-Host "2. Test endpoint /ready-for-delivery:" -ForegroundColor Yellow
try {
    $readyOrders = Invoke-RestMethod -Uri "http://localhost:8080/api/commandes/ready-for-delivery" -Method Get
    Write-Host "   ✅ Commandes prêtes: $($readyOrders.Count)" -ForegroundColor Green
    
    foreach ($cmd in $readyOrders) {
        $clientInfo = if ($cmd.client) { "$($cmd.client.prenom) $($cmd.client.nom)" } else { "Commande invité" }
        Write-Host "   - ID: $($cmd.numCmd) | Client: $clientInfo"
        Write-Host "     Livraison: $($cmd.lieuLivraison)" -ForegroundColor Cyan
    }
} catch {
    Write-Host "   ❌ Pas de commandes prêtes ou erreur: $($_.Exception.Message)" -ForegroundColor Red
}

Write-Host ""

# 3. Créer une nouvelle commande
Write-Host "3. Création d'une nouvelle commande pour test:" -ForegroundColor Yellow
$orderData = @{
    clientId = 2
    lieuLivraison = "789 Rue Test Livreur Interface"
    typeEmballage = "Standard"
} | ConvertTo-Json

try {
    $newOrder = Invoke-RestMethod -Uri "http://localhost:8080/api/commandes/frontend" -Method Post -Body $orderData -ContentType "application/json"
    Write-Host "   ✅ Nouvelle commande créée:" -ForegroundColor Green
    Write-Host "     ID: $($newOrder.numCmd)"
    Write-Host "     Statut: $($newOrder.etatCmd)"
    Write-Host "     Client: $($newOrder.client.prenom) $($newOrder.client.nom)"
    
    # 4. Confirmation par le vendeur
    Write-Host ""
    Write-Host "4. Confirmation par le vendeur:" -ForegroundColor Yellow
    $confirmData = @{
        vendeurId = 3
        notes = "Confirmée pour test interface livreur"
    } | ConvertTo-Json
    
    try {
        $confirmed = Invoke-RestMethod -Uri "http://localhost:8080/api/commandes/$($newOrder.numCmd)/confirm" -Method Put -Body $confirmData -ContentType "application/json"
        Write-Host "   ✅ Commande confirmée avec succès!" -ForegroundColor Green
        Write-Host "     Nouveau statut: $($confirmed.etatCmd)"
        Write-Host "     Vendeur: $($confirmed.agentVendeur.prenom) $($confirmed.agentVendeur.nom)"
    } catch {
        Write-Host "   ❌ Erreur confirmation: $($_.Exception.Message)" -ForegroundColor Red
        Write-Host "   Tentons de vérifier le statut manuellement..." -ForegroundColor Yellow
        
        Start-Sleep 2
        try {
            $checkOrder = Invoke-RestMethod -Uri "http://localhost:8080/api/commandes/$($newOrder.numCmd)" -Method Get
            Write-Host "   Statut actuel: $($checkOrder.etatCmd)" -ForegroundColor Cyan
        } catch {
            Write-Host "   Impossible de vérifier le statut" -ForegroundColor Red
        }
    }
    
} catch {
    Write-Host "   ❌ Erreur création commande: $($_.Exception.Message)" -ForegroundColor Red
}

Write-Host ""

# 5. Vérification finale des commandes prêtes
Write-Host "5. Vérification finale - Commandes prêtes pour livraison:" -ForegroundColor Yellow
try {
    $finalReadyOrders = Invoke-RestMethod -Uri "http://localhost:8080/api/commandes/ready-for-delivery" -Method Get
    Write-Host "   ✅ Nombre de commandes prêtes: $($finalReadyOrders.Count)" -ForegroundColor Green
    
    foreach ($cmd in $finalReadyOrders) {
        Write-Host "   📦 Commande #$($cmd.numCmd):"
        Write-Host "      Statut: $($cmd.etatCmd)"
        if ($cmd.client) {
            Write-Host "      Client: $($cmd.client.prenom) $($cmd.client.nom) ($($cmd.client.email))"
        } else {
            Write-Host "      Client: Commande invité"
        }
        Write-Host "      Livraison: $($cmd.lieuLivraison)"
        if ($cmd.agentVendeur) {
            Write-Host "      Vendeur: $($cmd.agentVendeur.prenom) $($cmd.agentVendeur.nom)"
        }
    }
} catch {
    Write-Host "   ❌ Aucune commande prête actuellement" -ForegroundColor Red
}

Write-Host ""
Write-Host "=== FIN DU TEST ===" -ForegroundColor Cyan
Write-Host "L'interface livreur peut maintenant accéder aux commandes via:" -ForegroundColor Green
Write-Host "http://localhost:4200/deliverer/orders" -ForegroundColor Cyan