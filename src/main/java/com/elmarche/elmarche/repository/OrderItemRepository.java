package com.elmarche.elmarche.repository;

import com.elmarche.elmarche.model.OrderItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface OrderItemRepository extends JpaRepository<OrderItem, Long> {

    // Find order items by order ID
    List<OrderItem> findByOrderIdOrder(Long orderId);

    // Find order items by product ID
    List<OrderItem> findByProduitNumPd(Long productId);

    // Delete order items by order ID
    void deleteByOrderIdOrder(Long orderId);
}