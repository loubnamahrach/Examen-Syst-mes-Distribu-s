package ma.enset.customerservice.queries.services;

import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import ma.enset.customerservice.events.CustomerCreatedEvent;
import ma.enset.customerservice.events.CustomerUpdatedEvent;
import ma.enset.customerservice.queries.entities.Customer;
import ma.enset.customerservice.queries.repositories.CustomerRepository;
import org.axonframework.eventhandling.EventHandler;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@AllArgsConstructor
@Slf4j
@Transactional
public class CustomerEventHandler {

    private final CustomerRepository customerRepository;

    @EventHandler
    public void on(CustomerCreatedEvent event) {
        log.info("Handling CustomerCreatedEvent for ID: {}", event.getId());
        Customer customer = Customer.builder()
                .id(event.getId())
                .name(event.getName())
                .address(event.getAddress())
                .email(event.getEmail())
                .phone(event.getPhone())
                .build();
        customerRepository.save(customer);
    }

    @EventHandler
    public void on(CustomerUpdatedEvent event) {
        log.info("Handling CustomerUpdatedEvent for ID: {}", event.getId());
        customerRepository.findById(event.getId()).ifPresent(customer -> {
            customer.setName(event.getName());
            customer.setAddress(event.getAddress());
            customer.setEmail(event.getEmail());
            customer.setPhone(event.getPhone());
            customerRepository.save(customer);
        });
    }
}
