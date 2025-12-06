package com.elmarche.elmarche.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "orders")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class Order {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idOrder;

    @Column(nullable = false)
    private Long clientId;

    @Column(nullable = false)
    private Long vendeurId;

    @Column(nullable = false)
    private Double totalAmount;

    @Column(nullable = false)
    private Double deliveryFee;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private OrderStatus status;

    @Column(nullable = false)
    private LocalDateTime orderDate;

    private LocalDateTime confirmationDate;

    private String clientNotes;
    private String vendeurNotes;

    // Order items
    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonManagedReference("order-items")
    private List<OrderItem> orderItems = new ArrayList<>();

    public enum OrderStatus {
        PENDING,      // En attente de confirmation
        CONFIRMED,    // Confirmée par le vendeur
        PREPARING,    // En préparation
        READY,        // Prête pour livraison
        DELIVERED,    // Livrée
        CANCELLED     // Annulée
    }
}