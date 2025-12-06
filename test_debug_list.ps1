
try {
    echo "Calling debug list..."
    $orders = Invoke-RestMethod -Uri "http://localhost:8080/api/commandes/debug-list" -Method Get
    echo "Response Type: $($orders.GetType().Name)"
    echo "Count: $($orders.Count)"
    $orders | ConvertTo-Json
} catch {
    echo "Failed to debug list."
    if ($_.Exception.Response) {
        echo "Status: $($_.Exception.Response.StatusCode)"
        $reader = New-Object System.IO.StreamReader($_.Exception.Response.GetResponseStream())
        echo "Body: $($reader.ReadToEnd())"
    } else {
        echo $_
    }
}
