package ma.enset.orderservice.queries.controllers;

import lombok.AllArgsConstructor;
import ma.enset.orderservice.queries.entities.Order;
import ma.enset.orderservice.queries.queries.GetAllOrdersQuery;
import ma.enset.orderservice.queries.queries.GetOrderByIdQuery;
import org.axonframework.messaging.responsetypes.ResponseTypes;
import org.axonframework.queryhandling.QueryGateway;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.concurrent.CompletableFuture;

@RestController
@RequestMapping("/queries/orders")
@AllArgsConstructor
public class OrderQueryController {

    private final QueryGateway queryGateway;

    @GetMapping("/all")
    public CompletableFuture<List<Order>> getAllOrders() {
        return queryGateway.query(
                new GetAllOrdersQuery(),
                ResponseTypes.multipleInstancesOf(Order.class)
        );
    }

    @GetMapping("/{id}")
    public CompletableFuture<Order> getOrderById(@PathVariable String id) {
        return queryGateway.query(
                new GetOrderByIdQuery(id),
                ResponseTypes.instanceOf(Order.class)
        );
    }
}
