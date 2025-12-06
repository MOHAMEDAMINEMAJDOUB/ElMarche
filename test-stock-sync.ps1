# Script de test pour vérifier la synchronisation du stock
# Test Stock Synchronization Fix

$baseUrl = "http://localhost:8080/api"

Write-Host "🧪 Test de synchronisation du stock Component ↔ Produit" -ForegroundColor Cyan
Write-Host ""

# Test 1: Récupérer un composant
Write-Host "📋 Test 1: Récupération d'un composant..." -ForegroundColor Yellow
try {
    $components = Invoke-RestMethod -Uri "$baseUrl/components" -Method GET
    if ($components.Count -gt 0) {
        $component = $components[0]
        Write-Host "   ✅ Composant trouvé: ID=$($component.idSerie), Qté=$($component.qte)" -ForegroundColor Green
        
        # Récupérer le produit associé
        if ($component.produit -and $component.produit.numPd) {
            $produitId = $component.produit.numPd
            $produit = Invoke-RestMethod -Uri "$baseUrl/produits/$produitId" -Method GET
            Write-Host "   📦 Produit associé: ID=$produitId, Stock=$($produit.stockQuantity)" -ForegroundColor Gray
            
            # Test 2: Mettre à jour la quantité du composant
            Write-Host ""
            Write-Host "📋 Test 2: Mise à jour de la quantité du composant..." -ForegroundColor Yellow
            $newQte = $component.qte + 10
            $updateBody = @{ qte = $newQte } | ConvertTo-Json
            
            $updatedComponent = Invoke-RestMethod -Uri "$baseUrl/components/$($component.idSerie)/quantity" `
                                                   -Method PATCH `
                                                   -Body $updateBody `
                                                   -ContentType "application/json"
            
            Write-Host "   ✅ Composant mis à jour: Nouvelle Qté=$($updatedComponent.qte)" -ForegroundColor Green
            
            # Vérifier que le stock du produit a été synchronisé
            Start-Sleep -Seconds 1
            $produitUpdated = Invoke-RestMethod -Uri "$baseUrl/produits/$produitId" -Method GET
            Write-Host "   📦 Stock produit après sync: $($produitUpdated.stockQuantity)" -ForegroundColor Gray
            
            # Vérification
            Write-Host ""
            if ($produitUpdated.stockQuantity -ne $produit.stockQuantity) {
                Write-Host "   ✅ SUCCÈS: Le stock du produit a été synchronisé!" -ForegroundColor Green
                Write-Host "      Ancien stock: $($produit.stockQuantity)" -ForegroundColor Gray
                Write-Host "      Nouveau stock: $($produitUpdated.stockQuantity)" -ForegroundColor Gray
            } else {
                Write-Host "   ⚠️ ATTENTION: Le stock du produit n'a pas changé" -ForegroundColor Yellow
                Write-Host "      Cela peut être normal si le produit a plusieurs composants" -ForegroundColor Gray
            }
        } else {
            Write-Host "   ⚠️ Composant sans produit associé" -ForegroundColor Yellow
        }
    } else {
        Write-Host "   ⚠️ Aucun composant trouvé dans la base de données" -ForegroundColor Yellow
    }
} catch {
    Write-Host "   ❌ Erreur: $($_.Exception.Message)" -ForegroundColor Red
}

Write-Host ""
Write-Host "💡 Note: Assurez-vous que le serveur backend est démarré sur localhost:8080" -ForegroundColor Cyan
