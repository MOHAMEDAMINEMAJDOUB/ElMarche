
try {
    # 1. Create order using standard endpoint
    echo "Creating order via POJO..."
    $body = @{ 
        client = @{ id = 4 };
        lieuLivraison = "Paris";
        typeEmballage = "Standard"
    } | ConvertTo-Json -Depth 4
    
    echo "Body: $body"
    
    try {
        $order = Invoke-RestMethod -Uri "http://localhost:8080/api/commandes" -Method Post -Body $body -ContentType "application/json"
        echo "Order created. ID: $($order.numCmd)"
    } catch {
        echo "Create failed."
        $stream = $_.Exception.Response.GetResponseStream()
        $reader = New-Object System.IO.StreamReader($stream)
        $respBody = $reader.ReadToEnd()
        echo "Status: $($_.Exception.Response.StatusCode)"
        echo "Response: $respBody"
        exit
    }

} catch {
    echo "Unexpected error:"
    $_
}
