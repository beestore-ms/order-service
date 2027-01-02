package com.beedigital.order.event;

// Copie locale du "contrat" de l'événement publié par product-service dans stock-events.
// Les noms des champs doivent correspondre exactement au JSON reçu.
public record StockCheckedEvent(
        Long orderId,
        Long productId,
        int quantity,
        boolean reserved,
        String reason
) {
}
