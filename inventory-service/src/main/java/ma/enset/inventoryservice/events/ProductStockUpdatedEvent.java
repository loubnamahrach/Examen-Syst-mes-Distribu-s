package ma.enset.inventoryservice.events;

import lombok.Getter;

public class ProductStockUpdatedEvent extends BaseEvent<String> {
    @Getter private final int quantity;

    public ProductStockUpdatedEvent(String id, int quantity) {
        super(id);
        this.quantity = quantity;
    }
}
