package dev.mercadolab.store.domain.model;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.Check;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;

@Entity
@Table(name = "generic_products")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Check(constraints = "min_price <= max_price")
public class GenericProduct {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column
    private String name;

    @Column(name = "min_price", nullable = false, columnDefinition = "NUMERIC DEFAULT 0")
    private BigDecimal minPrice;

    @Column(name = "max_price", nullable = false, columnDefinition = "NUMERIC DEFAULT 0")
    private BigDecimal maxPrice;

    @Column
    private String description;

    @Column(nullable = false)
    private String image;

    @Column(name = "is_visible", nullable = false, columnDefinition = "BOOLEAN DEFAULT FALSE")
    private Boolean isVisible;

    @Column(name = "is_featured", nullable = false, columnDefinition = "BOOLEAN DEFAULT FALSE")
    private Boolean isFeatured;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "subcategory_id")
    private Subcategory subcategory;

    @Column(name = "subcategory_id", insertable = false, updatable = false)
    private Long subcategoryId;

    @OneToMany(mappedBy = "genericProduct", fetch = FetchType.LAZY, cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    private List<Product> products;

    @Column(nullable = false, columnDefinition = "TIMESTAMP WITH TIME ZONE DEFAULT NOW()")
    private OffsetDateTime timestamp = OffsetDateTime.now();
}

