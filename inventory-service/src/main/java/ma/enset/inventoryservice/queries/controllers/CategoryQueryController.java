package ma.enset.inventoryservice.queries.controllers;

import lombok.AllArgsConstructor;
import ma.enset.inventoryservice.queries.entities.Category;
import ma.enset.inventoryservice.queries.queries.GetAllCategoriesQuery;
import ma.enset.inventoryservice.queries.queries.GetCategoryByIdQuery;
import org.axonframework.messaging.responsetypes.ResponseTypes;
import org.axonframework.queryhandling.QueryGateway;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.concurrent.CompletableFuture;

@RestController
@RequestMapping("/queries/categories")
@AllArgsConstructor
public class CategoryQueryController {

    private final QueryGateway queryGateway;

    @GetMapping("/all")
    public CompletableFuture<List<Category>> getAllCategories() {
        return queryGateway.query(
                new GetAllCategoriesQuery(),
                ResponseTypes.multipleInstancesOf(Category.class)
        );
    }

    @GetMapping("/{id}")
    public CompletableFuture<Category> getCategoryById(@PathVariable String id) {
        return queryGateway.query(
                new GetCategoryByIdQuery(id),
                ResponseTypes.instanceOf(Category.class)
        );
    }
}
