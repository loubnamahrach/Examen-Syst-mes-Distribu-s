package ma.enset.customerservice.commands.controllers;

import lombok.AllArgsConstructor;
import ma.enset.customerservice.commands.commands.CreateCustomerCommand;
import ma.enset.customerservice.commands.commands.UpdateCustomerCommand;
import ma.enset.customerservice.commands.dtos.CreateCustomerRequestDTO;
import ma.enset.customerservice.commands.dtos.UpdateCustomerRequestDTO;
import org.axonframework.commandhandling.gateway.CommandGateway;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;
import java.util.concurrent.CompletableFuture;

@RestController
@RequestMapping("/commands/customers")
@AllArgsConstructor
public class CustomerCommandController {

    private final CommandGateway commandGateway;

    @PostMapping("/create")
    public CompletableFuture<String> createCustomer(@RequestBody CreateCustomerRequestDTO request) {
        return commandGateway.send(new CreateCustomerCommand(
                UUID.randomUUID().toString(),
                request.getName(),
                request.getAddress(),
                request.getEmail(),
                request.getPhone()
        ));
    }

    @PutMapping("/update/{id}")
    public CompletableFuture<String> updateCustomer(@PathVariable String id, @RequestBody UpdateCustomerRequestDTO request) {
        return commandGateway.send(new UpdateCustomerCommand(
                id,
                request.getName(),
                request.getAddress(),
                request.getEmail(),
                request.getPhone()
        ));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<String> handleException(Exception exception) {
        return new ResponseEntity<>(exception.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
    }
}
