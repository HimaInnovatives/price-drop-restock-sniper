
package com.sniper.price_poller;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(properties = {
        "mock.store.base-url=http://localhost:8081",
        "backend.api.base-url=http://localhost:8080",
        "backend.api.internal-service-key=test-service-key"
})
class PricePollerApplicationTests {

    @Test
    void contextLoads() {
    }

}
