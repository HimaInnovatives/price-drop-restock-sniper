
package com.sniper.notification.config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestTemplate;

@Configuration
public class RabbitMQConfig {

    public static final String EXCHANGE = "price.events";

    public static final String PRICE_DROP_QUEUE =
            "notification.price-drop.queue";

    public static final String RESTOCK_QUEUE =
            "notification.restock.queue";

    @Bean
    public RestTemplate restTemplate() {
        return new RestTemplate();
    }

    @Bean
    public DirectExchange priceExchange() {
        return new DirectExchange(EXCHANGE, true, false);
    }

    @Bean
    public Queue priceDropQueue() {
        return new Queue(PRICE_DROP_QUEUE, true);
    }

    @Bean
    public Queue restockQueue() {
        return new Queue(RESTOCK_QUEUE, true);
    }

    @Bean
    public Binding priceDropBinding() {
        return BindingBuilder.bind(priceDropQueue())
                .to(priceExchange())
                .with("price.drop");
    }

    @Bean
    public Binding restockBinding() {
        return BindingBuilder.bind(restockQueue())
                .to(priceExchange())
                .with("product.restocked");
    }
}
