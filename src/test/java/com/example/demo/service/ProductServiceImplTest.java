package com.example.demo.service;

import com.example.demo.dto.ProductDTO;
import com.example.demo.dto.ProductResponseDTO;
import com.example.demo.entity.Product;
import com.example.demo.exception.DuplicateProductException;
import com.example.demo.exception.ProductNotFoundException;
import com.example.demo.repository.ProductRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

/**
 * Unit tests for ProductServiceImpl.
 */
@ExtendWith(MockitoExtension.class)
class ProductServiceImplTest {

    @Mock
    private ProductRepository productRepository;

    @InjectMocks
    private ProductServiceImpl productService;

    private ProductDTO productDTO;
    private Product product;
    private ProductResponseDTO expectedResponse;

    @BeforeEach
    void setUp() {
        productDTO = new ProductDTO("Test Product", new BigDecimal("99.99"), 10, "Electronics");
        
        product = new Product();
        product.setId(1L);
        product.setName("Test Product");
        product.setPrice(new BigDecimal("99.99"));
        product.setQuantity(10);
        product.setCategory("Electronics");
        product.setDeleted(false);
        product.setCreatedAt(LocalDateTime.now());
        product.setUpdatedAt(LocalDateTime.now());

        expectedResponse = new ProductResponseDTO(
                1L, "Test Product", new BigDecimal("99.99"), 10, "Electronics",
                product.getCreatedAt(), product.getUpdatedAt()
        );
    }

    @Test
    void createProduct_Success() {
        // Given
        when(productRepository.findByNameAndNotDeleted(anyString())).thenReturn(Optional.empty());
        when(productRepository.save(any(Product.class))).thenReturn(product);

        // When
        ProductResponseDTO result = productService.createProduct(productDTO);

        // Then
        assertNotNull(result);
        assertEquals(expectedResponse.getName(), result.getName());
        assertEquals(expectedResponse.getPrice(), result.getPrice());
        verify(productRepository).findByNameAndNotDeleted("Test Product");
        verify(productRepository).save(any(Product.class));
    }

    @Test
    void createProduct_DuplicateName_ThrowsException() {
        // Given
        when(productRepository.findByNameAndNotDeleted(anyString())).thenReturn(Optional.of(product));

        // When & Then
        assertThrows(DuplicateProductException.class, () -> productService.createProduct(productDTO));
        verify(productRepository).findByNameAndNotDeleted("Test Product");
        verify(productRepository, never()).save(any(Product.class));
    }

    @Test
    void getProductById_Success() {
        // Given
        when(productRepository.findByIdAndNotDeleted(1L)).thenReturn(Optional.of(product));

        // When
        ProductResponseDTO result = productService.getProductById(1L);

        // Then
        assertNotNull(result);
        assertEquals(expectedResponse.getId(), result.getId());
        assertEquals(expectedResponse.getName(), result.getName());
        verify(productRepository).findByIdAndNotDeleted(1L);
    }

    @Test
    void getProductById_NotFound_ThrowsException() {
        // Given
        when(productRepository.findByIdAndNotDeleted(1L)).thenReturn(Optional.empty());

        // When & Then
        assertThrows(ProductNotFoundException.class, () -> productService.getProductById(1L));
        verify(productRepository).findByIdAndNotDeleted(1L);
    }

    @Test
    void getAllProducts_Success() {
        // Given
        Pageable pageable = PageRequest.of(0, 10);
        Page<Product> productPage = new PageImpl<>(List.of(product));
        when(productRepository.findAllActive(pageable)).thenReturn(productPage);

        // When
        Page<ProductResponseDTO> result = productService.getAllProducts(pageable, null, null, null, null, null);

        // Then
        assertNotNull(result);
        assertEquals(1, result.getTotalElements());
        assertEquals(expectedResponse.getName(), result.getContent().get(0).getName());
        verify(productRepository).findAllActive(pageable);
    }

    @Test
    void updateProduct_Success() {
        // Given
        when(productRepository.findByIdAndNotDeleted(1L)).thenReturn(Optional.of(product));
        when(productRepository.save(any(Product.class))).thenReturn(product);

        // When
        ProductResponseDTO result = productService.updateProduct(1L, productDTO);

        // Then
        assertNotNull(result);
        assertEquals(expectedResponse.getName(), result.getName());
        verify(productRepository).findByIdAndNotDeleted(1L);
        verify(productRepository).save(product);
    }

    @Test
    void deleteProduct_Success() {
        // Given
        when(productRepository.findByIdAndNotDeleted(1L)).thenReturn(Optional.of(product));
        when(productRepository.save(any(Product.class))).thenReturn(product);

        // When
        productService.deleteProduct(1L);

        // Then
        assertTrue(product.getDeleted());
        verify(productRepository).findByIdAndNotDeleted(1L);
        verify(productRepository).save(product);
    }
}