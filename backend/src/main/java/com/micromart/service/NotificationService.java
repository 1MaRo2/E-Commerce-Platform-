package com.micromart.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class NotificationService {

    private final SimpMessagingTemplate messagingTemplate;

    public void sendOrderUpdate(Long userId, String message, String status) {
        Map<String, Object> payload = Map.of(
                "type", "ORDER_UPDATE",
                "message", message,
                "status", status,
                "timestamp", System.currentTimeMillis()
        );

        messagingTemplate.convertAndSendToUser(
                userId.toString(),
                "/queue/notifications",
                payload
        );
        log.info("Sent order update to user {}: {}", userId, message);
    }

    public void sendOrderCreated(Long userId, Long orderId) {
        sendOrderUpdate(userId, "Order #" + orderId + " has been created", "CREATED");
    }

    public void sendOrderStatusChanged(Long userId, Long orderId, String status) {
        sendOrderUpdate(userId, "Order #" + orderId + " is now " + status, status);
    }
}
