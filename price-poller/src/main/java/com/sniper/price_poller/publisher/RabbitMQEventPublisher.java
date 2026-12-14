
package com.sniper.price_poller.publisher;

import com.sniper.price_poller.event.PriceDropEvent;
import com.sniper.price_poller.event.RestockEvent;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

@Component
public class RabbitMQEventPublisher {

    private static final String EXCHANGE_NAME = "price.events";

    private static final String PRICE_DROP_ROUTING_KEY = "price.drop";

    private static final String RESTOCK_ROUTING_KEY = "product.restocked";

    private final RabbitTemplate rabbitTemplate;

    public RabbitMQEventPublisher(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    public void publishPriceDrop(PriceDropEvent event) {

        rabbitTemplate.convertAndSend(
                EXCHANGE_NAME,
                PRICE_DROP_ROUTING_KEY,
                event
        );
    }

    public void publishRestock(RestockEvent event) {

        rabbitTemplate.convertAndSend(
                EXCHANGE_NAME,
                RESTOCK_ROUTING_KEY,
                event
        );
    }
}
