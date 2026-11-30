package ma.enset.inventoryservice.events;

import lombok.Getter;

public class CategoryCreatedEvent extends BaseEvent<String> {
    @Getter private final String name;
    @Getter private final String description;

    public CategoryCreatedEvent(String id, String name, String description) {
        super(id);
        this.name = name;
        this.description = description;
    }
}
