
Write-Output "Waiting for Angular to recompile..."
Start-Sleep -Seconds 8

Write-Output "Opening browser to test..."
Start-Process "http://localhost:4200/deliverer/orders"
