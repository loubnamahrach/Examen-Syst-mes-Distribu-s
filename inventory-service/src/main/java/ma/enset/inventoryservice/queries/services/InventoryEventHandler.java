package ma.enset.inventoryservice.queries.services;

import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import ma.enset.inventoryservice.events.CategoryCreatedEvent;
import ma.enset.inventoryservice.events.ProductCreatedEvent;
import ma.enset.inventoryservice.events.ProductStateChangedEvent;
import ma.enset.inventoryservice.events.ProductStockUpdatedEvent;
import ma.enset.inventoryservice.queries.entities.Category;
import ma.enset.inventoryservice.queries.entities.Product;
import ma.enset.inventoryservice.queries.repositories.CategoryRepository;
import ma.enset.inventoryservice.queries.repositories.ProductRepository;
import org.axonframework.eventhandling.EventHandler;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@AllArgsConstructor
@Slf4j
@Transactional
public class InventoryEventHandler {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;

    @EventHandler
    public void on(CategoryCreatedEvent event) {
        log.info("Handling CategoryCreatedEvent for ID: {}", event.getId());
        Category category = Category.builder()
                .id(event.getId())
                .name(event.getName())
                .description(event.getDescription())
                .build();
        categoryRepository.save(category);
    }

    @EventHandler
    public void on(ProductCreatedEvent event) {
        log.info("Handling ProductCreatedEvent for ID: {}", event.getId());
        Category category = null;
        if (event.getCategoryId() != null) {
            category = categoryRepository.findById(event.getCategoryId()).orElse(null);
        }
        Product product = Product.builder()
                .id(event.getId())
                .name(event.getName())
                .price(event.getPrice())
                .quantity(event.getQuantity())
                .state(event.getState())
                .category(category)
                .build();
        productRepository.save(product);
    }

    @EventHandler
    public void on(ProductStockUpdatedEvent event) {
        log.info("Handling ProductStockUpdatedEvent for ID: {}", event.getId());
        productRepository.findById(event.getId()).ifPresent(product -> {
            product.setQuantity(event.getQuantity());
            productRepository.save(product);
        });
    }

    @EventHandler
    public void on(ProductStateChangedEvent event) {
        log.info("Handling ProductStateChangedEvent for ID: {}", event.getId());
        productRepository.findById(event.getId()).ifPresent(product -> {
            product.setState(event.getState());
            productRepository.save(product);
        });
    }
}
