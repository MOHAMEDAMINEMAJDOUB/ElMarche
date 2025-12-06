
try {
    # 1. Create order
    echo "Creating order..."
    $body = @{ clientId = 4 } | ConvertTo-Json
    $order = Invoke-RestMethod -Uri "http://localhost:8080/api/commandes/test-create" -Method Post -Body $body -ContentType "application/json"
    echo "Order created. ID: $($order.numCmd), Status: $($order.etatCmd)"

    # 2. Confirm order
    echo "Confirming order..."
    $confirmBody = @{ vendeurId = 1; notes = "Test Validation" } | ConvertTo-Json
    $confirmedOrder = Invoke-RestMethod -Uri "http://localhost:8080/api/commandes/$($order.numCmd)/confirm" -Method Put -Body $confirmBody -ContentType "application/json"
    echo "Order confirmed. Status: $($confirmedOrder.etatCmd)"

    # 3. Check ready for delivery
    echo "Checking ready for delivery..."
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
        echo "List content:"
        $readyOrders
    }

} catch {
    echo "Error occurred:"
    $_
}
