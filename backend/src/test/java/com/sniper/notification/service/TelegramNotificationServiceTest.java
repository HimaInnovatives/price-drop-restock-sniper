package com.sniper.notification.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpEntity;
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

        telegramService = new TelegramNotificationService(
                botToken,
                restTemplate
        );
    }

    @Test
    void sendNotificationShouldSendTelegramMessageSuccessfully() {

        String expectedUrl =
                "https://api.telegram.org/bot" + botToken + "/sendMessage";

        when(restTemplate.postForObject(
                eq(expectedUrl),
                any(HttpEntity.class),
                eq(Map.class)
        )).thenReturn(Map.of("ok", true));

        telegramService.sendNotification(chatId, message);

        ArgumentCaptor<HttpEntity> captor =
                ArgumentCaptor.forClass(HttpEntity.class);

        verify(restTemplate).postForObject(
                eq(expectedUrl),
                captor.capture(),
                eq(Map.class)
        );

        Map<?, ?> requestBody =
                (Map<?, ?>) captor.getValue().getBody();

        assertEquals(chatId, requestBody.get("chat_id"));
        assertEquals(message, requestBody.get("text"));
    }

    @Test
    void sendNotificationShouldThrowExceptionWhenTelegramRequestFails() {

        String expectedUrl =
                "https://api.telegram.org/bot" + botToken + "/sendMessage";

        when(restTemplate.postForObject(
                eq(expectedUrl),
                any(HttpEntity.class),
                eq(Map.class)
        )).thenThrow(new RuntimeException("Mock Telegram failure"));

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> telegramService.sendNotification(chatId, message)
        );

        assertEquals(
                "Failed to send Telegram notification",
                exception.getMessage()
        );
    }

    @Test
    void sendNotificationShouldThrowExceptionWhenTelegramRejectsMessage() {

        String expectedUrl =
                "https://api.telegram.org/bot" + botToken + "/sendMessage";

        when(restTemplate.postForObject(
                eq(expectedUrl),
                any(HttpEntity.class),
                eq(Map.class)
        )).thenReturn(Map.of("ok", false));

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> telegramService.sendNotification(chatId, message)
        );

        assertEquals(
                "Failed to send Telegram notification",
                exception.getMessage()
        );
    }

    @Test
    void sendNotificationShouldRejectBlankChatId() {

        assertThrows(
                IllegalArgumentException.class,
                () -> telegramService.sendNotification(" ", message)
        );

        verifyNoInteractions(restTemplate);
    }

    @Test
    void sendNotificationShouldRejectBlankMessage() {

        assertThrows(
                IllegalArgumentException.class,
                () -> telegramService.sendNotification(chatId, " ")
        );

        verifyNoInteractions(restTemplate);
    }
}
