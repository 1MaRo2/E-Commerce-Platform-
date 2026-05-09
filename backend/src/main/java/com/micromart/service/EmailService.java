package com.micromart.service;

import com.micromart.entity.Order;
import com.micromart.entity.User;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;

@Service
@RequiredArgsConstructor
@Slf4j
public class EmailService {

    private final JavaMailSender mailSender;
    private final TemplateEngine templateEngine;

    @Value("${app.email.enabled:false}")
    private boolean emailEnabled;

    @Value("${app.email.from:noreply@micromart.com}")
    private String fromEmail;

    public void sendOrderConfirmation(User user, Order order) {
        if (!emailEnabled) {
            log.info("Email disabled. Would send order confirmation to {} for order #{}", user.getEmail(), order.getId());
            return;
        }

        try {
            Context context = new Context();
            context.setVariable("userName", user.getFirstName() + " " + user.getLastName());
            context.setVariable("orderId", order.getId());
            context.setVariable("orderTotal", String.format("$%.2f", order.getTotal()));
            context.setVariable("orderStatus", order.getStatus());
            context.setVariable("orderDate", order.getCreatedAt().toString());
            context.setVariable("items", order.getItems());

            String html = templateEngine.process("order-confirmation", context);

            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, "UTF-8");
            helper.setFrom(fromEmail);
            helper.setTo(user.getEmail());
            helper.setSubject("Order Confirmation #" + order.getId());
            helper.setText(html, true);

            mailSender.send(message);
            log.info("Order confirmation sent to {}", user.getEmail());
        } catch (MessagingException e) {
            log.error("Failed to send order confirmation email to {}", user.getEmail(), e);
        }
    }

    public void sendShippingNotification(User user, Order order) {
        if (!emailEnabled) {
            log.info("Email disabled. Would send shipping notification to {} for order #{}", user.getEmail(), order.getId());
            return;
        }

        try {
            Context context = new Context();
            context.setVariable("userName", user.getFirstName() + " " + user.getLastName());
            context.setVariable("orderId", order.getId());
            context.setVariable("orderDate", order.getCreatedAt().toString());

            String html = templateEngine.process("shipping-notification", context);

            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, "UTF-8");
            helper.setFrom(fromEmail);
            helper.setTo(user.getEmail());
            helper.setSubject("Your Order #" + order.getId() + " Has Shipped!");
            helper.setText(html, true);

            mailSender.send(message);
            log.info("Shipping notification sent to {}", user.getEmail());
        } catch (MessagingException e) {
            log.error("Failed to send shipping notification email to {}", user.getEmail(), e);
        }
    }

    public void sendWelcomeEmail(User user) {
        if (!emailEnabled) {
            log.info("Email disabled. Would send welcome email to {}", user.getEmail());
            return;
        }

        try {
            Context context = new Context();
            context.setVariable("userName", user.getFirstName() != null ? user.getFirstName() : "there");

            String html = templateEngine.process("welcome-email", context);

            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, "UTF-8");
            helper.setFrom(fromEmail);
            helper.setTo(user.getEmail());
            helper.setSubject("Welcome to MicroMart!");
            helper.setText(html, true);

            mailSender.send(message);
            log.info("Welcome email sent to {}", user.getEmail());
        } catch (MessagingException e) {
            log.error("Failed to send welcome email to {}", user.getEmail(), e);
        }
    }
}
