package ma.enset.inventoryservice.events;

import lombok.Getter;
import ma.enset.inventoryservice.common.ProductState;

public class ProductStateChangedEvent extends BaseEvent<String> {
    @Getter private final ProductState state;

    public ProductStateChangedEvent(String id, ProductState state) {
        super(id);
        this.state = state;
    }
}
