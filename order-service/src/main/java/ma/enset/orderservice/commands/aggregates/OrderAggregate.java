package ma.enset.orderservice.commands.aggregates;

import lombok.NoArgsConstructor;
import ma.enset.orderservice.commands.commands.CreateOrderCommand;
import ma.enset.orderservice.commands.commands.UpdateOrderStatusCommand;
import ma.enset.orderservice.common.OrderItemDTO;
import ma.enset.orderservice.common.OrderStatus;
import ma.enset.orderservice.events.OrderCreatedEvent;
import ma.enset.orderservice.events.OrderStatusUpdatedEvent;
import org.axonframework.commandhandling.CommandHandler;
import org.axonframework.eventsourcing.EventSourcingHandler;
import org.axonframework.modelling.command.AggregateIdentifier;
import org.axonframework.modelling.command.AggregateLifecycle;
import org.axonframework.spring.stereotype.Aggregate;

import java.time.Instant;
import java.util.List;

@Aggregate
@NoArgsConstructor
public class OrderAggregate {

    @AggregateIdentifier
    private String orderId;
    private Instant orderDate;
    private Instant deliveryDate;
    private String deliveryAddress;
    private OrderStatus status;
    private String customerId;
    private List<OrderItemDTO> orderItems;

    @CommandHandler
    public OrderAggregate(CreateOrderCommand command) {
        if (command.getOrderItems() == null || command.getOrderItems().isEmpty()) {
            throw new IllegalArgumentException("Une commande doit contenir au moins une ligne de commande");
        }
        AggregateLifecycle.apply(new OrderCreatedEvent(
                command.getId(),
                command.getOrderDate() != null ? command.getOrderDate() : Instant.now(),
                command.getDeliveryDate(),
                command.getDeliveryAddress(),
                OrderStatus.CREATED,
                command.getCustomerId(),
                command.getOrderItems()
        ));
    }

    @EventSourcingHandler
    public void on(OrderCreatedEvent event) {
        this.orderId = event.getId();
        this.orderDate = event.getOrderDate();
        this.deliveryDate = event.getDeliveryDate();
        this.deliveryAddress = event.getDeliveryAddress();
        this.status = event.getStatus();
        this.customerId = event.getCustomerId();
        this.orderItems = event.getOrderItems();
    }

    @CommandHandler
    public void handle(UpdateOrderStatusCommand command) {
        AggregateLifecycle.apply(new OrderStatusUpdatedEvent(command.getId(), command.getStatus()));
    }

    @EventSourcingHandler
    public void on(OrderStatusUpdatedEvent event) {
        this.status = event.getStatus();
    }
}
