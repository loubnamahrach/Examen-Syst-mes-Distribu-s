package ma.enset.customerservice.commands.aggregates;

import lombok.NoArgsConstructor;
import ma.enset.customerservice.commands.commands.CreateCustomerCommand;
import ma.enset.customerservice.commands.commands.UpdateCustomerCommand;
import ma.enset.customerservice.events.CustomerCreatedEvent;
import ma.enset.customerservice.events.CustomerUpdatedEvent;
import org.axonframework.commandhandling.CommandHandler;
import org.axonframework.eventsourcing.EventSourcingHandler;
import org.axonframework.modelling.command.AggregateIdentifier;
import org.axonframework.modelling.command.AggregateLifecycle;
import org.axonframework.spring.stereotype.Aggregate;

@Aggregate
@NoArgsConstructor
public class CustomerAggregate {

    @AggregateIdentifier
    private String customerId;
    private String name;
    private String address;
    private String email;
    private String phone;

    @CommandHandler
    public CustomerAggregate(CreateCustomerCommand command) {
        if (command.getEmail() == null || command.getEmail().isBlank()) {
            throw new IllegalArgumentException("L'adresse email du client ne peut pas être vide");
        }
        AggregateLifecycle.apply(new CustomerCreatedEvent(
                command.getId(),
                command.getName(),
                command.getAddress(),
                command.getEmail(),
                command.getPhone()
        ));
    }

    @EventSourcingHandler
    public void on(CustomerCreatedEvent event) {
        this.customerId = event.getId();
        this.name = event.getName();
        this.address = event.getAddress();
        this.email = event.getEmail();
        this.phone = event.getPhone();
    }

    @CommandHandler
    public void handle(UpdateCustomerCommand command) {
        AggregateLifecycle.apply(new CustomerUpdatedEvent(
                command.getId(),
                command.getName(),
                command.getAddress(),
                command.getEmail(),
                command.getPhone()
        ));
    }

    @EventSourcingHandler
    public void on(CustomerUpdatedEvent event) {
        this.name = event.getName();
        this.address = event.getAddress();
        this.email = event.getEmail();
        this.phone = event.getPhone();
    }
}
