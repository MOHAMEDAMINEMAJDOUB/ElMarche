
$user = "root"
$pass = ""
$db = "marchebd"

function Run-Sql {
    param($sql)
    $cmd = "mysql -u $user -D $db -e ""$sql"""
    iex $cmd
}

echo "=== USERS ==="
Run-Sql "SELECT id, nom, role FROM users"

echo "`n=== COMMANDES ==="
Run-Sql "SELECT num_cmd, client_id, agent_id, etat_cmd FROM commandes LIMIT 10"

echo "`n=== LIGNE COMMANDES ==="
Run-Sql "SELECT * FROM ligne_commandes LIMIT 5"
