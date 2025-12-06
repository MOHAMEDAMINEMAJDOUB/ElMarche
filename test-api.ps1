# Test Commande API
Write-Host "=== TEST COMMANDE API ===" -ForegroundColor Green

# Test 1: Test simple commande creation
Write-Host "`n1. Testing simple commande creation..." -ForegroundColor Yellow
try {
    $body1 = @{clientId = 2} | ConvertTo-Json
    Write-Host "Sending request to: http://localhost:8080/api/commandes/test-create"
    Write-Host "Body: $body1"
    
    $result1 = Invoke-RestMethod -Uri "http://localhost:8080/api/commandes/test-create" -Method Post -Body $body1 -ContentType "application/json"
    Write-Host "✅ SUCCESS: Simple commande created!" -ForegroundColor Green
    Write-Host ($result1 | ConvertTo-Json -Depth 3)
} catch {
    Write-Host "❌ ERROR in simple commande creation:" -ForegroundColor Red
    Write-Host $_.Exception.Message
    if ($_.ErrorDetails) {
        Write-Host $_.ErrorDetails.Message
    }
}

# Test 2: Test cart commande creation
Write-Host "`n2. Testing cart commande creation..." -ForegroundColor Yellow
try {
    $body2 = @{
        clientId = 2
        vendeurId = 1  
        lieuLivraison = "123 Rue Test"
        typeEmballage = "Standard"
        cartItems = @(
            @{
                produitId = 24
                quantite = 2
                prix = 2.50
            }
        )
    } | ConvertTo-Json -Depth 3
    
    Write-Host "Sending request to: http://localhost:8080/api/commandes/from-cart"
    Write-Host "Body: $body2"
    
    $result2 = Invoke-RestMethod -Uri "http://localhost:8080/api/commandes/from-cart" -Method Post -Body $body2 -ContentType "application/json"
    Write-Host "✅ SUCCESS: Cart commande created!" -ForegroundColor Green
    Write-Host ($result2 | ConvertTo-Json -Depth 3)
} catch {
    Write-Host "❌ ERROR in cart commande creation:" -ForegroundColor Red
    Write-Host $_.Exception.Message
    if ($_.ErrorDetails) {
        Write-Host $_.ErrorDetails.Message
    }
}

# Test 3: Get all commandes
Write-Host "`n3. Testing get all commandes..." -ForegroundColor Yellow
try {
    $result3 = Invoke-RestMethod -Uri "http://localhost:8080/api/commandes" -Method Get
    Write-Host "✅ SUCCESS: Retrieved all commandes!" -ForegroundColor Green
    Write-Host "Found $($result3.Count) commandes"
    Write-Host ($result3 | ConvertTo-Json -Depth 3)
} catch {
    Write-Host "❌ ERROR retrieving commandes:" -ForegroundColor Red
    Write-Host $_.Exception.Message
    if ($_.ErrorDetails) {
        Write-Host $_.ErrorDetails.Message
    }
}

Write-Host "`n=== TEST COMPLETED ===" -ForegroundColor Green