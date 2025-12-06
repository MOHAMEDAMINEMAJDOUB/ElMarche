package com.elmarche.elmarche.controller;

import com.elmarche.elmarche.model.Order;
import com.elmarche.elmarche.model.OrderItem;
import com.elmarche.elmarche.service.OrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    @Autowired
    private OrderService orderService;

    // Create a new order
    @PostMapping
    public ResponseEntity<Order> createOrder(@RequestBody Map<String, Object> orderData) {
        try {
            // Extract order information
            Order order = new Order();
            order.setClientId(Long.valueOf(orderData.get("clientId").toString()));
            order.setVendeurId(Long.valueOf(orderData.get("vendeurId").toString()));
            
            // Note: deliveryAddress is handled via clientNotes for now
            if (orderData.containsKey("deliveryFee")) {
                order.setDeliveryFee(Double.valueOf(orderData.get("deliveryFee").toString()));
            }
            if (orderData.containsKey("clientNotes")) {
                order.setClientNotes(orderData.get("clientNotes").toString());
            }

            // Extract order items
            @SuppressWarnings("unchecked")
            List<Map<String, Object>> itemsData = (List<Map<String, Object>>) orderData.get("items");
            List<OrderItem> orderItems = new ArrayList<>();
            
            for (Map<String, Object> itemData : itemsData) {
                OrderItem item = new OrderItem();
                
                // Create a simple Produit object with just the ID
                com.elmarche.elmarche.model.Produit produit = new com.elmarche.elmarche.model.Produit();
                produit.setNumPd(Long.valueOf(itemData.get("productId").toString()));
                item.setProduit(produit);
                
                item.setQuantity(Integer.valueOf(itemData.get("quantity").toString()));
                item.setUnitPrice(Double.valueOf(itemData.get("unitPrice").toString()));
                item.setTotalPrice(Double.valueOf(itemData.get("totalPrice").toString()));
                
                orderItems.add(item);
            }

            // Validate stock availability
            if (!orderService.validateStockAvailability(orderItems)) {
                return ResponseEntity.badRequest().build();
            }

            Order createdOrder = orderService.createOrder(order, orderItems);
            return ResponseEntity.ok(createdOrder);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    // Get all orders
    @GetMapping
    public ResponseEntity<List<Order>> getAllOrders() {
        List<Order> orders = orderService.getAllOrders();
        return ResponseEntity.ok(orders);
    }

    // Get order by ID
    @GetMapping("/{id}")
    public ResponseEntity<Order> getOrderById(@PathVariable Long id) {
        Optional<Order> order = orderService.getOrderById(id);
        return order.map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    // Get orders by client ID
    @GetMapping("/client/{clientId}")
    public ResponseEntity<List<Order>> getOrdersByClientId(@PathVariable Long clientId) {
        List<Order> orders = orderService.getOrdersByClientId(clientId);
        return ResponseEntity.ok(orders);
    }

    // Get orders by vendeur ID
    @GetMapping("/vendeur/{vendeurId}")
    public ResponseEntity<List<Order>> getOrdersByVendeurId(@PathVariable Long vendeurId) {
        List<Order> orders = orderService.getOrdersByVendeurId(vendeurId);
        return ResponseEntity.ok(orders);
    }

    // Get pending orders for vendor
    @GetMapping("/vendeur/{vendeurId}/pending")
    public ResponseEntity<List<Order>> getPendingOrdersForVendeur(@PathVariable Long vendeurId) {
        List<Order> orders = orderService.getPendingOrdersForVendeur(vendeurId);
        return ResponseEntity.ok(orders);
    }

    // Confirm an order (vendor confirms)
    @PutMapping("/{id}/confirm")
    public ResponseEntity<Order> confirmOrder(@PathVariable Long id, @RequestBody(required = false) Map<String, String> notes) {
        String vendeurNotes = notes != null ? notes.get("vendeurNotes") : null;
        Order confirmedOrder = orderService.confirmOrder(id, vendeurNotes);
        
        if (confirmedOrder != null) {
            // Update stock after confirmation
            List<OrderItem> orderItems = orderService.getOrderItems(id);
            orderService.updateStockAfterOrder(orderItems);
            return ResponseEntity.ok(confirmedOrder);
        }
        return ResponseEntity.notFound().build();
    }

    // Update order status
    @PutMapping("/{id}/status")
    public ResponseEntity<Order> updateOrderStatus(@PathVariable Long id, @RequestBody Map<String, String> statusData) {
        try {
            Order.OrderStatus status = Order.OrderStatus.valueOf(statusData.get("status"));
            Order updatedOrder = orderService.updateOrderStatus(id, status);
            
            if (updatedOrder != null) {
                return ResponseEntity.ok(updatedOrder);
            }
            return ResponseEntity.notFound().build();
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    // Cancel an order
    @PutMapping("/{id}/cancel")
    public ResponseEntity<Order> cancelOrder(@PathVariable Long id, @RequestBody(required = false) Map<String, String> cancelData) {
        String cancelReason = cancelData != null ? cancelData.get("reason") : null;
        Order cancelledOrder = orderService.cancelOrder(id, cancelReason);
        
        if (cancelledOrder != null) {
            return ResponseEntity.ok(cancelledOrder);
        }
        return ResponseEntity.notFound().build();
    }

    // Get order items for an order
    @GetMapping("/{id}/items")
    public ResponseEntity<List<OrderItem>> getOrderItems(@PathVariable Long id) {
        List<OrderItem> orderItems = orderService.getOrderItems(id);
        return ResponseEntity.ok(orderItems);
    }

    // Count pending orders for vendor
    @GetMapping("/vendeur/{vendeurId}/pending/count")
    public ResponseEntity<Long> countPendingOrdersForVendeur(@PathVariable Long vendeurId) {
        Long count = orderService.countPendingOrdersForVendeur(vendeurId);
        return ResponseEntity.ok(count);
    }
}