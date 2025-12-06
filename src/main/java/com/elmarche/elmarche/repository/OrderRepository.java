package com.elmarche.elmarche.repository;

import com.elmarche.elmarche.model.Order;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {

    // Find orders by client ID
    List<Order> findByClientId(Long clientId);

    // Find orders by vendeur ID
    List<Order> findByVendeurId(Long vendeurId);

    // Find orders by status
    List<Order> findByStatus(Order.OrderStatus status);

    // Find orders by vendeur ID and status
    List<Order> findByVendeurIdAndStatus(Long vendeurId, Order.OrderStatus status);

    // Find orders by client ID and status
    List<Order> findByClientIdAndStatus(Long clientId, Order.OrderStatus status);

    // Count orders by status
    Long countByStatus(Order.OrderStatus status);

    // Count orders by vendeur and status
    Long countByVendeurIdAndStatus(Long vendeurId, Order.OrderStatus status);
}