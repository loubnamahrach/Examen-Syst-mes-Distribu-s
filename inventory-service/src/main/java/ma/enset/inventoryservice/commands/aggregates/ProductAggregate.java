package ma.enset.inventoryservice.commands.aggregates;

import lombok.NoArgsConstructor;
import ma.enset.inventoryservice.commands.commands.ChangeProductStateCommand;
import ma.enset.inventoryservice.commands.commands.CreateProductCommand;
import ma.enset.inventoryservice.commands.commands.UpdateProductStockCommand;
import ma.enset.inventoryservice.common.ProductState;
import ma.enset.inventoryservice.events.ProductCreatedEvent;
import ma.enset.inventoryservice.events.ProductStateChangedEvent;
import ma.enset.inventoryservice.events.ProductStockUpdatedEvent;
import org.axonframework.commandhandling.CommandHandler;
import org.axonframework.eventsourcing.EventSourcingHandler;
import org.axonframework.modelling.command.AggregateIdentifier;
import org.axonframework.modelling.command.AggregateLifecycle;
import org.axonframework.spring.stereotype.Aggregate;

@Aggregate
@NoArgsConstructor
public class ProductAggregate {

    @AggregateIdentifier
    private String productId;
    private String name;
    private double price;
    private int quantity;
    private ProductState state;
    private String categoryId;

    @CommandHandler
    public ProductAggregate(CreateProductCommand command) {
        if (command.getPrice() <= 0) {
            throw new IllegalArgumentException("Le prix du produit doit être strictement positif");
        }
        if (command.getQuantity() < 0) {
            throw new IllegalArgumentException("La quantité en stock ne peut pas être négative");
        }
        ProductState initialState = (command.getQuantity() == 0) ? ProductState.OUT_OF_STOCK : command.getState();

        AggregateLifecycle.apply(new ProductCreatedEvent(
                command.getId(),
                command.getName(),
                command.getPrice(),
                command.getQuantity(),
                initialState,
                command.getCategoryId()
        ));
    }

    @EventSourcingHandler
    public void on(ProductCreatedEvent event) {
        this.productId = event.getId();
        this.name = event.getName();
        this.price = event.getPrice();
        this.quantity = event.getQuantity();
        this.state = event.getState();
        this.categoryId = event.getCategoryId();
    }

    @CommandHandler
    public void handle(UpdateProductStockCommand command) {
        if (command.getQuantity() < 0) {
            throw new IllegalArgumentException("La quantité en stock ne peut pas être négative");
        }
        AggregateLifecycle.apply(new ProductStockUpdatedEvent(command.getId(), command.getQuantity()));

        if (command.getQuantity() == 0 && this.state != ProductState.OUT_OF_STOCK) {
            AggregateLifecycle.apply(new ProductStateChangedEvent(command.getId(), ProductState.OUT_OF_STOCK));
        } else if (command.getQuantity() > 0 && this.state == ProductState.OUT_OF_STOCK) {
            AggregateLifecycle.apply(new ProductStateChangedEvent(command.getId(), ProductState.AVAILABLE));
        }
    }

    @EventSourcingHandler
    public void on(ProductStockUpdatedEvent event) {
        this.quantity = event.getQuantity();
    }

    @CommandHandler
    public void handle(ChangeProductStateCommand command) {
        AggregateLifecycle.apply(new ProductStateChangedEvent(command.getId(), command.getState()));
    }

    @EventSourcingHandler
    public void on(ProductStateChangedEvent event) {
        this.state = event.getState();
    }
}
