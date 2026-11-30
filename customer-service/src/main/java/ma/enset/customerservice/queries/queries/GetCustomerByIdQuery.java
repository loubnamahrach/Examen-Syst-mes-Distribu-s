package ma.enset.customerservice.queries.queries;

import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor
public class GetCustomerByIdQuery {
    @Getter private final String id;
}
