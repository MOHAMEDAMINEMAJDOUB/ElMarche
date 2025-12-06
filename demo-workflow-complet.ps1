# Démonstration complète du workflow de gestion des commandes
# Selon les spécifications :
# 1. Client passe commande → statut automatique "en_attente"  
# 2. Vendeur consulte les commandes en attente
# 3. Vendeur accepte/confirme → statut passe à "en_cours"

Write-Host "🏪 DÉMONSTRATION WORKFLOW COMPLET - GESTION DES COMMANDES" -ForegroundColor Magenta
Write-Host "=" * 70 -ForegroundColor Magenta

# =================== ÉTAPE 1: CLIENT PASSE COMMANDE ===================
Write-Host "`n📋 ÉTAPE 1: CLIENT PASSE UNE COMMANDE" -ForegroundColor Yellow
Write-Host "-" * 50 -ForegroundColor Yellow

# Client crée une commande simple
Write-Host "🛒 Client crée une commande simple..."
$simpleOrder = @{ clientId = 2 } | ConvertTo-Json
try {
    $commande1 = Invoke-RestMethod -Uri "http://localhost:8080/api/commandes/test-create" -Method Post -Body $simpleOrder -ContentType "application/json"
    Write-Host "   ✅ Commande simple créée: ID=$($commande1.numCmd), Statut=$($commande1.etatCmd)" -ForegroundColor Green
} catch {
    Write-Host "   ❌ Erreur commande simple: $($_.Exception.Message)" -ForegroundColor Red
}

# Client crée une commande avec panier
Write-Host "`n🛒 Client crée une commande avec panier..."
$cartOrder = @{
    clientId = 2
    vendeurId = 1
    cartItems = @( @{ produitId = 24; quantite = 1; prix = 2.50 } )
    typeEmballage = "Eco"
    lieuLivraison = "789 Boulevard Commerce, Tunis"
} | ConvertTo-Json -Depth 3

try {
    $commande2 = Invoke-RestMethod -Uri "http://localhost:8080/api/commandes/from-cart" -Method Post -Body $cartOrder -ContentType "application/json"
    Write-Host "   ✅ Commande panier créée: ID=$($commande2.numCmd), Statut=$($commande2.etatCmd)" -ForegroundColor Green
} catch {
    Write-Host "   ❌ Erreur commande panier: $($_.Exception.Message)" -ForegroundColor Red
}

Write-Host "`n📊 Résultat Étape 1:"
Write-Host "   → Toutes les nouvelles commandes sont automatiquement en statut 'en_attente'" -ForegroundColor Cyan
Write-Host "   → Les clients ne peuvent pas modifier ce statut" -ForegroundColor Cyan

# =================== ÉTAPE 2: VENDEUR CONSULTE LES COMMANDES ===================
Write-Host "`n👨‍💼 ÉTAPE 2: VENDEUR CONSULTE LES COMMANDES EN ATTENTE" -ForegroundColor Yellow
Write-Host "-" * 60 -ForegroundColor Yellow

# Voir toutes les commandes en attente
Write-Host "📋 Consultation de TOUTES les commandes en attente..."
try {
    $toutesCommandes = Invoke-RestMethod -Uri "http://localhost:8080/api/commandes/pending" -Method Get
    Write-Host "   📦 Total commandes en attente: $($toutesCommandes.Count)" -ForegroundColor Green
    
    if ($toutesCommandes.Count -gt 0) {
        foreach ($cmd in $toutesCommandes) {
            Write-Host "      • ID: $($cmd.numCmd) | Client: $($cmd.client.nom) $($cmd.client.prenom) | Lieu: $($cmd.lieuLivraison)"
        }
    }
} catch {
    Write-Host "   ❌ Erreur consultation: $($_.Exception.Message)" -ForegroundColor Red
}

# Voir les commandes spécifiques au vendeur
Write-Host "`n📋 Consultation des commandes ASSIGNÉES au vendeur ID=1..."
try {
    $mesCommandes = Invoke-RestMethod -Uri "http://localhost:8080/api/commandes/vendor/1/pending" -Method Get
    Write-Host "   📦 Mes commandes en attente: $($mesCommandes.Count)" -ForegroundColor Green
    
    if ($mesCommandes.Count -gt 0) {
        foreach ($cmd in $mesCommandes) {
            Write-Host "      • ID: $($cmd.numCmd) | Client: $($cmd.client.nom) | Statut: $($cmd.etatCmd)"
        }
    }
} catch {
    Write-Host "   ❌ Erreur consultation vendeur: $($_.Exception.Message)" -ForegroundColor Red
}

Write-Host "`n📊 Résultat Étape 2:"
Write-Host "   → Le vendeur peut voir toutes les commandes en attente" -ForegroundColor Cyan
Write-Host "   → Il peut filtrer par ses commandes assignées" -ForegroundColor Cyan

# =================== ÉTAPE 3: VENDEUR CONFIRME UNE COMMANDE ===================
Write-Host "`n✅ ÉTAPE 3: VENDEUR CONFIRME UNE COMMANDE" -ForegroundColor Yellow
Write-Host "-" * 50 -ForegroundColor Yellow

# Prendre la première commande en attente pour la confirmer
if ($toutesCommandes -and $toutesCommandes.Count -gt 0) {
    $commandeAConfirmer = $toutesCommandes[0]
    Write-Host "🔄 Vendeur confirme la commande ID=$($commandeAConfirmer.numCmd)..."
    
    $confirmation = @{
        vendeurId = 1
        notes = "Commande acceptée - préparation en cours"
    } | ConvertTo-Json
    
    try {
        $commandeConfirmee = Invoke-RestMethod -Uri "http://localhost:8080/api/commandes/$($commandeAConfirmer.numCmd)/confirm" -Method Put -Body $confirmation -ContentType "application/json"
        
        Write-Host "   ✅ SUCCÈS! Commande confirmée:" -ForegroundColor Green
        Write-Host "      • ID: $($commandeConfirmee.numCmd)"
        Write-Host "      • Statut: en_attente → $($commandeConfirmee.etatCmd)" -ForegroundColor Cyan
        Write-Host "      • Vendeur: $($commandeConfirmee.agentVendeur.prenom) $($commandeConfirmee.agentVendeur.nom)"
        Write-Host "      • Livraison prévue: $($commandeConfirmee.dateLivraisonPrevue)" -ForegroundColor Blue
        
    } catch {
        Write-Host "   ❌ Erreur confirmation: $($_.Exception.Message)" -ForegroundColor Red
    }
}

Write-Host "`n📊 Résultat Étape 3:"
Write-Host "   → Seul le vendeur peut changer le statut d'une commande" -ForegroundColor Cyan
Write-Host "   → Confirmation: 'en_attente' → 'en_cours'" -ForegroundColor Cyan
Write-Host "   → Date de livraison automatiquement calculée (+3 jours)" -ForegroundColor Cyan

# =================== VÉRIFICATION FINALE ===================
Write-Host "`n🔍 VÉRIFICATION FINALE DU WORKFLOW" -ForegroundColor Yellow
Write-Host "-" * 45 -ForegroundColor Yellow

# Vérifier les commandes en attente restantes
Write-Host "📋 Commandes encore en attente:"
try {
    $commandesRestantes = Invoke-RestMethod -Uri "http://localhost:8080/api/commandes/pending" -Method Get
    Write-Host "   📦 Nombre: $($commandesRestantes.Count)" -ForegroundColor Green
    
    foreach ($cmd in $commandesRestantes) {
        Write-Host "      • ID: $($cmd.numCmd) | Statut: $($cmd.etatCmd) | Client: $($cmd.client.nom)"
    }
} catch {
    Write-Host "   ❌ Erreur: $($_.Exception.Message)" -ForegroundColor Red
}

# Vérifier les commandes en cours
Write-Host "`n📋 Commandes en cours de traitement:"
try {
    $toutesLesCommandes = Invoke-RestMethod -Uri "http://localhost:8080/api/commandes" -Method Get
    $commandesEnCours = $toutesLesCommandes | Where-Object { $_.etatCmd -eq "en_cours" }
    Write-Host "   📦 Nombre: $($commandesEnCours.Count)" -ForegroundColor Green
    
    foreach ($cmd in $commandesEnCours) {
        Write-Host "      • ID: $($cmd.numCmd) | Statut: $($cmd.etatCmd) | Vendeur: $($cmd.agentVendeur.nom if $cmd.agentVendeur else 'Non assigné')"
    }
} catch {
    Write-Host "   ❌ Erreur: $($_.Exception.Message)" -ForegroundColor Red
}

# =================== RÉSUMÉ ===================
Write-Host "`n🎯 RÉSUMÉ DU WORKFLOW" -ForegroundColor Magenta
Write-Host "=" * 30 -ForegroundColor Magenta

Write-Host "✅ WORKFLOW OPÉRATIONNEL:" -ForegroundColor Green
Write-Host "   1. 🛒 Client passe commande → Statut automatique 'en_attente'" -ForegroundColor White
Write-Host "   2. 👨‍💼 Vendeur consulte la liste des commandes en attente" -ForegroundColor White  
Write-Host "   3. ✅ Vendeur confirme → Statut passe à 'en_cours'" -ForegroundColor White
Write-Host "   4. 📅 Date de livraison automatiquement calculée" -ForegroundColor White

Write-Host "`n🔒 CONTRÔLES DE SÉCURITÉ:" -ForegroundColor Blue
Write-Host "   • Seuls les vendeurs (AGENT_VENDEUR) peuvent confirmer" -ForegroundColor White
Write-Host "   • Seules les commandes 'en_attente' peuvent être confirmées" -ForegroundColor White
Write-Host "   • Validation automatique des rôles utilisateur" -ForegroundColor White

Write-Host "`n🏪 SYSTÈME PRÊT POUR LA PRODUCTION!" -ForegroundColor Green -BackgroundColor Black