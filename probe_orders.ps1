
$ErrorActionPreference = "Stop"

Write-Output "Probing orders 1 to 20..."
for ($i=1; $i -le 20; $i++) {
    try {
        $u = "http://localhost:8080/api/commandes/$i"
        $o = Invoke-RestMethod -Uri $u -Method Get -ErrorAction Stop
        Write-Output "Order $i: OK"
    } catch {
        if ($_.Exception.Response) {
             $s = $_.Exception.Response.StatusCode
             Write-Output "Order $i: FAILED $s"
        } else {
             Write-Output "Order $i: FAILED (Connect Error)"
        }
    }
}

Write-Output "Checking endpoints..."
$eps = "pending", "ready-for-delivery", "late-deliveries", "count"

foreach ($e in $eps) {
    try {
        $u = "http://localhost:8080/api/commandes/$e"
        $r = Invoke-RestMethod -Uri $u -Method Get -ErrorAction Stop
        Write-Output "Endpoint $e: OK"
    } catch {
        Write-Output "Endpoint $e: FAILED"
    }
}
