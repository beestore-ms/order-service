package com.beedigital.order.service;

import com.beedigital.order.dto.CreateOrderRequest;
import com.beedigital.order.entity.Order;
import com.beedigital.order.entity.OrderStatus;
import com.beedigital.order.event.OrderCreatedEvent;
import com.beedigital.order.event.StockCheckedEvent;
import com.beedigital.order.messaging.OrderEventPublisher;
import com.beedigital.order.repository.OrderRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;

import static org.springframework.http.HttpStatus.NOT_FOUND;

@Service
public class OrderService {

    private static final Logger log = LoggerFactory.getLogger(OrderService.class);

    private final OrderRepository repository;
    private final OrderEventPublisher publisher;

    public OrderService(OrderRepository repository, OrderEventPublisher publisher) {
        this.repository = repository;
        this.publisher = publisher;
    }

    // Pas de @Transactional ici : save() valide la commande en base AVANT la publication.
    // Sinon, la réponse de product-service pourrait arriver avant que la commande soit visible.
    public Order create(CreateOrderRequest request) {
        // 1) Enregistrer la commande dans SA base, avec le statut PENDING
        Order order = new Order();
        order.setProductId(request.productId());
        order.setQuantity(request.quantity());
        order.setCustomerName(request.customerName());
        order.setStatus(OrderStatus.PENDING);
        order.setCreatedAt(LocalDateTime.now());
        Order saved = repository.save(order);

        // 2) Publier l'événement : order-service ne connaît pas les consommateurs,
        //    il annonce seulement qu'une commande a été créée.
        publisher.publish(new OrderCreatedEvent(
                saved.getId(),
                saved.getProductId(),
                saved.getQuantity(),
                saved.getCustomerName(),
                saved.getCreatedAt()
        ));

        // Question de réflexion : que se passe-t-il si la base est mise à jour
        // mais que Kafka est indisponible ? (piste : le pattern Outbox)
        return saved;
    }

    // Saga : réponse de product-service -> la commande quitte l'état PENDING
    @Transactional
    public void applyStockResult(StockCheckedEvent event) {
        Order order = repository.findById(event.orderId()).orElse(null);
        if (order == null) {
            log.warn("Réponse reçue pour une commande inconnue : #{}", event.orderId());
            return;
        }
        // Un message peut être relivré : on ne traite que les commandes encore en attente
        if (order.getStatus() != OrderStatus.PENDING) {
            log.info("Commande #{} déjà traitée ({}), message ignoré", order.getId(), order.getStatus());
            return;
        }
        if (event.reserved()) {
            order.setStatus(OrderStatus.CONFIRMED);
        } else {
            order.setStatus(OrderStatus.REJECTED);
            order.setRejectionReason(event.reason());
        }
        log.info("Commande #{} -> {}", order.getId(), order.getStatus());
    }

    public List<Order> findAll() {
        return repository.findAll();
    }

    public Order findById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "Commande " + id + " introuvable"));
    }
}
