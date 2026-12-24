package com.openmarket.shared.infrastructure;

import java.time.Clock;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Provides the clock used for every timestamp. Services receive it by injection instead of calling
 * {@code Instant.now()}, so a fixed clock can be substituted when we write tests, and the simulated
 * business day can be controlled later. Always UTC.
 */
@Configuration
public class ClockConfig {

    @Bean
    public Clock clock() {
        return Clock.systemUTC();
    }
}
