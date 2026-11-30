package ma.enset.inventoryservice.commands.commands;

import lombok.Getter;

public class CreateCategoryCommand extends BaseCommand<String> {
    @Getter private final String name;
    @Getter private final String description;

    public CreateCategoryCommand(String id, String name, String description) {
        super(id);
        this.name = name;
        this.description = description;
    }
}
