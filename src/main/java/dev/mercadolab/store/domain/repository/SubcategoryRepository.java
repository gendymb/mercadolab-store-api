package dev.mercadolab.store.domain.repository;

import dev.mercadolab.store.domain.model.Category;
import dev.mercadolab.store.domain.model.Subcategory;
import dev.mercadolab.store.dto.CategoryProductCountDTO;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface SubcategoryRepository extends JpaRepository<Subcategory, Long> {
    Optional<Subcategory> findByName(String name);
    List<Subcategory> findByCategory(Category category);

    @Query("""
        SELECT new dev.mercadolab.store.dto.CategoryProductCountDTO(
            s.id,
            (SELECT COUNT(p.id) FROM Product p WHERE p.subcategory.id = s.id),
            (SELECT COUNT(gp.id) FROM GenericProduct gp WHERE gp.subcategory.id = s.id)
        )
        FROM Subcategory s
    """)
    List<CategoryProductCountDTO> countProductsBySubcategory();
}

