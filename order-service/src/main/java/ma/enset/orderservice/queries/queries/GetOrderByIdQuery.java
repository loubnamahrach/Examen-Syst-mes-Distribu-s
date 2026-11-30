package ma.enset.orderservice.queries.queries;

import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor
public class GetOrderByIdQuery {
    @Getter private final String id;
}
