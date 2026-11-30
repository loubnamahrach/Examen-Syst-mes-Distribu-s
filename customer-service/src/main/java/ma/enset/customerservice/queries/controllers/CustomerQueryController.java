package ma.enset.customerservice.queries.controllers;

import lombok.AllArgsConstructor;
import ma.enset.customerservice.queries.entities.Customer;
import ma.enset.customerservice.queries.queries.GetAllCustomersQuery;
import ma.enset.customerservice.queries.queries.GetCustomerByIdQuery;
import org.axonframework.messaging.responsetypes.ResponseTypes;
import org.axonframework.queryhandling.QueryGateway;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.concurrent.CompletableFuture;

@RestController
@RequestMapping("/queries/customers")
@AllArgsConstructor
public class CustomerQueryController {

    private final QueryGateway queryGateway;

    @GetMapping("/all")
    public CompletableFuture<List<Customer>> getAllCustomers() {
        return queryGateway.query(
                new GetAllCustomersQuery(),
                ResponseTypes.multipleInstancesOf(Customer.class)
        );
    }

    @GetMapping("/{id}")
    public CompletableFuture<Customer> getCustomerById(@PathVariable String id) {
        return queryGateway.query(
                new GetCustomerByIdQuery(id),
                ResponseTypes.instanceOf(Customer.class)
        );
    }
}
