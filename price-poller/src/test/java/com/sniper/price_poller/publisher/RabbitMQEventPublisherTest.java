
package com.sniper.price_poller.publisher;

import com.sniper.price_poller.event.PriceDropEvent;
import com.sniper.price_poller.event.RestockEvent;
import org.junit.jupiter.api.Test;
import org.springframework.amqp.rabbit.core.RabbitTemplate;

import static org.mockito.Mockito.*;

class RabbitMQEventPublisherTest {

    @Test
    void shouldPublishPriceDropEvent() {

        RabbitTemplate rabbitTemplate = mock(RabbitTemplate.class);

        RabbitMQEventPublisher publisher =
                new RabbitMQEventPublisher(rabbitTemplate);

        PriceDropEvent event = new PriceDropEvent(
                1L,
                "Wireless Headphones",
                1000.00,
                800.00
        );

        publisher.publishPriceDrop(event);

        verify(rabbitTemplate).convertAndSend(
                "price.events",
                "price.drop",
                event
        );
    }

    @Test
    void shouldPublishRestockEvent() {

        RabbitTemplate rabbitTemplate = mock(RabbitTemplate.class);

        RabbitMQEventPublisher publisher =
                new RabbitMQEventPublisher(rabbitTemplate);

        RestockEvent event = new RestockEvent(
                1L,
                "Wireless Headphones"
        );

        publisher.publishRestock(event);

        verify(rabbitTemplate).convertAndSend(
                "price.events",
                "product.restocked",
                event
        );
    }
}
