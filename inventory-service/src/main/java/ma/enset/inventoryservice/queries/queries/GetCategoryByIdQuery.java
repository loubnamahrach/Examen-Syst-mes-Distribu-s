package ma.enset.inventoryservice.queries.queries;

import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor
public class GetCategoryByIdQuery {
    @Getter private final String id;
}
