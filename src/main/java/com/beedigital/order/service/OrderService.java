package com.beedigital.order.service;

import com.beedigital.order.dto.CreateOrderRequest;
import com.beedigital.order.entity.Order;
import com.beedigital.order.entity.OrderStatus;
import com.beedigital.order.event.OrderCreatedEvent;
import com.beedigital.order.messaging.OrderEventPublisher;
import com.beedigital.order.repository.OrderRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;

import static org.springframework.http.HttpStatus.NOT_FOUND;

@Service
public class OrderService {

    private final OrderRepository repository;
    private final OrderEventPublisher publisher;

    public OrderService(OrderRepository repository, OrderEventPublisher publisher) {
        this.repository = repository;
        this.publisher = publisher;
    }

    @Transactional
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
        // mais que Kafka est indisponible ? (réponse au TP4 : pattern Outbox)
        return saved;
    }

    public List<Order> findAll() {
        return repository.findAll();
    }

    public Order findById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "Commande " + id + " introuvable"));
    }
}
