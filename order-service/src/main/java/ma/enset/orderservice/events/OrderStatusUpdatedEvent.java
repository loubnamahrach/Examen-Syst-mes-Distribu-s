package ma.enset.orderservice.events;

import lombok.Getter;
import ma.enset.orderservice.common.OrderStatus;

public class OrderStatusUpdatedEvent extends BaseEvent<String> {
    @Getter private final OrderStatus status;

    public OrderStatusUpdatedEvent(String id, OrderStatus status) {
        super(id);
        this.status = status;
    }
}
