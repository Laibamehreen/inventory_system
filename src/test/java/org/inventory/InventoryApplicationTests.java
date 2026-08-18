package org.inventory;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;

@SpringBootTest

@ActiveProfiles("test")
@TestPropertySource(properties = {
        "app.jwt.expiration-ms=86400000",
        "app.jwt.secret=404E635266556A586E3272357538782F413F4428472B4B6250645367566B5970"
})
class InventoryApplicationTests {

    @Test
    void contextLoads() {
    }

}