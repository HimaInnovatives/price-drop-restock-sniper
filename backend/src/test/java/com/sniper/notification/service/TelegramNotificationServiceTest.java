package com.sniper.notification.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpEntity;
import org.springframework.http.ResponseEntity;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.client.RestTemplate;
import org.mockito.ArgumentCaptor;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class TelegramNotificationServiceTest {

    private RestTemplate restTemplate;
    private TelegramNotificationService telegramService;

    private final String botToken = "test-token";
    private final String chatId = "123456789";
    private final String message = "Your product is back in stock.";

    @BeforeEach
    void setUp() {
        restTemplate = mock(RestTemplate.class);
        telegramService = new TelegramNotificationService();

        ReflectionTestUtils.setField(
                telegramService, "botToken", botToken
        );

        ReflectionTestUtils.setField(
                telegramService, "restTemplate", restTemplate
        );
    }

    @Test
    void sendNotificationShouldSendTelegramMessageSuccessfully() {

        String expectedUrl =
                "https://api.telegram.org/bot" + botToken + "/sendMessage";

        when(restTemplate.postForEntity(
                eq(expectedUrl),
                any(HttpEntity.class),
                eq(String.class)
        )).thenReturn(ResponseEntity.ok("{\"ok\":true}"));

        telegramService.sendNotification(chatId, message);

        ArgumentCaptor<HttpEntity> captor =
                ArgumentCaptor.forClass(HttpEntity.class);

        verify(restTemplate).postForEntity(
                eq(expectedUrl),
                captor.capture(),
                eq(String.class)
        );

        Map<?, ?> requestBody =
                (Map<?, ?>) captor.getValue().getBody();

        assertEquals(chatId, requestBody.get("chat_id"));
        assertEquals(message, requestBody.get("text"));
    }

    @Test
    void sendNotificationShouldThrowExceptionWhenTelegramFails() {

        String expectedUrl =
                "https://api.telegram.org/bot" + botToken + "/sendMessage";

        when(restTemplate.postForEntity(
                eq(expectedUrl),
                any(HttpEntity.class),
                eq(String.class)
        )).thenThrow(new RuntimeException("Mock Telegram failure"));

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> telegramService.sendNotification(chatId, message)
        );

        assertEquals(
                "Failed to send Telegram notification",
                exception.getMessage()
        );

        verify(restTemplate).postForEntity(
                eq(expectedUrl),
                any(HttpEntity.class),
                eq(String.class)
        );
    }
}
