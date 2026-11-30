package ma.enset.customerservice.commands.commands;

import lombok.Getter;

public class UpdateCustomerCommand extends BaseCommand<String> {
    @Getter private final String name;
    @Getter private final String address;
    @Getter private final String email;
    @Getter private final String phone;

    public UpdateCustomerCommand(String id, String name, String address, String email, String phone) {
        super(id);
        this.name = name;
        this.address = address;
        this.email = email;
        this.phone = phone;
    }
}
