package com.adrian.infoservice;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.wiremock.spring.ConfigureWireMock;
import org.wiremock.spring.EnableWireMock;

@SpringBootTest
@EnableWireMock({
        @ConfigureWireMock(
                name = "frankfurter",
                baseUrlProperties = "frankfurter.api.url",
                filesUnderClasspath = "wiremock/frankfurter"),
        @ConfigureWireMock(
                name = "wikipedia",
                baseUrlProperties = "wikipedia.api.url",
                filesUnderClasspath = "wiremock/wikipedia")
})
class InfoServiceApplicationTests {

    @Test
    void contextLoads() {
    }

}
