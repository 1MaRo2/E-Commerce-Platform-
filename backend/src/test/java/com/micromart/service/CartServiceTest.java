package com.micromart.service;

import com.micromart.dto.request.CartItemRequest;
import com.micromart.dto.response.CartItemResponse;
import com.micromart.dto.response.CartResponse;
import com.micromart.entity.Cart;
import com.micromart.entity.CartItem;
import com.micromart.entity.Product;
import com.micromart.entity.User;
import com.micromart.exception.ResourceNotFoundException;
import com.micromart.repository.CartItemRepository;
import com.micromart.repository.CartRepository;
import com.micromart.repository.ProductRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CartServiceTest {

    @Mock
    private CartRepository cartRepository;

    @Mock
    private CartItemRepository cartItemRepository;

    @Mock
    private ProductRepository productRepository;

    @InjectMocks
    private CartService cartService;

    private User testUser;
    private Cart testCart;
    private Product testProduct;

    @BeforeEach
    void setUp() {
        testUser = new User();
        testUser.setId(1L);
        testUser.setEmail("test@example.com");

        testCart = Cart.builder()
                .id(1L)
                .user(testUser)
                .items(new ArrayList<>())
                .build();

        testProduct = new Product();
        testProduct.setId(1L);
        testProduct.setName("Test Product");
        testProduct.setPrice(29.99);
        testProduct.setStock(100);
        testProduct.setDigital(false);
        testProduct.setImages(List.of("http://example.com/image.jpg"));
    }

    private CartItemRequest createRequest(Long productId, int quantity) {
        CartItemRequest request = new CartItemRequest();
        request.setProductId(productId);
        request.setQuantity(quantity);
        return request;
    }

    @Test
    void getCart_ReturnsEmptyCart_WhenCartDoesNotExist() {
        when(cartRepository.findByUserId(1L)).thenReturn(Optional.empty());
        when(cartRepository.save(any(Cart.class))).thenAnswer(invocation -> {
            Cart c = invocation.getArgument(0);
            c.setId(1L);
            return c;
        });

        CartResponse response = cartService.getCart(1L);

        assertNotNull(response);
        assertEquals(0, response.getItems().size());
        assertEquals(0.0, response.getTotal());
        verify(cartRepository).save(any(Cart.class));
    }

    @Test
    void getCart_ReturnsExistingCart_WhenCartExists() {
        CartItem item = CartItem.builder()
                .id(1L)
                .cart(testCart)
                .product(testProduct)
                .quantity(2)
                .build();
        testCart.getItems().add(item);

        when(cartRepository.findByUserId(1L)).thenReturn(Optional.of(testCart));

        CartResponse response = cartService.getCart(1L);

        assertNotNull(response);
        assertEquals(1, response.getItems().size());
        assertEquals(59.98, response.getTotal());
    }

    @Test
    void addToCart_AddsNewItem_WhenProductNotInCart() {
        when(cartRepository.findByUserId(1L)).thenReturn(Optional.of(testCart));
        when(productRepository.findById(1L)).thenReturn(Optional.of(testProduct));
        when(cartItemRepository.findByCartIdAndProductId(1L, 1L)).thenReturn(Optional.empty());
        when(cartItemRepository.save(any(CartItem.class))).thenAnswer(invocation -> {
            CartItem item = invocation.getArgument(0);
            item.setId(1L);
            return item;
        });

        CartItemRequest request = createRequest(1L, 3);
        CartResponse response = cartService.addToCart(1L, request);

        assertNotNull(response);
        assertEquals(1, response.getItems().size());
        assertEquals(89.97, response.getTotal());
        verify(cartItemRepository).save(any(CartItem.class));
    }

    @Test
    void addToCart_UpdatesQuantity_WhenProductAlreadyInCart() {
        CartItem existingItem = CartItem.builder()
                .id(1L)
                .cart(testCart)
                .product(testProduct)
                .quantity(2)
                .build();
        testCart.getItems().add(existingItem);

        when(cartRepository.findByUserId(1L)).thenReturn(Optional.of(testCart));
        when(productRepository.findById(1L)).thenReturn(Optional.of(testProduct));
        when(cartItemRepository.findByCartIdAndProductId(1L, 1L)).thenReturn(Optional.of(existingItem));
        when(cartItemRepository.save(any(CartItem.class))).thenReturn(existingItem);

        CartItemRequest request = createRequest(1L, 3);
        CartResponse response = cartService.addToCart(1L, request);

        assertNotNull(response);
        assertEquals(5, existingItem.getQuantity());
        verify(cartItemRepository).save(existingItem);
    }

    @Test
    void addToCart_ThrowsException_WhenProductNotFound() {
        when(cartRepository.findByUserId(1L)).thenReturn(Optional.of(testCart));
        when(productRepository.findById(99L)).thenReturn(Optional.empty());

        CartItemRequest request = createRequest(99L, 1);

        assertThrows(ResourceNotFoundException.class, () -> cartService.addToCart(1L, request));
    }

    @Test
    void updateCartItem_UpdatesQuantity_WhenQuantityGreaterThanZero() {
        CartItem item = CartItem.builder()
                .id(1L)
                .cart(testCart)
                .product(testProduct)
                .quantity(2)
                .build();
        testCart.getItems().add(item);

        when(cartRepository.findByUserId(1L)).thenReturn(Optional.of(testCart));
        when(cartItemRepository.findById(1L)).thenReturn(Optional.of(item));
        when(cartItemRepository.save(any(CartItem.class))).thenReturn(item);

        CartResponse response = cartService.updateCartItem(1L, 1L, 5);

        assertNotNull(response);
        assertEquals(5, item.getQuantity());
        verify(cartItemRepository).save(item);
    }

    @Test
    void updateCartItem_RemovesItem_WhenQuantityZeroOrLess() {
        CartItem item = CartItem.builder()
                .id(1L)
                .cart(testCart)
                .product(testProduct)
                .quantity(2)
                .build();
        testCart.getItems().add(item);

        when(cartRepository.findByUserId(1L)).thenReturn(Optional.of(testCart));
        when(cartItemRepository.findById(1L)).thenReturn(Optional.of(item));

        CartResponse response = cartService.updateCartItem(1L, 1L, 0);

        assertNotNull(response);
        assertEquals(0, testCart.getItems().size());
        verify(cartItemRepository).delete(item);
    }

    @Test
    void updateCartItem_ThrowsException_WhenCartItemNotFound() {
        when(cartRepository.findByUserId(1L)).thenReturn(Optional.of(testCart));
        when(cartItemRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> cartService.updateCartItem(1L, 99L, 5));
    }

    @Test
    void removeFromCart_RemovesItemSuccessfully() {
        CartItem item = CartItem.builder()
                .id(1L)
                .cart(testCart)
                .product(testProduct)
                .quantity(2)
                .build();
        testCart.getItems().add(item);

        when(cartRepository.findByUserId(1L)).thenReturn(Optional.of(testCart));
        when(cartItemRepository.findById(1L)).thenReturn(Optional.of(item));

        CartResponse response = cartService.removeFromCart(1L, 1L);

        assertNotNull(response);
        assertEquals(0, testCart.getItems().size());
        verify(cartItemRepository).delete(item);
    }

    @Test
    void clearCart_RemovesAllItems() {
        CartItem item1 = CartItem.builder().id(1L).cart(testCart).product(testProduct).quantity(1).build();
        CartItem item2 = CartItem.builder().id(2L).cart(testCart).product(testProduct).quantity(2).build();
        testCart.getItems().addAll(List.of(item1, item2));

        when(cartRepository.findByUserId(1L)).thenReturn(Optional.of(testCart));

        cartService.clearCart(1L);

        assertEquals(0, testCart.getItems().size());
        verify(cartItemRepository).deleteAll(testCart.getItems());
        verify(cartRepository).save(testCart);
    }
}
