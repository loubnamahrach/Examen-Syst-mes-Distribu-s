package ma.enset.orderservice.commands.commands;

import lombok.Getter;
import ma.enset.orderservice.common.OrderStatus;

public class UpdateOrderStatusCommand extends BaseCommand<String> {
    @Getter private final OrderStatus status;

    public UpdateOrderStatusCommand(String id, OrderStatus status) {
        super(id);
        this.status = status;
    }
}
