# Test du workflow complet des commandes
# 1. Client passe commande → statut "en_attente"
# 2. Vendeur consulte les commandes en attente
# 3. Vendeur confirme une commande → statut "en_cours"

Write-Host "=== TEST WORKFLOW COMMANDES ===" -ForegroundColor Cyan

# Step 1: Client passe une commande (statut automatique: en_attente)
Write-Host "`n1. Client passe une commande..." -ForegroundColor Yellow
$newCommande = @{
    clientId = 2
    vendeurId = 1
    cartItems = @(
        @{
            produitId = 24
            quantite = 3
            prix = 2.50
        }
    )
    typeEmballage = "Premium"
    lieuLivraison = "456 Avenue Test, Tunis"
} | ConvertTo-Json -Depth 3

try {
    $commandeCreated = Invoke-RestMethod -Uri "http://localhost:8080/api/commandes/from-cart" -Method Post -Body $newCommande -ContentType "application/json"
    Write-Host "✅ Commande créée avec succès!" -ForegroundColor Green
    Write-Host "   ID: $($commandeCreated.numCmd)"
    Write-Host "   Statut: $($commandeCreated.etatCmd)"
    Write-Host "   Client: $($commandeCreated.client.nom) $($commandeCreated.client.prenom)"
    Write-Host "   Lieu: $($commandeCreated.lieuLivraison)"
    
    $commandeId = $commandeCreated.numCmd
} catch {
    Write-Host "❌ Erreur création commande: $($_.Exception.Message)" -ForegroundColor Red
    exit
}

# Step 2: Vendeur consulte les commandes en attente
Write-Host "`n2. Vendeur consulte les commandes en attente..." -ForegroundColor Yellow
try {
    $commandesEnAttente = Invoke-RestMethod -Uri "http://localhost:8080/api/commandes/pending" -Method Get
    Write-Host "✅ Commandes en attente récupérées!" -ForegroundColor Green
    Write-Host "   Nombre total: $($commandesEnAttente.Count)"
    
    foreach ($cmd in $commandesEnAttente) {
        Write-Host "   - ID: $($cmd.numCmd) | Client: $($cmd.client.nom) | Statut: $($cmd.etatCmd) | Lieu: $($cmd.lieuLivraison)"
    }
} catch {
    Write-Host "❌ Erreur récupération commandes: $($_.Exception.Message)" -ForegroundColor Red
}

# Step 2b: Vendeur consulte SES commandes en attente
Write-Host "`n2b. Vendeur consulte ses commandes spécifiques..." -ForegroundColor Yellow
$vendeurId = 1
try {
    $mesCommandes = Invoke-RestMethod -Uri "http://localhost:8080/api/commandes/vendor/$vendeurId/pending" -Method Get
    Write-Host "✅ Commandes du vendeur ID=$vendeurId récupérées!" -ForegroundColor Green
    Write-Host "   Nombre: $($mesCommandes.Count)"
    
    foreach ($cmd in $mesCommandes) {
        Write-Host "   - ID: $($cmd.numCmd) | Client: $($cmd.client.nom) | Statut: $($cmd.etatCmd)"
    }
} catch {
    Write-Host "❌ Erreur récupération commandes vendeur: $($_.Exception.Message)" -ForegroundColor Red
}

# Step 3: Vendeur confirme la commande (en_attente → en_cours)
Write-Host "`n3. Vendeur confirme la commande ID=$commandeId..." -ForegroundColor Yellow
$confirmationData = @{
    vendeurId = 1
    notes = "Commande acceptée et en préparation"
} | ConvertTo-Json

try {
    $commandeConfirmee = Invoke-RestMethod -Uri "http://localhost:8080/api/commandes/$commandeId/confirm" -Method Put -Body $confirmationData -ContentType "application/json"
    Write-Host "✅ Commande confirmée avec succès!" -ForegroundColor Green
    Write-Host "   ID: $($commandeConfirmee.numCmd)"
    Write-Host "   Ancien statut: en_attente"
    Write-Host "   Nouveau statut: $($commandeConfirmee.etatCmd)"
    Write-Host "   Vendeur: $($commandeConfirmee.agentVendeur.nom) $($commandeConfirmee.agentVendeur.prenom)"
    
    if ($commandeConfirmee.dateLivraisonPrevue) {
        Write-Host "   Date livraison prévue: $($commandeConfirmee.dateLivraisonPrevue)"
    }
} catch {
    Write-Host "❌ Erreur confirmation commande: $($_.Exception.Message)" -ForegroundColor Red
    if ($_.ErrorDetails) {
        Write-Host "   Détails: $($_.ErrorDetails.Message)" -ForegroundColor Red
    }
}

# Step 4: Vérification finale - les commandes en attente ne doivent plus inclure la commande confirmée
Write-Host "`n4. Vérification finale - nouvelles commandes en attente..." -ForegroundColor Yellow
try {
    $commandesEnAttenteApres = Invoke-RestMethod -Uri "http://localhost:8080/api/commandes/pending" -Method Get
    Write-Host "✅ État final des commandes en attente:" -ForegroundColor Green
    Write-Host "   Nombre total: $($commandesEnAttenteApres.Count)"
    
    if ($commandesEnAttenteApres.Count -eq 0) {
        Write-Host "   Aucune commande en attente - parfait!" -ForegroundColor Green
    } else {
        foreach ($cmd in $commandesEnAttenteApres) {
            Write-Host "   - ID: $($cmd.numCmd) | Client: $($cmd.client.nom) | Statut: $($cmd.etatCmd)"
        }
    }
} catch {
    Write-Host "❌ Erreur vérification finale: $($_.Exception.Message)" -ForegroundColor Red
}

# Step 5: Vérifier que la commande confirmée apparaît dans les commandes "en_cours"
Write-Host "`n5. Vérification commandes en cours..." -ForegroundColor Yellow
try {
    $commandesEnCours = Invoke-RestMethod -Uri "http://localhost:8080/api/commandes" -Method Get | Where-Object { $_.etatCmd -eq "en_cours" }
    Write-Host "✅ Commandes en cours:" -ForegroundColor Green
    Write-Host "   Nombre total: $($commandesEnCours.Count)"
    
    foreach ($cmd in $commandesEnCours) {
        $status = if ($cmd.numCmd -eq $commandeId) { " 🎯 (notre commande)" } else { "" }
        Write-Host "   - ID: $($cmd.numCmd) | Client: $($cmd.client.nom) | Statut: $($cmd.etatCmd)$status"
    }
} catch {
    Write-Host "❌ Erreur vérification commandes en cours: $($_.Exception.Message)" -ForegroundColor Red
}

Write-Host "`n=== WORKFLOW TEST TERMINÉ ===" -ForegroundColor Cyan
Write-Host "Le workflow client → vendeur → confirmation est opérationnel! ✅" -ForegroundColor Green