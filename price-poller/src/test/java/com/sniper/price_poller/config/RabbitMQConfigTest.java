
package com.sniper.price_poller.config;

import com.sniper.price_poller.event.PriceDropEvent;
import org.junit.jupiter.api.Test;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessageProperties;
import org.springframework.amqp.support.converter.JacksonJsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;

import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.*;
import com.sniper.price_poller.event.RestockEvent;

class RabbitMQConfigTest {

    @Test
    void shouldConvertPriceDropEventToJson() {

        MessageConverter converter =
                new JacksonJsonMessageConverter();

        PriceDropEvent event = new PriceDropEvent(
                1L,
                "Wireless Headphones",
                1000.00,
                800.00
        );

        Message message = converter.toMessage(
                event,
                new MessageProperties()
        );

        String json = new String(
                message.getBody(),
                StandardCharsets.UTF_8
        );

        assertTrue(json.contains("\"eventType\":\"PRICE_DROP\""));
        assertTrue(json.contains("\"productId\":1"));
        assertTrue(json.contains("\"productName\":\"Wireless Headphones\""));
        assertTrue(json.contains("\"previousPrice\":1000.0"));
        assertTrue(json.contains("\"currentPrice\":800.0"));
        assertTrue(json.contains("\"currency\":\"INR\""));
        assertTrue(json.contains("\"eventId\""));
        assertTrue(json.contains("\"eventTimestamp\""));
    }
@Test
void shouldConvertRestockEventToJson() {

    MessageConverter converter =
            new JacksonJsonMessageConverter();

    RestockEvent event = new RestockEvent(
            1L,
            "Wireless Headphones"
    );

    Message message = converter.toMessage(
            event,
            new MessageProperties()
    );

    String json = new String(
            message.getBody(),
            StandardCharsets.UTF_8
    );

    assertTrue(json.contains("\"eventType\":\"RESTOCK\""));
    assertTrue(json.contains("\"productId\":1"));
    assertTrue(json.contains("\"productName\":\"Wireless Headphones\""));
    assertTrue(json.contains("\"previousInStock\":false"));
    assertTrue(json.contains("\"currentInStock\":true"));
    assertTrue(json.contains("\"eventId\""));
    assertTrue(json.contains("\"eventTimestamp\""));
}
}
