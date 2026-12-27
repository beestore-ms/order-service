package com.beedigital.order.entity;

// Cycle de vie d'une commande.
// TP1 : toutes les commandes restent PENDING.
// TP3 : product-service répondra et la commande passera à CONFIRMED ou REJECTED.
public enum OrderStatus {
    PENDING,
    CONFIRMED,
    REJECTED
}
