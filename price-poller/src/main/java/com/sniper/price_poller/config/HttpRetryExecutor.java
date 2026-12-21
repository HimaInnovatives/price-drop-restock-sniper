
package com.sniper.price_poller.config;

import java.time.Duration;
import java.util.function.Supplier;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClientException;

@Component
public class HttpRetryExecutor {

    private static final Logger logger =
            LoggerFactory.getLogger(HttpRetryExecutor.class);

    private final int maxAttempts;
    private final Duration retryDelay;

    public HttpRetryExecutor(
            @Value("${http.client.retry.max-attempts:3}")
            int maxAttempts,

            @Value("${http.client.retry.delay:1s}")
            Duration retryDelay) {

        this.maxAttempts = Math.max(1, maxAttempts);
        this.retryDelay = retryDelay;
    }

    public <T> T execute(
            String operation,
            Supplier<T> request) {

        for (int attempt = 1; attempt <= maxAttempts; attempt++) {

            try {
                return request.get();

            } catch (RestClientException exception) {

                boolean retryable =
                        exception instanceof ResourceAccessException
                        || exception instanceof HttpServerErrorException;

                if (!retryable || attempt == maxAttempts) {
                    logger.error(
                            "{} failed on attempt {} of {}.",
                            operation,
                            attempt,
                            maxAttempts
                    );

                    throw exception;
                }

                logger.warn(
                        "{} failed on attempt {} of {}. Retrying after {}.",
                        operation,
                        attempt,
                        maxAttempts,
                        retryDelay
                );

                try {
                    Thread.sleep(retryDelay.toMillis());

                } catch (InterruptedException interruptedException) {
                    Thread.currentThread().interrupt();

                    throw new IllegalStateException(
                            "Retry interrupted while performing: " + operation,
                            interruptedException
                    );
                }
            }
        }

        throw new IllegalStateException(
                "Unexpected retry execution failure: " + operation
        );
    }
}
