package ma.enset.customerservice.queries.services;

import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import ma.enset.customerservice.queries.entities.Customer;
import ma.enset.customerservice.queries.queries.GetAllCustomersQuery;
import ma.enset.customerservice.queries.queries.GetCustomerByIdQuery;
import ma.enset.customerservice.queries.repositories.CustomerRepository;
import org.axonframework.queryhandling.QueryHandler;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@AllArgsConstructor
@Slf4j
public class CustomerQueryHandler {

    private final CustomerRepository customerRepository;

    @QueryHandler
    public List<Customer> handle(GetAllCustomersQuery query) {
        return customerRepository.findAll();
    }

    @QueryHandler
    public Customer handle(GetCustomerByIdQuery query) {
        return customerRepository.findById(query.getId())
                .orElseThrow(() -> new RuntimeException("Client introuvable avec l'ID : " + query.getId()));
    }
}
