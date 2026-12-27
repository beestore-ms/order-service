package com.beedigital.order.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

// Données envoyées par le client pour passer une commande (corps de la requête POST).
// Chaque champ a une borne : on refuse ce qui n'a pas de sens métier AVANT d'écrire en base
// et AVANT de publier dans Kafka (un événement publié ne peut plus être retiré).
public record CreateOrderRequest(
        @NotNull(message = "Le produit est obligatoire.")
        @Positive(message = "L'identifiant du produit doit être positif.")
        Long productId,

        @Min(value = 1, message = "La quantité doit être au moins 1.")
        @Max(value = 100, message = "La quantité ne peut pas dépasser 100 par commande.")
        int quantity,

        @NotBlank(message = "Le nom du client est obligatoire.")
        @Size(max = 100, message = "Le nom du client ne doit pas dépasser 100 caractères.")
        String customerName
) {
}
