package com.micromart.config;

import com.micromart.entity.*;
import com.micromart.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;
    private final PasswordEncoder passwordEncoder;
    private final SellerRepository sellerRepository;
    private final CurrencyRateRepository currencyRateRepository;
    private final CouponRepository couponRepository;

    @Override
    public void run(String... args) {
        if (userRepository.count() > 0) {
            return;
        }

        User admin = User.builder()
                .email("admin@micromart.com")
                .password(passwordEncoder.encode("admin123"))
                .firstName("Admin")
                .lastName("User")
                .role(User.Role.ADMIN)
                .build();
        userRepository.save(admin);

        User user = User.builder()
                .email("user@micromart.com")
                .password(passwordEncoder.encode("user123"))
                .firstName("John")
                .lastName("Doe")
                .role(User.Role.USER)
                .walletBalance(25.0)
                .build();
        userRepository.save(user);

        User sellerUser = User.builder()
                .email("seller@micromart.com")
                .password(passwordEncoder.encode("seller123"))
                .firstName("Jane")
                .lastName("Smith")
                .role(User.Role.USER)
                .build();
        userRepository.save(sellerUser);

        Seller verifiedSeller = Seller.builder()
                .user(sellerUser)
                .storeName("TechHub")
                .description("Premium tech accessories and digital goods")
                .verified(true)
                .totalSales(1500.0)
                .build();
        sellerRepository.save(verifiedSeller);

        Category digitalGoods = categoryRepository.save(Category.builder()
                .name("Digital Goods").slug("digital-goods").description("E-books, articles, templates").build());
        Category accessories = categoryRepository.save(Category.builder()
                .name("Accessories").slug("accessories").description("Physical accessories").build());
        Category premium = categoryRepository.save(Category.builder()
                .name("Premium Features").slug("premium-features").description("Unlock premium features").build());

        productRepository.saveAll(List.of(
                Product.builder().name("E-Book: Spring Boot Mastery").description("Complete guide to building REST APIs with Spring Boot 3").price(4.99).stock(999).category(digitalGoods).seller(verifiedSeller).isDigital(true).images(List.of("https://placehold.co/400x400/0ea5e9/ffffff?text=E-Book")).build(),
                Product.builder().name("Design Template Pack").description("50+ premium UI templates for modern web apps").price(2.99).stock(999).category(digitalGoods).seller(verifiedSeller).isDigital(true).images(List.of("https://placehold.co/400x400/8b5cf6/ffffff?text=Templates")).build(),
                Product.builder().name("Sticker Pack - Dev Edition").description("Set of 10 developer-themed vinyl stickers").price(0.99).stock(500).category(accessories).isDigital(false).images(List.of("https://placehold.co/400x400/10b981/ffffff?text=Stickers")).build(),
                Product.builder().name("Premium Theme Unlock").description("Unlock dark mode, custom fonts, and advanced layouts").price(1.99).stock(999).category(premium).seller(verifiedSeller).isDigital(true).images(List.of("https://placehold.co/400x400/f59e0b/ffffff?text=Theme")).build(),
                Product.builder().name("Coffee Mug - Code & Coffee").description("Ceramic mug with developer humor. 11oz capacity.").price(3.49).stock(100).category(accessories).isDigital(false).images(List.of("https://placehold.co/400x400/ef4444/ffffff?text=Mug")).build(),
                Product.builder().name("API Article: Microservices").description("In-depth article on building microservice architectures").price(0.50).stock(999).category(digitalGoods).seller(verifiedSeller).isDigital(true).images(List.of("https://placehold.co/400x400/6366f1/ffffff?text=Article")).build(),
                Product.builder().name("Premium Analytics Access").description("30-day access to advanced analytics dashboard").price(2.99).stock(999).category(premium).seller(verifiedSeller).isDigital(true).images(List.of("https://placehold.co/400x400/ec4899/ffffff?text=Analytics")).build(),
                Product.builder().name("T-Shirt - MicroMart").description("Cotton t-shirt with MicroMart logo. Available in M, L, XL.").price(4.99).stock(50).category(accessories).isDigital(false).images(List.of("https://placehold.co/400x400/14b8a6/ffffff?text=T-Shirt")).build(),
                Product.builder().name("Wireless Earbuds").description("Bluetooth 5.3 earbuds with 24hr battery life").price(12.99).stock(200).category(accessories).seller(verifiedSeller).isDigital(false).images(List.of("https://placehold.co/400x400/3b82f6/ffffff?text=Earbuds")).build(),
                Product.builder().name("Notion Life OS Template").description("Complete Notion template for productivity and life management").price(3.99).stock(999).category(digitalGoods).seller(verifiedSeller).isDigital(true).images(List.of("https://placehold.co/400x400/a855f7/ffffff?text=Notion")).build(),
                Product.builder().name("Icon Pack - 500+ Icons").description("Beautiful SVG icons for web and mobile apps").price(1.49).stock(999).category(digitalGoods).seller(verifiedSeller).isDigital(true).images(List.of("https://placehold.co/400x400/f97316/ffffff?text=Icons")).build(),
                Product.builder().name("Laptop Stand").description("Ergonomic aluminum laptop stand with cable management").price(7.99).stock(150).category(accessories).seller(verifiedSeller).isDigital(false).images(List.of("https://placehold.co/400x400/64748b/ffffff?text=Stand")).build()
        ));

        currencyRateRepository.saveAll(List.of(
                CurrencyRate.builder().currencyCode("USD").currencyName("US Dollar").currencySymbol("$").rateToUsd(BigDecimal.ONE).lastUpdated(LocalDateTime.now()).build(),
                CurrencyRate.builder().currencyCode("EUR").currencyName("Euro").currencySymbol("€").rateToUsd(new BigDecimal("0.92")).lastUpdated(LocalDateTime.now()).build(),
                CurrencyRate.builder().currencyCode("GBP").currencyName("British Pound").currencySymbol("£").rateToUsd(new BigDecimal("0.79")).lastUpdated(LocalDateTime.now()).build(),
                CurrencyRate.builder().currencyCode("JPY").currencyName("Japanese Yen").currencySymbol("¥").rateToUsd(new BigDecimal("149.50")).lastUpdated(LocalDateTime.now()).build(),
                CurrencyRate.builder().currencyCode("INR").currencyName("Indian Rupee").currencySymbol("₹").rateToUsd(new BigDecimal("83.12")).lastUpdated(LocalDateTime.now()).build(),
                CurrencyRate.builder().currencyCode("AUD").currencyName("Australian Dollar").currencySymbol("A$").rateToUsd(new BigDecimal("1.53")).lastUpdated(LocalDateTime.now()).build()
        ));

        if (!couponRepository.existsByCode("WELCOME10")) {
            couponRepository.saveAll(List.of(
                    Coupon.builder().code("WELCOME10").discountValue(10.0).discountType(Coupon.DiscountType.PERCENTAGE).minimumOrderAmount(5.0).maximumDiscount(10.0).usageLimit(1000).validFrom(LocalDateTime.now()).validUntil(LocalDateTime.now().plusDays(30)).build(),
                    Coupon.builder().code("SAVE5").discountValue(5.0).discountType(Coupon.DiscountType.FIXED).minimumOrderAmount(10.0).usageLimit(500).validFrom(LocalDateTime.now()).validUntil(LocalDateTime.now().plusDays(60)).build(),
                    Coupon.builder().code("MICRO25").discountValue(25.0).discountType(Coupon.DiscountType.PERCENTAGE).minimumOrderAmount(20.0).maximumDiscount(20.0).usageLimit(200).validFrom(LocalDateTime.now()).validUntil(LocalDateTime.now().plusDays(14)).build(),
                    Coupon.builder().code("FREESHIP").discountValue(100.0).discountType(Coupon.DiscountType.PERCENTAGE).minimumOrderAmount(0.0).maximumDiscount(5.0).usageLimit(1000).build()
            ));
        }
    }
}
