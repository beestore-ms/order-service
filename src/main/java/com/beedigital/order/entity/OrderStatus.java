package com.beedigital.order.entity;

// Cycle de vie d'une commande.
// PENDING   : commande enregistrée, en attente de la réponse de product-service
// CONFIRMED : stock réservé par product-service
// REJECTED  : stock insuffisant ou produit introuvable
public enum OrderStatus {
    PENDING,
    CONFIRMED,
    REJECTED
}
