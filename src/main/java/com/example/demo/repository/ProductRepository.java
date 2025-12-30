package com.example.demo.repository;

import com.example.demo.entity.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.Optional;

/**
 * Repository interface for Product entity operations.
 * Provides methods for CRUD operations with soft delete support.
 */
@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {

    /**
     * Find all non-deleted products.
     *
     * @param pageable pagination information
     * @return page of non-deleted products
     */
    @Query("SELECT p FROM Product p WHERE p.deleted = false")
    Page<Product> findAllActive(Pageable pageable);

    /**
     * Find non-deleted product by ID.
     *
     * @param id product ID
     * @return optional product if found and not deleted
     */
    @Query("SELECT p FROM Product p WHERE p.id = :id AND p.deleted = false")
    Optional<Product> findByIdAndNotDeleted(@Param("id") Long id);

    /**
     * Find non-deleted product by name.
     *
     * @param name product name
     * @return optional product if found and not deleted
     */
    @Query("SELECT p FROM Product p WHERE p.name = :name AND p.deleted = false")
    Optional<Product> findByNameAndNotDeleted(@Param("name") String name);

    /**
     * Find products by category with pagination.
     *
     * @param category product category
     * @param pageable pagination information
     * @return page of products in the specified category
     */
    @Query("SELECT p FROM Product p WHERE p.category = :category AND p.deleted = false")
    Page<Product> findByCategoryAndNotDeleted(@Param("category") String category, Pageable pageable);

    /**
     * Find products by price range with pagination.
     *
     * @param minPrice minimum price
     * @param maxPrice maximum price
     * @param pageable pagination information
     * @return page of products within the price range
     */
    @Query("SELECT p FROM Product p WHERE p.price BETWEEN :minPrice AND :maxPrice AND p.deleted = false")
    Page<Product> findByPriceRangeAndNotDeleted(@Param("minPrice") BigDecimal minPrice, 
                                               @Param("maxPrice") BigDecimal maxPrice, 
                                               Pageable pageable);

    /**
     * Find products by quantity range with pagination.
     *
     * @param minQuantity minimum quantity
     * @param maxQuantity maximum quantity
     * @param pageable pagination information
     * @return page of products within the quantity range
     */
    @Query("SELECT p FROM Product p WHERE p.quantity BETWEEN :minQuantity AND :maxQuantity AND p.deleted = false")
    Page<Product> findByQuantityRangeAndNotDeleted(@Param("minQuantity") Integer minQuantity, 
                                                  @Param("maxQuantity") Integer maxQuantity, 
                                                  Pageable pageable);
}