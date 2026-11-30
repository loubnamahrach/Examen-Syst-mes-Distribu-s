package ma.enset.inventoryservice.queries.services;

import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import ma.enset.inventoryservice.queries.entities.Category;
import ma.enset.inventoryservice.queries.entities.Product;
import ma.enset.inventoryservice.queries.queries.GetAllCategoriesQuery;
import ma.enset.inventoryservice.queries.queries.GetAllProductsQuery;
import ma.enset.inventoryservice.queries.queries.GetCategoryByIdQuery;
import ma.enset.inventoryservice.queries.queries.GetProductByIdQuery;
import ma.enset.inventoryservice.queries.repositories.CategoryRepository;
import ma.enset.inventoryservice.queries.repositories.ProductRepository;
import org.axonframework.queryhandling.QueryHandler;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@AllArgsConstructor
@Slf4j
public class InventoryQueryHandler {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;

    @QueryHandler
    public List<Product> handle(GetAllProductsQuery query) {
        return productRepository.findAll();
    }

    @QueryHandler
    public Product handle(GetProductByIdQuery query) {
        return productRepository.findById(query.getId())
                .orElseThrow(() -> new RuntimeException("Produit introuvable avec l'ID : " + query.getId()));
    }

    @QueryHandler
    public List<Category> handle(GetAllCategoriesQuery query) {
        return categoryRepository.findAll();
    }

    @QueryHandler
    public Category handle(GetCategoryByIdQuery query) {
        return categoryRepository.findById(query.getId())
                .orElseThrow(() -> new RuntimeException("Catégorie introuvable avec l'ID : " + query.getId()));
    }
}
