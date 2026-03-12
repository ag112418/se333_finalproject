package com.se333.library;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;

@SpringBootTest
class LibraryApplicationTest {

    @Test
    void contextLoads() {
        // Verifies the Spring context starts successfully
    }

    @Test
    void mainRunsInNonWebMode() {
        assertDoesNotThrow(() -> LibraryApplication.main(new String[]{
                "--spring.main.web-application-type=none",
                "--spring.main.banner-mode=off"
        }));
    }
}
