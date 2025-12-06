
$user = "root"
$pass = ""
$db = "marchebd"

function Run-Sql {
    param($sql)
    $cmd = "mysql -u $user -D $db -e ""$sql"""
    iex $cmd
}

echo "=== PRODUCTS ==="
Run-Sql "SELECT num_pd FROM produits"

echo "`n=== INVALID FKs in COMMANDES ==="
Run-Sql "SELECT num_cmd, client_id, agent_id, livreur_id FROM commandes WHERE client_id NOT IN (SELECT id FROM users) OR (agent_id IS NOT NULL AND agent_id NOT IN (SELECT id FROM users)) OR (livreur_id IS NOT NULL AND livreur_id NOT IN (SELECT id FROM users))"

echo "`n=== ETAT CMD ==="
Run-Sql "SELECT num_cmd, etat_cmd FROM commandes"
