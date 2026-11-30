package ma.enset.orderservice.queries.services;

import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import ma.enset.orderservice.queries.entities.Order;
import ma.enset.orderservice.queries.queries.GetAllOrdersQuery;
import ma.enset.orderservice.queries.queries.GetOrderByIdQuery;
import ma.enset.orderservice.queries.repositories.OrderRepository;
import org.axonframework.queryhandling.QueryHandler;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@AllArgsConstructor
@Slf4j
public class OrderQueryHandler {

    private final OrderRepository orderRepository;

    @QueryHandler
    public List<Order> handle(GetAllOrdersQuery query) {
        return orderRepository.findAll();
    }

    @QueryHandler
    public Order handle(GetOrderByIdQuery query) {
        return orderRepository.findById(query.getId())
                .orElseThrow(() -> new RuntimeException("Commande introuvable avec l'ID : " + query.getId()));
    }
}
