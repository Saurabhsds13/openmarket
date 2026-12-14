package com.openmarket;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Entry point of the OpenMarket modular monolith.
 *
 * <p>Simulation only: this application never connects to a real exchange and never handles real money.
 */
@SpringBootApplication
public class OpenMarketApplication {

    public static void main(String[] args) {
        SpringApplication.run(OpenMarketApplication.class, args);
    }
}
