
package com.sniper.price_poller;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class PricePollerApplication {

    public static void main(String[] args) {
        SpringApplication.run(PricePollerApplication.class, args);
    }
}
