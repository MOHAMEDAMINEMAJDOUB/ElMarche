
try {
    # 1. Create order using standard endpoint
    echo "Creating order via POJO..."
    $body = @{ 
        client = @{ id = 4 };
        lieuLivraison = "Paris";
        typeEmballage = "Standard"
    } | ConvertTo-Json -Depth 4
    
    echo "Body: $body"
    
    $order = Invoke-RestMethod -Uri "http://localhost:8080/api/commandes" -Method Post -Body $body -ContentType "application/json"
    echo "Order created. ID: $($order.numCmd), Status: $($order.etatCmd)"

    # 2. Confirm order
    echo "Confirming order..."
    $confirmBody = @{ vendeurId = 1; notes = "Test Validation" } | ConvertTo-Json
    $confirmedOrder = Invoke-RestMethod -Uri "http://localhost:8080/api/commandes/$($order.numCmd)/confirm" -Method Put -Body $confirmBody -ContentType "application/json"
    echo "Order confirmed. Status: $($confirmedOrder.etatCmd)"

    # 3. Check ready for delivery
    echo "Checking ready for delivery..."
    try {
        $readyOrders = Invoke-RestMethod -Uri "http://localhost:8080/api/commandes/ready-for-delivery" -Method Get
        echo "Ready orders count: $($readyOrders.Count)"
        
        $found = $false
        foreach ($o in $readyOrders) {
            if ($o.numCmd -eq $order.numCmd) {
                echo "SUCCESS: Created order found in ready-for-delivery list!"
                $found = $true
                break
            }
        }
        
        if (-not $found) {
            echo "FAILURE: Created order NOT found in ready-for-delivery list."
        }
    } catch {
        echo "Check failed (maybe 404 meaning no orders?)"
        echo $_
    }

} catch {
    echo "Error occurred:"
    $_
    if ($_.Exception.Response) {
        echo "Response Status: $($_.Exception.Response.StatusCode)"
        $reader = New-Object System.IO.StreamReader($_.Exception.Response.GetResponseStream())
        echo "Response Body: $($reader.ReadToEnd())"
    }
}
