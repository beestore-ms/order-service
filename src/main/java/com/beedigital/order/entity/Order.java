package com.beedigital.order.entity;

import jakarta.persistence.*;

import java.time.LocalDateTime;

// "order" est un mot réservé SQL : la table s'appelle donc "orders"
@Entity
@Table(name = "orders")
public class Order {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // On stocke seulement l'identifiant du produit, pas l'objet Product :
    // le produit appartient à un autre service et à une autre base.
    private Long productId;

    private int quantity;

    @Column(length = 100, nullable = false)
    private String customerName;

    @Enumerated(EnumType.STRING)          // enregistre "PENDING" et non 0
    private OrderStatus status;

    private LocalDateTime createdAt;

    // Raison du rejet renvoyée par product-service (null si la commande n'est pas rejetée)
    @Column(length = 255)
    private String rejectionReason;

    public Order() {
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getProductId() { return productId; }
    public void setProductId(Long productId) { this.productId = productId; }

    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }

    public String getCustomerName() { return customerName; }
    public void setCustomerName(String customerName) { this.customerName = customerName; }

    public OrderStatus getStatus() { return status; }
    public void setStatus(OrderStatus status) { this.status = status; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public String getRejectionReason() { return rejectionReason; }
    public void setRejectionReason(String rejectionReason) { this.rejectionReason = rejectionReason; }
}
