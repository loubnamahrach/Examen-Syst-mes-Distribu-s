package ma.enset.inventoryservice.queries.queries;

import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor
public class GetProductByIdQuery {
    @Getter private final String id;
}
