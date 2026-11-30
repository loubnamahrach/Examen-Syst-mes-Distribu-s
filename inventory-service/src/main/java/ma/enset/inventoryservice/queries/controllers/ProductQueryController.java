package ma.enset.inventoryservice.queries.controllers;

import lombok.AllArgsConstructor;
import ma.enset.inventoryservice.queries.entities.Product;
import ma.enset.inventoryservice.queries.queries.GetAllProductsQuery;
import ma.enset.inventoryservice.queries.queries.GetProductByIdQuery;
import org.axonframework.messaging.responsetypes.ResponseTypes;
import org.axonframework.queryhandling.QueryGateway;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.concurrent.CompletableFuture;

@RestController
@RequestMapping("/queries/products")
@AllArgsConstructor
public class ProductQueryController {

    private final QueryGateway queryGateway;

    @GetMapping("/all")
    public CompletableFuture<List<Product>> getAllProducts() {
        return queryGateway.query(
                new GetAllProductsQuery(),
                ResponseTypes.multipleInstancesOf(Product.class)
        );
    }

    @GetMapping("/{id}")
    public CompletableFuture<Product> getProductById(@PathVariable String id) {
        return queryGateway.query(
                new GetProductByIdQuery(id),
                ResponseTypes.instanceOf(Product.class)
        );
    }
}
