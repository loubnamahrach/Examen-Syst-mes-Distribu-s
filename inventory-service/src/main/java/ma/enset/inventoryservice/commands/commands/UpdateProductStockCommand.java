package ma.enset.inventoryservice.commands.commands;

import lombok.Getter;

public class UpdateProductStockCommand extends BaseCommand<String> {
    @Getter private final int quantity;

    public UpdateProductStockCommand(String id, int quantity) {
        super(id);
        this.quantity = quantity;
    }
}
