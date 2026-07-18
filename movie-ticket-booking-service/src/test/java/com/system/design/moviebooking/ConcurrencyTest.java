package com.system.design.moviebooking;

import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
@Disabled("Requires a running PostgreSQL instance on host.docker.internal to pass")
class ConcurrencyTest {

    @Test
    void contextLoads() {
    }
}
