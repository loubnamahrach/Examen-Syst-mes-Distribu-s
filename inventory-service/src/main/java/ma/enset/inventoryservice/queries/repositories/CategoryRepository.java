package ma.enset.inventoryservice.queries.repositories;

import ma.enset.inventoryservice.queries.entities.Category;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CategoryRepository extends JpaRepository<Category, String> {
}
