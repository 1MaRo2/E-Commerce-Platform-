package com.micromart.service;

import com.micromart.dto.request.CheckoutRequest;
import com.micromart.dto.response.OrderResponse;
import com.micromart.entity.*;
import com.micromart.exception.BadRequestException;
import com.micromart.exception.ResourceNotFoundException;
import com.micromart.repository.*;
import com.stripe.exception.StripeException;
import com.stripe.model.PaymentIntent;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final CartRepository cartRepository;
    private final CartItemRepository cartItemRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;
    private final StripeService stripeService;
    private final TransactionRepository transactionRepository;
    private final CouponService couponService;
    private final EmailService emailService;
    private final NotificationService notificationService;

    @Transactional
    public OrderResponse checkout(Long userId, CheckoutRequest request) throws StripeException {
        Cart cart = cartRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Cart not found"));

        if (cart.getItems().isEmpty()) {
            throw new BadRequestException("Cart is empty");
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        double subtotal = cart.getTotal();
        double discountAmount = 0;
        double total = subtotal;

        if (request.getCouponCode() != null && !request.getCouponCode().isBlank()) {
            var couponResult = couponService.validateAndApply(request.getCouponCode(), subtotal);
            discountAmount = couponResult.getDiscountAmount();
            total = couponResult.getNewTotal();
            couponService.applyCoupon(request.getCouponCode());
        }

        double walletAmount = 0;
        double remainingAmount = total;

        if (request.isUseWalletBalance() && user.getWalletBalance() > 0) {
            walletAmount = Math.min(user.getWalletBalance(), total);
            remainingAmount = total - walletAmount;

            user.setWalletBalance(user.getWalletBalance() - walletAmount);
            userRepository.save(user);

            recordWalletDebit(user, walletAmount, "Wallet used for order");
        }

        Order order = Order.builder()
                .user(user)
                .total(total)
                .status(Order.OrderStatus.PENDING)
                .orderType(determineOrderType(cart))
                .items(new ArrayList<>())
                .build();

        for (CartItem cartItem : cart.getItems()) {
            Product product = cartItem.getProduct();

            if (product.getStock() < cartItem.getQuantity()) {
                throw new BadRequestException("Insufficient stock for product: " + product.getName());
            }

            OrderItem orderItem = OrderItem.builder()
                    .order(order)
                    .product(product)
                    .quantity(cartItem.getQuantity())
                    .price(product.getPrice())
                    .build();

            order.getItems().add(orderItem);
            product.setStock(product.getStock() - cartItem.getQuantity());
            productRepository.save(product);
        }

        if (remainingAmount > 0) {
            PaymentIntent paymentIntent = stripeService.createPaymentIntentWithMethod(
                    remainingAmount,
                    "usd",
                    request.getPaymentMethodId(),
                    "MicroMart Order - User: " + userId
            );

            order.setStripePaymentIntentId(paymentIntent.getId());

            if (!"succeeded".equals(paymentIntent.getStatus())) {
                throw new BadRequestException("Payment failed: " + paymentIntent.getStatus());
            }
            
            order.setStatus(Order.OrderStatus.PROCESSING);
        } else {
            order.setStatus(Order.OrderStatus.PROCESSING);
        }

        if (walletAmount > 0) {
            order.setStatus(Order.OrderStatus.PROCESSING);
        }

        orderRepository.save(order);

        emailService.sendOrderConfirmation(user, order);
        notificationService.sendOrderCreated(user.getId(), order.getId());

        cartItemRepository.deleteAll(cart.getItems());
        cart.getItems().clear();
        cartRepository.save(cart);

        return toResponse(order);
    }

    @Transactional(readOnly = true)
    public Page<OrderResponse> getUserOrders(Long userId, Pageable pageable) {
        return orderRepository.findByUserIdOrderByCreatedAtDesc(userId, pageable)
                .map(this::toResponse);
    }

    @Transactional(readOnly = true)
    public OrderResponse getOrderById(Long id) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found"));
        return toResponse(order);
    }

    @Transactional(readOnly = true)
    public Page<OrderResponse> getAllOrders(Pageable pageable) {
        return orderRepository.findAll(pageable).map(this::toResponse);
    }

    @Transactional
    public OrderResponse updateOrderStatus(Long orderId, Order.OrderStatus status) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found"));
        order.setStatus(status);
        order.setUpdatedAt(LocalDateTime.now());
        orderRepository.save(order);

        notificationService.sendOrderStatusChanged(order.getUser().getId(), orderId, status.name());

        if (status == Order.OrderStatus.SHIPPED) {
            emailService.sendShippingNotification(order.getUser(), order);
        }

        return toResponse(order);
    }

    private Order.OrderType determineOrderType(Cart cart) {
        boolean hasDigital = false;
        boolean hasPhysical = false;

        for (CartItem item : cart.getItems()) {
            if (item.getProduct().isDigital()) {
                hasDigital = true;
            } else {
                hasPhysical = true;
            }
        }

        if (hasDigital && hasPhysical) return Order.OrderType.MIXED;
        if (hasDigital) return Order.OrderType.DIGITAL;
        return Order.OrderType.PHYSICAL;
    }

    private void recordWalletDebit(User user, Double amount, String description) {
        Transaction transaction = Transaction.builder()
                .user(user)
                .type(Transaction.TransactionType.DEBIT)
                .amount(amount)
                .description(description)
                .build();
        transactionRepository.save(transaction);
    }

    public OrderResponse toResponse(Order order) {
        List<com.micromart.dto.response.OrderItemResponse> itemResponses = order.getItems().stream()
                .map(item -> com.micromart.dto.response.OrderItemResponse.builder()
                        .id(item.getId())
                        .product(com.micromart.dto.response.ProductResponse.builder()
                                .id(item.getProduct().getId())
                                .name(item.getProduct().getName())
                                .price(item.getProduct().getPrice())
                                .images(item.getProduct().getImages())
                                .build())
                        .quantity(item.getQuantity())
                        .price(item.getPrice())
                        .build())
                .toList();

        return OrderResponse.builder()
                .id(order.getId())
                .total(order.getTotal())
                .status(order.getStatus())
                .orderType(order.getOrderType())
                .items(itemResponses)
                .createdAt(order.getCreatedAt())
                .updatedAt(order.getUpdatedAt())
                .build();
    }
}
