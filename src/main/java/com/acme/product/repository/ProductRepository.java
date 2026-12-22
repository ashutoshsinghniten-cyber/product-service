package com.acme.product.repository;

import com.acme.product.domain.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {

    boolean existsBySku(String sku);

    @Query(value = "SELECT * FROM products WHERE (name REGEXP :pattern OR description REGEXP :pattern) "
            + "AND price BETWEEN :minPrice AND :maxPrice",
            nativeQuery = true)
    List<Product> searchByPatternAndRange(@Param("pattern") String pattern,
                                           @Param("minPrice") BigDecimal minPrice,
                                           @Param("maxPrice") BigDecimal maxPrice);
}
