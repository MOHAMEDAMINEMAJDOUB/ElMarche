
try {
    echo "Listing all orders..."
    $orders = Invoke-RestMethod -Uri "http://localhost:8080/api/commandes" -Method Get
    echo "Count: $($orders.Count)"
    foreach ($o in $orders) {
        echo "ID: $($o.numCmd) | Status: $($o.etatCmd) | Client: $($o.client.nom)"
    }
} catch {
    echo "Failed to list orders."
    if ($_.Exception.Response) {
        echo "Status: $($_.Exception.Response.StatusCode)"
        $reader = New-Object System.IO.StreamReader($_.Exception.Response.GetResponseStream())
        echo "Body: $($reader.ReadToEnd())"
    } else {
        echo $_
    }
}
