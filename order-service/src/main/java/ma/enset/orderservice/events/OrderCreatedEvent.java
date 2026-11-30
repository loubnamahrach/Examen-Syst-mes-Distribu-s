package ma.enset.orderservice.events;

import lombok.Getter;
import ma.enset.orderservice.common.OrderItemDTO;
import ma.enset.orderservice.common.OrderStatus;

import java.time.Instant;
import java.util.List;

public class OrderCreatedEvent extends BaseEvent<String> {
    @Getter private final Instant orderDate;
    @Getter private final Instant deliveryDate;
    @Getter private final String deliveryAddress;
    @Getter private final OrderStatus status;
    @Getter private final String customerId;
    @Getter private final List<OrderItemDTO> orderItems;

    public OrderCreatedEvent(String id, Instant orderDate, Instant deliveryDate, String deliveryAddress, OrderStatus status, String customerId, List<OrderItemDTO> orderItems) {
        super(id);
        this.orderDate = orderDate;
        this.deliveryDate = deliveryDate;
        this.deliveryAddress = deliveryAddress;
        this.status = status;
        this.customerId = customerId;
        this.orderItems = orderItems;
    }
}
