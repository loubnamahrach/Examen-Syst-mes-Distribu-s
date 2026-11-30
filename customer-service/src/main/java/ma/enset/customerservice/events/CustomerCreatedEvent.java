package ma.enset.customerservice.events;

import lombok.Getter;

public class CustomerCreatedEvent extends BaseEvent<String> {
    @Getter private final String name;
    @Getter private final String address;
    @Getter private final String email;
    @Getter private final String phone;

    public CustomerCreatedEvent(String id, String name, String address, String email, String phone) {
        super(id);
        this.name = name;
        this.address = address;
        this.email = email;
        this.phone = phone;
    }
}
