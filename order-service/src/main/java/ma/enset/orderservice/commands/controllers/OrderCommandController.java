package ma.enset.orderservice.commands.controllers;

import lombok.AllArgsConstructor;
import ma.enset.orderservice.commands.commands.CreateOrderCommand;
import ma.enset.orderservice.commands.commands.UpdateOrderStatusCommand;
import ma.enset.orderservice.commands.dtos.CreateOrderRequestDTO;
import ma.enset.orderservice.commands.dtos.UpdateOrderStatusRequestDTO;
import org.axonframework.commandhandling.gateway.CommandGateway;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

@RestController
@RequestMapping("/commands/orders")
@AllArgsConstructor
public class OrderCommandController {

    private final CommandGateway commandGateway;

    @PostMapping("/create")
    public CompletableFuture<String> createOrder(@RequestBody CreateOrderRequestDTO request) {
        String orderId = UUID.randomUUID().toString();
        // Attribuer des ID aux items s'ils sont nuls
        if (request.getItems() != null) {
            request.getItems().forEach(item -> {
                if (item.getId() == null) {
                    item.setId(UUID.randomUUID().toString());
                }
            });
        }
        return commandGateway.send(new CreateOrderCommand(
                orderId,
                Instant.now(),
                request.getDeliveryDate(),
                request.getDeliveryAddress(),
                request.getCustomerId(),
                request.getItems()
        ));
    }

    @PutMapping("/update-status/{id}")
    public CompletableFuture<String> updateStatus(@PathVariable String id, @RequestBody UpdateOrderStatusRequestDTO request) {
        return commandGateway.send(new UpdateOrderStatusCommand(id, request.getStatus()));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<String> handleException(Exception exception) {
        return new ResponseEntity<>(exception.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
    }
}
