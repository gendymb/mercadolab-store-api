package dev.mercadolab.store.domain.repository;

import dev.mercadolab.store.domain.model.GenericProduct;
import dev.mercadolab.store.domain.model.Subcategory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface GenericProductRepository extends JpaRepository<GenericProduct, Long>, JpaSpecificationExecutor<GenericProduct> {

    @Modifying
    @Query("UPDATE GenericProduct gp SET gp.subcategory = NULL WHERE gp.subcategory = :subcategory")
    void unsetSubcategory(@Param("subcategory") Subcategory subcategory);

    @Modifying
    @Query("UPDATE GenericProduct gp SET gp.subcategory = NULL WHERE gp.subcategory IN :subcategories")
    void unsetSubcategories(@Param("subcategories") List<Subcategory> subcategories);

    @Query("SELECT COUNT(gp) FROM GenericProduct gp WHERE gp.isFeatured = true")
    Long countByIsFeaturedTrue();
}

