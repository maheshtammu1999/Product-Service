package com.example.demo.service;

import com.example.demo.dto.ProductDTO;
import com.example.demo.dto.ProductResponseDTO;
import com.example.demo.entity.Product;
import com.example.demo.exception.ProductNotFoundException;
import com.example.demo.exception.DuplicateProductException;
import com.example.demo.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

/**
 * Implementation of ProductService interface.
 * Handles business logic for product operations.
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class ProductServiceImpl implements ProductService {

    private final ProductRepository productRepository;

    @Override
    public ProductResponseDTO createProduct(final ProductDTO productDTO) {
        log.debug("Creating product with name: {}", productDTO.getName());
        
        // Check for duplicate product name
        productRepository.findByNameAndNotDeleted(productDTO.getName())
                .ifPresent(product -> {
                    throw new DuplicateProductException("Product with name '" + productDTO.getName() + "' already exists");
                });

        final Product product = mapToEntity(productDTO);
        final Product savedProduct = productRepository.save(product);
        
        log.info("Product created successfully with ID: {}", savedProduct.getId());
        return mapToResponseDTO(savedProduct);
    }

    @Override
    @Transactional(readOnly = true)
    public ProductResponseDTO getProductById(final Long id) {
        log.debug("Fetching product with ID: {}", id);
        
        final Product product = productRepository.findByIdAndNotDeleted(id)
                .orElseThrow(() -> new ProductNotFoundException("Product not found with ID: " + id));
        
        return mapToResponseDTO(product);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ProductResponseDTO> getAllProducts(final Pageable pageable, final String category,
                                                 final BigDecimal minPrice, final BigDecimal maxPrice,
                                                 final Integer minQuantity, final Integer maxQuantity) {
        log.debug("Fetching products with filters - category: {}, price range: {}-{}, quantity range: {}-{}", 
                 category, minPrice, maxPrice, minQuantity, maxQuantity);

        Page<Product> products;

        if (category != null) {
            products = productRepository.findByCategoryAndNotDeleted(category, pageable);
        } else if (minPrice != null && maxPrice != null) {
            products = productRepository.findByPriceRangeAndNotDeleted(minPrice, maxPrice, pageable);
        } else if (minQuantity != null && maxQuantity != null) {
            products = productRepository.findByQuantityRangeAndNotDeleted(minQuantity, maxQuantity, pageable);
        } else {
            products = productRepository.findAllActive(pageable);
        }

        return products.map(this::mapToResponseDTO);
    }

    @Override
    public ProductResponseDTO updateProduct(final Long id, final ProductDTO productDTO) {
        log.debug("Updating product with ID: {}", id);
        
        final Product existingProduct = productRepository.findByIdAndNotDeleted(id)
                .orElseThrow(() -> new ProductNotFoundException("Product not found with ID: " + id));

        // Check for duplicate name if name is being changed
        if (!existingProduct.getName().equals(productDTO.getName())) {
            productRepository.findByNameAndNotDeleted(productDTO.getName())
                    .ifPresent(product -> {
                        throw new DuplicateProductException("Product with name '" + productDTO.getName() + "' already exists");
                    });
        }

        existingProduct.setName(productDTO.getName());
        existingProduct.setPrice(productDTO.getPrice());
        existingProduct.setQuantity(productDTO.getQuantity());
        existingProduct.setCategory(productDTO.getCategory());

        final Product updatedProduct = productRepository.save(existingProduct);
        
        log.info("Product updated successfully with ID: {}", updatedProduct.getId());
        return mapToResponseDTO(updatedProduct);
    }

    @Override
    public ProductResponseDTO patchProduct(final Long id, final ProductDTO productDTO) {
        log.debug("Partially updating product with ID: {}", id);
        
        final Product existingProduct = productRepository.findByIdAndNotDeleted(id)
                .orElseThrow(() -> new ProductNotFoundException("Product not found with ID: " + id));

        // Update only non-null fields
        if (productDTO.getName() != null && !existingProduct.getName().equals(productDTO.getName())) {
            productRepository.findByNameAndNotDeleted(productDTO.getName())
                    .ifPresent(product -> {
                        throw new DuplicateProductException("Product with name '" + productDTO.getName() + "' already exists");
                    });
            existingProduct.setName(productDTO.getName());
        }
        
        if (productDTO.getPrice() != null) {
            existingProduct.setPrice(productDTO.getPrice());
        }
        
        if (productDTO.getQuantity() != null) {
            existingProduct.setQuantity(productDTO.getQuantity());
        }
        
        if (productDTO.getCategory() != null) {
            existingProduct.setCategory(productDTO.getCategory());
        }

        final Product updatedProduct = productRepository.save(existingProduct);
        
        log.info("Product partially updated successfully with ID: {}", updatedProduct.getId());
        return mapToResponseDTO(updatedProduct);
    }

    @Override
    public void deleteProduct(final Long id) {
        log.debug("Soft deleting product with ID: {}", id);
        
        final Product product = productRepository.findByIdAndNotDeleted(id)
                .orElseThrow(() -> new ProductNotFoundException("Product not found with ID: " + id));

        product.setDeleted(true);
        productRepository.save(product);
        
        log.info("Product soft deleted successfully with ID: {}", id);
    }

    /**
     * Maps ProductDTO to Product entity.
     *
     * @param productDTO product DTO
     * @return product entity
     */
    private Product mapToEntity(final ProductDTO productDTO) {
        final Product product = new Product();
        product.setName(productDTO.getName());
        product.setPrice(productDTO.getPrice());
        product.setQuantity(productDTO.getQuantity());
        product.setCategory(productDTO.getCategory());
        product.setDeleted(false);
        return product;
    }

    /**
     * Maps Product entity to ProductResponseDTO.
     *
     * @param product product entity
     * @return product response DTO
     */
    private ProductResponseDTO mapToResponseDTO(final Product product) {
        return new ProductResponseDTO(
                product.getId(),
                product.getName(),
                product.getPrice(),
                product.getQuantity(),
                product.getCategory(),
                product.getCreatedAt(),
                product.getUpdatedAt()
        );
    }
}