package com.sniper.notification.provider;

import com.sniper.notification.model.Subscriber;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class MockSubscriberProvider {

    public List<Subscriber> getSubscribers(Long productId) {

        return List.of(
                new Subscriber(
                        1L,
                        "user1@example.com",
                        "123456789",
                        500.0,
                        1000.0,
                        true,
                        true,
                        true,
                        true
                ),
                new Subscriber(
                        2L,
                        "user2@example.com",
                        null,
                        300.0,
                        800.0,
                        true,
                        false,
                        true,
                        false
                ),
                new Subscriber(
                        3L,
                        null,
                        "987654321",
                        200.0,
                        600.0,
                        false,
                        true,
                        false,
                        true
                )
        );
    }
}

