package com.micromart.service;

import com.micromart.dto.request.CheckoutRequest;
import com.micromart.dto.response.CouponResponse;
import com.micromart.dto.response.OrderResponse;
import com.micromart.entity.*;
import com.micromart.exception.BadRequestException;
import com.micromart.exception.ResourceNotFoundException;
import com.micromart.repository.*;
import com.stripe.exception.StripeException;
import com.stripe.model.PaymentIntent;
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
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private CartRepository cartRepository;

    @Mock
    private CartItemRepository cartItemRepository;

    @Mock
    private ProductRepository productRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private StripeService stripeService;

    @Mock
    private TransactionRepository transactionRepository;

    @Mock
    private CouponService couponService;

    @Mock
    private com.micromart.service.EmailService emailService;

    @Mock
    private NotificationService notificationService;

    @InjectMocks
    private OrderService orderService;

    private User testUser;
    private Cart testCart;
    private Product testProduct;
    private Order order;

    @BeforeEach
    void setUp() {
        testUser = User.builder()
                .id(1L)
                .email("test@example.com")
                .walletBalance(100.0)
                .build();

        testProduct = Product.builder()
                .id(1L)
                .name("Test Product")
                .price(50.0)
                .stock(10)
                .isDigital(false)
                .build();

        CartItem cartItem = CartItem.builder()
                .id(1L)
                .product(testProduct)
                .quantity(2)
                .cart(testCart)
                .build();

        testCart = Cart.builder()
                .id(1L)
                .user(testUser)
                .items(new ArrayList<>(List.of(cartItem)))
                .build();
        cartItem.setCart(testCart);

        order = Order.builder()
                .id(1L)
                .user(testUser)
                .total(100.0)
                .status(Order.OrderStatus.PROCESSING)
                .items(new ArrayList<>())
                .build();
    }

    @Test
    void checkout_CreatesOrderSuccessfully() throws StripeException {
        CheckoutRequest request = new CheckoutRequest();
        request.setUseWalletBalance(false);

        when(cartRepository.findByUserId(1L)).thenReturn(Optional.of(testCart));
        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));
        PaymentIntent mockPi = createMockPaymentIntent("pi_123", "succeeded");
        when(stripeService.createPaymentIntentWithMethod(anyDouble(), anyString(), any(), anyString()))
                .thenReturn(mockPi);
        when(orderRepository.save(any(Order.class))).thenAnswer(invocation -> {
            Order o = invocation.getArgument(0);
            o.setId(1L);
            return o;
        });

        OrderResponse response = orderService.checkout(1L, request);

        assertNotNull(response);
        assertEquals(1L, response.getId());
        verify(orderRepository).save(any(Order.class));
        verify(emailService).sendOrderConfirmation(eq(testUser), any(Order.class));
    }

    @Test
    void checkout_ThrowsException_WhenCartEmpty() {
        Cart emptyCart = Cart.builder().id(1L).user(testUser).items(new ArrayList<>()).build();
        when(cartRepository.findByUserId(1L)).thenReturn(Optional.of(emptyCart));

        CheckoutRequest request = new CheckoutRequest();

        assertThrows(BadRequestException.class, () -> orderService.checkout(1L, request));
    }

    @Test
    void checkout_UsesWalletBalance_WhenRequested() throws StripeException {
        CheckoutRequest request = new CheckoutRequest();
        request.setUseWalletBalance(true);

        when(cartRepository.findByUserId(1L)).thenReturn(Optional.of(testCart));
        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));
        when(orderRepository.save(any(Order.class))).thenAnswer(invocation -> {
            Order o = invocation.getArgument(0);
            o.setId(1L);
            return o;
        });

        orderService.checkout(1L, request);

        assertEquals(0.0, testUser.getWalletBalance(), 0.01);
        verify(transactionRepository).save(any(com.micromart.entity.Transaction.class));
    }

    @Test
    void getUserOrders_ReturnsUserOrders() {
        when(orderRepository.findByUserIdOrderByCreatedAtDesc(eq(1L), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(order)));

        Page<OrderResponse> result = orderService.getUserOrders(1L, PageRequest.of(0, 10));

        assertNotNull(result);
        assertEquals(1, result.getTotalElements());
        verify(orderRepository).findByUserIdOrderByCreatedAtDesc(eq(1L), any(Pageable.class));
    }

    @Test
    void getOrderById_ReturnsOrder_WhenExists() {
        when(orderRepository.findById(1L)).thenReturn(Optional.of(order));

        OrderResponse response = orderService.getOrderById(1L);

        assertNotNull(response);
        assertEquals(1L, response.getId());
    }

    @Test
    void getOrderById_ThrowsException_WhenNotFound() {
        when(orderRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> orderService.getOrderById(99L));
    }

    @Test
    void updateOrderStatus_UpdatesSuccessfully() {
        when(orderRepository.findById(1L)).thenReturn(Optional.of(order));
        when(orderRepository.save(any(Order.class))).thenReturn(order);

        OrderResponse response = orderService.updateOrderStatus(1L, Order.OrderStatus.SHIPPED);

        assertEquals(Order.OrderStatus.SHIPPED, order.getStatus());
        verify(notificationService).sendOrderStatusChanged(eq(1L), eq(1L), eq("SHIPPED"));
    }

    @Test
    void getAllOrders_ReturnsAllOrders() {
        when(orderRepository.findAll(any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(order)));

        Page<OrderResponse> result = orderService.getAllOrders(PageRequest.of(0, 10));

        assertNotNull(result);
        assertEquals(1, result.getTotalElements());
    }

    private PaymentIntent createMockPaymentIntent(String id, String status) {
        PaymentIntent pi = mock(PaymentIntent.class);
        when(pi.getId()).thenReturn(id);
        when(pi.getStatus()).thenReturn(status);
        return pi;
    }
}
