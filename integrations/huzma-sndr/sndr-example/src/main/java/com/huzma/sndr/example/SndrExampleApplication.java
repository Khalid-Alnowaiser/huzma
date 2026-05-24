package com.huzma.sndr.example;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Minimal runnable example for the SNDR starter.
 *
 * <p>Once the SNDR client is implemented, this app will expose a {@code POST /send}
 * endpoint that demonstrates sending a transactional email. For now it boots cleanly
 * to validate the ecosystem wiring.
 */
@SpringBootApplication
public class SndrExampleApplication {

    public static void main(String[] args) {
        SpringApplication.run(SndrExampleApplication.class, args);
    }
}
