
$user = "root"
$pass = ""
$db = "marchebd"

function Run-Sql {
    param($sql)
    $cmd = "mysql -u $user -D $db -e ""$sql"""
    iex $cmd
}

echo "=== ORDER 6 Details ==="
Run-Sql "SELECT * FROM commandes WHERE num_cmd = 6\G"

echo "`n=== ORDER 7 Details ==="
Run-Sql "SELECT * FROM commandes WHERE num_cmd = 7\G"

echo "`n=== LINES for 6 & 7 ==="
Run-Sql "SELECT * FROM ligne_commandes WHERE commande_id IN (6, 7)"
