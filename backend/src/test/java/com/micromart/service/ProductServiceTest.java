package com.micromart.service;

import com.micromart.dto.request.ProductRequest;
import com.micromart.dto.response.ProductResponse;
import com.micromart.entity.Category;
import com.micromart.entity.Product;
import com.micromart.exception.ResourceNotFoundException;
import com.micromart.repository.CategoryRepository;
import com.micromart.repository.ProductRepository;
import com.micromart.repository.ReviewRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    @Mock
    private ProductRepository productRepository;

    @Mock
    private CategoryRepository categoryRepository;

    @Mock
    private ReviewRepository reviewRepository;

    @InjectMocks
    private ProductService productService;

    private Product testProduct;
    private Category testCategory;

    @BeforeEach
    void setUp() {
        testCategory = Category.builder()
                .id(1L)
                .name("Electronics")
                .slug("electronics")
                .build();

        testProduct = Product.builder()
                .id(1L)
                .name("Test Product")
                .description("Test Description")
                .price(99.99)
                .stock(50)
                .category(testCategory)
                .images(new ArrayList<>(List.of("http://example.com/img.jpg")))
                .active(true)
                .isDigital(false)
                .build();
    }

    @Test
    void getAllProducts_ReturnsPageOfProducts() {
        Page<Product> productPage = new PageImpl<>(List.of(testProduct));
        when(productRepository.findByActiveTrue(any(Pageable.class))).thenReturn(productPage);
        when(reviewRepository.getAverageRatingForProduct(1L)).thenReturn(4.5);
        when(reviewRepository.getReviewCountForProduct(1L)).thenReturn(10L);

        Page<ProductResponse> result = productService.getAllProducts(PageRequest.of(0, 10));

        assertNotNull(result);
        assertEquals(1, result.getTotalElements());
        assertEquals("Test Product", result.getContent().get(0).getName());
        verify(productRepository).findByActiveTrue(any(Pageable.class));
    }

    @Test
    void getProductsByCategory_ReturnsFilteredProducts() {
        Page<Product> productPage = new PageImpl<>(List.of(testProduct));
        when(productRepository.findByCategoryIdAndActiveTrue(eq(1L), any(Pageable.class))).thenReturn(productPage);
        when(reviewRepository.getAverageRatingForProduct(1L)).thenReturn(4.0);
        when(reviewRepository.getReviewCountForProduct(1L)).thenReturn(5L);

        Page<ProductResponse> result = productService.getProductsByCategory(1L, PageRequest.of(0, 10));

        assertNotNull(result);
        assertEquals(1, result.getTotalElements());
        verify(productRepository).findByCategoryIdAndActiveTrue(eq(1L), any(Pageable.class));
    }

    @Test
    void searchProducts_ReturnsMatchingProducts() {
        Page<Product> productPage = new PageImpl<>(List.of(testProduct));
        when(productRepository.searchProducts(eq("Test"), any(Pageable.class))).thenReturn(productPage);
        when(reviewRepository.getAverageRatingForProduct(1L)).thenReturn(4.0);
        when(reviewRepository.getReviewCountForProduct(1L)).thenReturn(5L);

        Page<ProductResponse> result = productService.searchProducts("Test", PageRequest.of(0, 10));

        assertNotNull(result);
        assertEquals(1, result.getTotalElements());
        verify(productRepository).searchProducts(eq("Test"), any(Pageable.class));
    }

    @Test
    void getProductById_ReturnsProduct_WhenExists() {
        when(productRepository.findById(1L)).thenReturn(Optional.of(testProduct));
        when(reviewRepository.getAverageRatingForProduct(1L)).thenReturn(4.5);
        when(reviewRepository.getReviewCountForProduct(1L)).thenReturn(10L);

        ProductResponse result = productService.getProductById(1L);

        assertNotNull(result);
        assertEquals("Test Product", result.getName());
        assertEquals(99.99, result.getPrice());
        verify(productRepository).findById(1L);
    }

    @Test
    void getProductById_ThrowsException_WhenNotFound() {
        when(productRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> productService.getProductById(99L));
    }

    @Test
    void createProduct_CreatesSuccessfully() {
        ProductRequest request = new ProductRequest();
        request.setName("New Product");
        request.setDescription("New Desc");
        request.setPrice(49.99);
        request.setStock(100);
        request.setCategoryId(1L);

        when(categoryRepository.findById(1L)).thenReturn(Optional.of(testCategory));
        when(productRepository.save(any(Product.class))).thenAnswer(invocation -> {
            Product p = invocation.getArgument(0);
            p.setId(2L);
            return p;
        });

        ProductResponse result = productService.createProduct(request);

        assertNotNull(result);
        assertEquals("New Product", result.getName());
        verify(productRepository).save(any(Product.class));
    }

    @Test
    void createProduct_ThrowsException_WhenCategoryNotFound() {
        ProductRequest request = new ProductRequest();
        request.setName("New Product");
        request.setPrice(49.99);
        request.setStock(100);
        request.setCategoryId(99L);

        when(categoryRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> productService.createProduct(request));
    }

    @Test
    void updateProduct_UpdatesSuccessfully() {
        ProductRequest request = new ProductRequest();
        request.setName("Updated Product");
        request.setPrice(149.99);
        request.setStock(200);

        when(productRepository.findById(1L)).thenReturn(Optional.of(testProduct));
        when(productRepository.save(any(Product.class))).thenReturn(testProduct);
        when(reviewRepository.getAverageRatingForProduct(1L)).thenReturn(4.0);
        when(reviewRepository.getReviewCountForProduct(1L)).thenReturn(5L);

        ProductResponse result = productService.updateProduct(1L, request);

        assertNotNull(result);
        assertEquals("Updated Product", testProduct.getName());
        verify(productRepository).save(any(Product.class));
    }

    @Test
    void deleteProduct_SoftDeletesSuccessfully() {
        when(productRepository.findById(1L)).thenReturn(Optional.of(testProduct));
        when(productRepository.save(any(Product.class))).thenReturn(testProduct);

        productService.deleteProduct(1L);

        assertFalse(testProduct.isActive());
        verify(productRepository).save(testProduct);
    }
}
