package com.example.hireflow;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest
@ActiveProfiles("dev")
class HireflowApplicationTests {

    @Test
    void contextLoads() {
        // Verifies the entire Spring context starts without errors.
        // All beans (Security, JPA, Cache, Flyway) must wire together correctly.
    }
}
