package ma.enset.inventoryservice.commands.commands;

import lombok.Getter;
import ma.enset.inventoryservice.common.ProductState;

public class ChangeProductStateCommand extends BaseCommand<String> {
    @Getter private final ProductState state;

    public ChangeProductStateCommand(String id, ProductState state) {
        super(id);
        this.state = state;
    }
}
