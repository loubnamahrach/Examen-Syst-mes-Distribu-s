package ma.enset.orderservice.queries.services;

import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import ma.enset.orderservice.events.OrderCreatedEvent;
import ma.enset.orderservice.events.OrderStatusUpdatedEvent;
import ma.enset.orderservice.queries.entities.Order;
import ma.enset.orderservice.queries.entities.OrderItem;
import ma.enset.orderservice.queries.repositories.OrderRepository;
import org.axonframework.eventhandling.EventHandler;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
@AllArgsConstructor
@Slf4j
@Transactional
public class OrderEventHandler {

    private final OrderRepository orderRepository;
    private final KafkaTemplate<String, Object> kafkaTemplate;

    private static final String ORDERS_TOPIC = "orders-topic";

    @EventHandler
    public void on(OrderCreatedEvent event) {
        log.info("Handling OrderCreatedEvent for ID: {}", event.getId());

        Order order = Order.builder()
                .id(event.getId())
                .orderDate(event.getOrderDate())
                .deliveryDate(event.getDeliveryDate())
                .deliveryAddress(event.getDeliveryAddress())
                .status(event.getStatus())
                .customerId(event.getCustomerId())
                .orderItems(new ArrayList<>())
                .build();

        if (event.getOrderItems() != null) {
            List<OrderItem> items = event.getOrderItems().stream().map(dto -> OrderItem.builder()
                    .id(dto.getId())
                    .productId(dto.getProductId())
                    .quantity(dto.getQuantity())
                    .unitPrice(dto.getUnitPrice())
                    .discount(dto.getDiscount())
                    .order(order)
                    .build()).toList();
            order.getOrderItems().addAll(items);
        }

        orderRepository.save(order);

        // Publication de l'événement de commande dans Kafka pour le micro-service Analytics
        try {
            kafkaTemplate.send(ORDERS_TOPIC, event.getId(), event);
            log.info("Order event sent to Kafka topic '{}' for ID: {}", ORDERS_TOPIC, event.getId());
        } catch (Exception e) {
            log.error("Failed to send order event to Kafka", e);
        }
    }

    @EventHandler
    public void on(OrderStatusUpdatedEvent event) {
        log.info("Handling OrderStatusUpdatedEvent for ID: {}", event.getId());
        orderRepository.findById(event.getId()).ifPresent(order -> {
            order.setStatus(event.getStatus());
            orderRepository.save(order);
        });
    }
}
