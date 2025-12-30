package com.example.demo.service;

import com.example.demo.dto.ProductDTO;
import com.example.demo.dto.ProductResponseDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;

/**
 * Service interface for Product operations.
 * Defines business logic methods for product management.
 */
public interface ProductService {

    /**
     * Create a new product.
     *
     * @param productDTO product data transfer object
     * @return created product response DTO
     */
    ProductResponseDTO createProduct(ProductDTO productDTO);

    /**
     * Get product by ID.
     *
     * @param id product ID
     * @return product response DTO
     */
    ProductResponseDTO getProductById(Long id);

    /**
     * Get all products with pagination and filtering.
     *
     * @param pageable pagination information
     * @param category optional category filter
     * @param minPrice optional minimum price filter
     * @param maxPrice optional maximum price filter
     * @param minQuantity optional minimum quantity filter
     * @param maxQuantity optional maximum quantity filter
     * @return page of product response DTOs
     */
    Page<ProductResponseDTO> getAllProducts(Pageable pageable, String category, 
                                          BigDecimal minPrice, BigDecimal maxPrice,
                                          Integer minQuantity, Integer maxQuantity);

    /**
     * Update product completely (PUT operation).
     *
     * @param id product ID
     * @param productDTO product data transfer object
     * @return updated product response DTO
     */
    ProductResponseDTO updateProduct(Long id, ProductDTO productDTO);

    /**
     * Update product partially (PATCH operation).
     *
     * @param id product ID
     * @param productDTO product data transfer object with partial data
     * @return updated product response DTO
     */
    ProductResponseDTO patchProduct(Long id, ProductDTO productDTO);

    /**
     * Soft delete product.
     *
     * @param id product ID
     */
    void deleteProduct(Long id);
}