package ma.enset.orderservice.commands.commands;

import lombok.Getter;
import ma.enset.orderservice.common.OrderItemDTO;

import java.time.Instant;
import java.util.List;

public class CreateOrderCommand extends BaseCommand<String> {
    @Getter private final Instant orderDate;
    @Getter private final Instant deliveryDate;
    @Getter private final String deliveryAddress;
    @Getter private final String customerId;
    @Getter private final List<OrderItemDTO> orderItems;

    public CreateOrderCommand(String id, Instant orderDate, Instant deliveryDate, String deliveryAddress, String customerId, List<OrderItemDTO> orderItems) {
        super(id);
        this.orderDate = orderDate;
        this.deliveryDate = deliveryDate;
        this.deliveryAddress = deliveryAddress;
        this.customerId = customerId;
        this.orderItems = orderItems;
    }
}
