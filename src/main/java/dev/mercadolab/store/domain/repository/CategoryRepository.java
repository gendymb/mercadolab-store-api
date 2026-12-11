package dev.mercadolab.store.domain.repository;

import dev.mercadolab.store.domain.model.Category;
import dev.mercadolab.store.dto.CategoryProductCountDTO;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface CategoryRepository extends JpaRepository<Category, Long> {
    Optional<Category> findByName(String name);

    @Query("""
        SELECT new dev.mercadolab.store.dto.CategoryProductCountDTO(
            c.id,
            (SELECT COUNT(p.id) FROM Product p WHERE p.subcategory.categoryId = c.id),
            (SELECT COUNT(gp.id) FROM GenericProduct gp WHERE gp.subcategory.categoryId = c.id)
        )
        FROM Category c
    """)
    List<CategoryProductCountDTO> countProductsByCategory();
}

