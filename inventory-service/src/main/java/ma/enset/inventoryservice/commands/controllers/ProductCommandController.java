package ma.enset.inventoryservice.commands.controllers;

import lombok.AllArgsConstructor;
import ma.enset.inventoryservice.commands.commands.ChangeProductStateCommand;
import ma.enset.inventoryservice.commands.commands.CreateProductCommand;
import ma.enset.inventoryservice.commands.commands.UpdateProductStockCommand;
import ma.enset.inventoryservice.commands.dtos.ChangeStateRequestDTO;
import ma.enset.inventoryservice.commands.dtos.CreateProductRequestDTO;
import ma.enset.inventoryservice.commands.dtos.UpdateStockRequestDTO;
import org.axonframework.commandhandling.gateway.CommandGateway;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;
import java.util.concurrent.CompletableFuture;

@RestController
@RequestMapping("/commands/products")
@AllArgsConstructor
public class ProductCommandController {

    private final CommandGateway commandGateway;

    @PostMapping("/create")
    public CompletableFuture<String> createProduct(@RequestBody CreateProductRequestDTO request) {
        return commandGateway.send(new CreateProductCommand(
                UUID.randomUUID().toString(),
                request.getName(),
                request.getPrice(),
                request.getQuantity(),
                request.getState(),
                request.getCategoryId()
        ));
    }

    @PutMapping("/update-stock/{id}")
    public CompletableFuture<String> updateStock(@PathVariable String id, @RequestBody UpdateStockRequestDTO request) {
        return commandGateway.send(new UpdateProductStockCommand(id, request.getQuantity()));
    }

    @PutMapping("/change-state/{id}")
    public CompletableFuture<String> changeState(@PathVariable String id, @RequestBody ChangeStateRequestDTO request) {
        return commandGateway.send(new ChangeProductStateCommand(id, request.getState()));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<String> handleException(Exception exception) {
        return new ResponseEntity<>(exception.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
    }
}
