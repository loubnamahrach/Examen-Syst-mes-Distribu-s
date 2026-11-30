package ma.enset.inventoryservice.events;

import lombok.Getter;
import ma.enset.inventoryservice.common.ProductState;

public class ProductCreatedEvent extends BaseEvent<String> {
    @Getter private final String name;
    @Getter private final double price;
    @Getter private final int quantity;
    @Getter private final ProductState state;
    @Getter private final String categoryId;

    public ProductCreatedEvent(String id, String name, double price, int quantity, ProductState state, String categoryId) {
        super(id);
        this.name = name;
        this.price = price;
        this.quantity = quantity;
        this.state = state;
        this.categoryId = categoryId;
    }
}
