
package com.sniper.notification.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.Map;

@Service
public class TelegramNotificationService {

    private static final Logger logger =
            LoggerFactory.getLogger(TelegramNotificationService.class);

    private final String botToken;
    private final RestTemplate restTemplate;

    public TelegramNotificationService(
            @Value("${telegram.bot.token}") String botToken,
            RestTemplate restTemplate) {
        this.botToken = botToken;
        this.restTemplate = restTemplate;
    }

    public void sendNotification(String chatId, String message) {

        if (chatId == null || chatId.isBlank()) {
            throw new IllegalArgumentException(
                    "Telegram chat ID is required");
        }

        if (message == null || message.isBlank()) {
            throw new IllegalArgumentException(
                    "Telegram message is required");
        }

        String url = "https://api.telegram.org/bot"
                + botToken + "/sendMessage";

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        Map<String, String> requestBody = Map.of(
                "chat_id", chatId,
                "text", message
        );

        HttpEntity<Map<String, String>> request =
                new HttpEntity<>(requestBody, headers);

        try {
            Map<?, ?> response = restTemplate.postForObject(
                    url, request, Map.class);

            if (response == null
                    || !Boolean.TRUE.equals(response.get("ok"))) {
                throw new IllegalStateException(
                        "Telegram API rejected the notification");
            }

            logger.info("Telegram notification sent successfully");

        } catch (Exception e) {
            logger.error("Telegram notification delivery failed", e);

            throw new RuntimeException(
                    "Failed to send Telegram notification", e);
        }
    }
}
