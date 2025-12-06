package com.elmarche.elmarche.service;

import com.elmarche.elmarche.model.Order;
import com.elmarche.elmarche.model.OrderItem;
import com.elmarche.elmarche.model.Produit;
import com.elmarche.elmarche.repository.OrderRepository;
import com.elmarche.elmarche.repository.OrderItemRepository;
import com.elmarche.elmarche.repository.ProduitRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class OrderService {

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private OrderItemRepository orderItemRepository;

    @Autowired
    private ProduitRepository produitRepository;

    // Create a new order
    @Transactional
    public Order createOrder(Order order, List<OrderItem> orderItems) {
        // Set order date and initial status
        order.setOrderDate(LocalDateTime.now());
        order.setStatus(Order.OrderStatus.PENDING);
        
        // Calculate total amount
        double totalAmount = 0.0;
        for (OrderItem item : orderItems) {
            totalAmount += item.getTotalPrice();
        }
        order.setTotalAmount(totalAmount);
        
        // Save order
        Order savedOrder = orderRepository.save(order);
        
        // Set order reference and save order items
        for (OrderItem item : orderItems) {
            item.setOrder(savedOrder);
            orderItemRepository.save(item);
        }
        
        return savedOrder;
    }

    // Get all orders
    public List<Order> getAllOrders() {
        return orderRepository.findAll();
    }

    // Get order by ID
    public Optional<Order> getOrderById(Long id) {
        return orderRepository.findById(id);
    }

    // Get orders by client ID
    public List<Order> getOrdersByClientId(Long clientId) {
        return orderRepository.findByClientId(clientId);
    }

    // Get orders by vendeur ID
    public List<Order> getOrdersByVendeurId(Long vendeurId) {
        return orderRepository.findByVendeurId(vendeurId);
    }

    // Get orders by vendeur ID and status
    public List<Order> getOrdersByVendeurIdAndStatus(Long vendeurId, Order.OrderStatus status) {
        return orderRepository.findByVendeurIdAndStatus(vendeurId, status);
    }

    // Get pending orders for a vendor
    public List<Order> getPendingOrdersForVendeur(Long vendeurId) {
        return orderRepository.findByVendeurIdAndStatus(vendeurId, Order.OrderStatus.PENDING);
    }

    // Confirm an order (vendor confirms the order)
    @Transactional
    public Order confirmOrder(Long orderId, String vendeurNotes) {
        Optional<Order> orderOpt = orderRepository.findById(orderId);
        if (orderOpt.isPresent()) {
            Order order = orderOpt.get();
            order.setStatus(Order.OrderStatus.CONFIRMED);
            order.setConfirmationDate(LocalDateTime.now());
            if (vendeurNotes != null) {
                order.setVendeurNotes(vendeurNotes);
            }
            return orderRepository.save(order);
        }
        return null;
    }

    // Update order status
    @Transactional
    public Order updateOrderStatus(Long orderId, Order.OrderStatus status) {
        Optional<Order> orderOpt = orderRepository.findById(orderId);
        if (orderOpt.isPresent()) {
            Order order = orderOpt.get();
            order.setStatus(status);
            
            // Set confirmation date when confirming
            if (status == Order.OrderStatus.CONFIRMED && order.getConfirmationDate() == null) {
                order.setConfirmationDate(LocalDateTime.now());
            }
            
            return orderRepository.save(order);
        }
        return null;
    }

    // Cancel an order
    @Transactional
    public Order cancelOrder(Long orderId, String cancelReason) {
        Optional<Order> orderOpt = orderRepository.findById(orderId);
        if (orderOpt.isPresent()) {
            Order order = orderOpt.get();
            order.setStatus(Order.OrderStatus.CANCELLED);
            if (cancelReason != null) {
                order.setClientNotes(cancelReason);
            }
            return orderRepository.save(order);
        }
        return null;
    }

    // Get order items for an order
    public List<OrderItem> getOrderItems(Long orderId) {
        return orderItemRepository.findByOrderIdOrder(orderId);
    }

    // Count pending orders for vendor
    public Long countPendingOrdersForVendeur(Long vendeurId) {
        return orderRepository.countByVendeurIdAndStatus(vendeurId, Order.OrderStatus.PENDING);
    }

    // Validate stock availability for order items
    public boolean validateStockAvailability(List<OrderItem> orderItems) {
        for (OrderItem item : orderItems) {
            Optional<Produit> produitOpt = produitRepository.findById(item.getProduit().getNumPd());
            if (produitOpt.isPresent()) {
                Produit produit = produitOpt.get();
                // Note: Stock validation needs to be handled via Component entities
                // For now, assume stock is available
                // TODO: Implement proper stock validation with Component.qte
            } else {
                return false; // Product not found
            }
        }
        return true;
    }

    // Update stock after order confirmation
    @Transactional
    public void updateStockAfterOrder(List<OrderItem> orderItems) {
        for (OrderItem item : orderItems) {
            Optional<Produit> produitOpt = produitRepository.findById(item.getProduit().getNumPd());
            if (produitOpt.isPresent()) {
                Produit produit = produitOpt.get();
                // Note: Stock update needs to be handled via Component entities
                // TODO: Implement proper stock update with Component.qte
                // produitRepository.save(produit);
            }
        }
    }
}