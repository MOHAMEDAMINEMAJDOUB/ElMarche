# Script pour mettre à jour le stock du produit Saumon à 55

# Configuration
$baseUrl = "http://localhost:8080/api"
$produitId = 1  # ID du produit Saumon (à ajuster si nécessaire)
$newStock = 55

Write-Host "🔧 Mise à jour du stock du produit Saumon..." -ForegroundColor Cyan
Write-Host "   ID Produit: $produitId" -ForegroundColor Gray
Write-Host "   Nouveau stock: $newStock" -ForegroundColor Gray
Write-Host ""

# Préparer les données
$body = @{
    stockQuantity = $newStock
} | ConvertTo-Json

# Faire la requête PATCH
try {
    $response = Invoke-RestMethod -Uri "$baseUrl/produits/$produitId/stock" `
                                   -Method PATCH `
                                   -Body $body `
                                   -ContentType "application/json"
    
    Write-Host "✅ Stock mis à jour avec succès!" -ForegroundColor Green
    Write-Host ""
    Write-Host "Détails du produit:" -ForegroundColor Yellow
    Write-Host "   Type: $($response.type)" -ForegroundColor Gray
    Write-Host "   Prix: $($response.prix) TND" -ForegroundColor Gray
    Write-Host "   Stock: $($response.stockQuantity)" -ForegroundColor Green
    Write-Host ""
    
} catch {
    Write-Host "❌ Erreur lors de la mise à jour du stock" -ForegroundColor Red
    Write-Host "   $($_.Exception.Message)" -ForegroundColor Red
    Write-Host ""
    Write-Host "💡 Vérifiez que:" -ForegroundColor Yellow
    Write-Host "   - Le serveur backend est démarré (localhost:8080)" -ForegroundColor Gray
    Write-Host "   - L'ID du produit est correct" -ForegroundColor Gray
    Write-Host ""
}

# Vérifier le stock actuel
Write-Host "🔍 Vérification du stock actuel..." -ForegroundColor Cyan
try {
    $produit = Invoke-RestMethod -Uri "$baseUrl/produits/$produitId" -Method GET
    Write-Host "   Stock actuel: $($produit.stockQuantity)" -ForegroundColor Green
} catch {
    Write-Host "   ⚠️ Impossible de vérifier le stock" -ForegroundColor Yellow
}
