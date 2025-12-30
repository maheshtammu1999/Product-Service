package com.example.demo.controller;

import com.example.demo.dto.ProductDTO;
import com.example.demo.dto.ProductResponseDTO;
import com.example.demo.service.ProductService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;

/**
 * REST Controller for Product management operations.
 * Provides endpoints for CRUD operations on products.
 */
@RestController
@RequestMapping("/api/products")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Product Management", description = "APIs for managing products")
public class ProductController {

    private final ProductService productService;

    /**
     * Create a new product.
     *
     * @param productDTO product data transfer object
     * @return created product response
     */
    @PostMapping
    @Operation(summary = "Create a new product", description = "Creates a new product with the provided details")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Product created successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid input data"),
            @ApiResponse(responseCode = "409", description = "Product with same name already exists")
    })
    public ResponseEntity<ProductResponseDTO> createProduct(@Valid @RequestBody final ProductDTO productDTO) {
        log.info("Creating new product with name: {}", productDTO.getName());
        final ProductResponseDTO createdProduct = productService.createProduct(productDTO);
        return new ResponseEntity<>(createdProduct, HttpStatus.CREATED);
    }

    /**
     * Get product by ID.
     *
     * @param id product ID
     * @return product response
     */
    @GetMapping("/{id}")
    @Operation(summary = "Get product by ID", description = "Retrieves a product by its unique identifier")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Product found"),
            @ApiResponse(responseCode = "404", description = "Product not found")
    })
    public ResponseEntity<ProductResponseDTO> getProductById(
            @Parameter(description = "Product ID", required = true)
            @PathVariable final Long id) {
        log.info("Fetching product with ID: {}", id);
        final ProductResponseDTO product = productService.getProductById(id);
        return ResponseEntity.ok(product);
    }

    /**
     * Get all products with pagination, sorting, and filtering.
     *
     * @param page page number (0-based)
     * @param size page size
     * @param sortBy field to sort by
     * @param sortDir sort direction (asc/desc)
     * @param category category filter
     * @param minPrice minimum price filter
     * @param maxPrice maximum price filter
     * @param minQuantity minimum quantity filter
     * @param maxQuantity maximum quantity filter
     * @return page of products
     */
    @GetMapping
    @Operation(summary = "Get all products", description = "Retrieves all products with pagination, sorting, and filtering options")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Products retrieved successfully")
    })
    public ResponseEntity<Page<ProductResponseDTO>> getAllProducts(
            @Parameter(description = "Page number (0-based)")
            @RequestParam(defaultValue = "0") final int page,
            @Parameter(description = "Page size")
            @RequestParam(defaultValue = "10") final int size,
            @Parameter(description = "Field to sort by")
            @RequestParam(defaultValue = "id") final String sortBy,
            @Parameter(description = "Sort direction (asc/desc)")
            @RequestParam(defaultValue = "asc") final String sortDir,
            @Parameter(description = "Filter by category")
            @RequestParam(required = false) final String category,
            @Parameter(description = "Minimum price filter")
            @RequestParam(required = false) final BigDecimal minPrice,
            @Parameter(description = "Maximum price filter")
            @RequestParam(required = false) final BigDecimal maxPrice,
            @Parameter(description = "Minimum quantity filter")
            @RequestParam(required = false) final Integer minQuantity,
            @Parameter(description = "Maximum quantity filter")
            @RequestParam(required = false) final Integer maxQuantity) {

        log.info("Fetching products - page: {}, size: {}, sortBy: {}, sortDir: {}", page, size, sortBy, sortDir);

        final Sort sort = sortDir.equalsIgnoreCase("desc") ? 
                Sort.by(sortBy).descending() : Sort.by(sortBy).ascending();
        final Pageable pageable = PageRequest.of(page, size, sort);

        final Page<ProductResponseDTO> products = productService.getAllProducts(
                pageable, category, minPrice, maxPrice, minQuantity, maxQuantity);

        return ResponseEntity.ok(products);
    }

    /**
     * Update product completely (PUT operation).
     *
     * @param id product ID
     * @param productDTO product data transfer object
     * @return updated product response
     */
    @PutMapping("/{id}")
    @Operation(summary = "Update product completely", description = "Updates all fields of a product")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Product updated successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid input data"),
            @ApiResponse(responseCode = "404", description = "Product not found"),
            @ApiResponse(responseCode = "409", description = "Product with same name already exists")
    })
    public ResponseEntity<ProductResponseDTO> updateProduct(
            @Parameter(description = "Product ID", required = true)
            @PathVariable final Long id,
            @Valid @RequestBody final ProductDTO productDTO) {
        log.info("Updating product with ID: {}", id);
        final ProductResponseDTO updatedProduct = productService.updateProduct(id, productDTO);
        return ResponseEntity.ok(updatedProduct);
    }

    /**
     * Update product partially (PATCH operation).
     *
     * @param id product ID
     * @param productDTO product data transfer object with partial data
     * @return updated product response
     */
    @PatchMapping("/{id}")
    @Operation(summary = "Update product partially", description = "Updates only the provided fields of a product")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Product updated successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid input data"),
            @ApiResponse(responseCode = "404", description = "Product not found"),
            @ApiResponse(responseCode = "409", description = "Product with same name already exists")
    })
    public ResponseEntity<ProductResponseDTO> patchProduct(
            @Parameter(description = "Product ID", required = true)
            @PathVariable final Long id,
            @RequestBody final ProductDTO productDTO) {
        log.info("Partially updating product with ID: {}", id);
        final ProductResponseDTO updatedProduct = productService.patchProduct(id, productDTO);
        return ResponseEntity.ok(updatedProduct);
    }

    /**
     * Delete product (soft delete).
     *
     * @param id product ID
     * @return no content response
     */
    @DeleteMapping("/{id}")
    @Operation(summary = "Delete product", description = "Soft deletes a product by marking it as deleted")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Product deleted successfully"),
            @ApiResponse(responseCode = "404", description = "Product not found")
    })
    public ResponseEntity<Void> deleteProduct(
            @Parameter(description = "Product ID", required = true)
            @PathVariable final Long id) {
        log.info("Deleting product with ID: {}", id);
        productService.deleteProduct(id);
        return ResponseEntity.noContent().build();
    }
}