package com.beedigital.order.event;

import java.time.LocalDateTime;

// Événement métier publié dans Kafka : "une commande vient d'être créée".
// Un événement décrit un fait passé (nom au participe passé : Created).
public record OrderCreatedEvent(
        Long orderId,
        Long productId,
        int quantity,
        String customerName,
        LocalDateTime createdAt
) {
}
