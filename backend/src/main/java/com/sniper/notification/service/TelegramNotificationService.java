
package com.sniper.notification.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;

import java.util.Map;

@Service
public class TelegramNotificationService {

    @Value("${telegram.bot.token}")
    private String botToken;

    private final RestTemplate restTemplate = new RestTemplate();

    public void sendNotification(String chatId, String message) {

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
            ResponseEntity<String> response =
                    restTemplate.postForEntity(
                            url, request, String.class
                    );

            System.out.println(
                    "Telegram notification sent successfully to: " + chatId
            );

        } catch (Exception e) {
            System.err.println(
                    "Telegram notification failed: " + e.getMessage()
            );

            throw new RuntimeException(
                    "Failed to send Telegram notification", e
            );
        }
    }
}
