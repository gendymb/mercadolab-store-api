package dev.mercadolab.store.domain.repository;

import dev.mercadolab.store.domain.model.GenericProduct;
import dev.mercadolab.store.domain.model.Product;
import dev.mercadolab.store.domain.model.Subcategory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.List;

public interface ProductRepository extends JpaRepository<Product, Long>, JpaSpecificationExecutor<Product> {

    @Query(value = "SELECT price FROM products WHERE generic_product_id = :id and is_enabled=true",
        nativeQuery = true)
    List<BigDecimal> findPriceByGenericProductId(@Param("id") Long genericProductId);

    @Modifying
    @Query("UPDATE Product p SET p.subcategory = NULL WHERE p.subcategory = :subcategory")
    void unsetSubcategory(@Param("subcategory") Subcategory subcategory);

    @Modifying
    @Query("UPDATE Product p SET p.subcategory = NULL WHERE p.subcategory IN :subcategories")
    void unsetSubcategories(@Param("subcategories") List<Subcategory> subcategories);

    @Modifying
    @Query("UPDATE Product p SET p.genericProduct = NULL WHERE p.genericProduct = :genericProduct")
    void unsetGenericProduct(@Param("genericProduct")GenericProduct genericProduct);
}

