package com.beedigital.order.messaging;

import com.beedigital.order.event.StockCheckedEvent;
import com.beedigital.order.service.OrderService;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

// Consumer Kafka : écoute les réponses de product-service (topic stock-events)
@Component
public class StockEventListener {

    private static final Logger log = LoggerFactory.getLogger(StockEventListener.class);

    private final OrderService orderService;

    public StockEventListener(OrderService orderService) {
        this.orderService = orderService;
    }

    @KafkaListener(topics = "${app.kafka.topic-stock}", groupId = "order-service")
    public void onStockChecked(ConsumerRecord<String, StockCheckedEvent> record) {
        StockCheckedEvent event = record.value();
        log.info("Réponse reçue -> topic={} partition={} offset={} commande #{} reserved={}",
                record.topic(), record.partition(), record.offset(), event.orderId(), event.reserved());

        // Saga : dernière étape, la commande passe à CONFIRMED ou REJECTED
        orderService.applyStockResult(event);
    }
}
