package com.adrian.gatewayservice;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.wiremock.spring.ConfigureWireMock;
import org.wiremock.spring.EnableWireMock;

@SpringBootTest
@EnableWireMock({
        @ConfigureWireMock(name = "city", baseUrlProperties = "city.service.url", filesUnderClasspath = "wiremock/city"),
        @ConfigureWireMock(name = "weather", baseUrlProperties = "weather.service.url", filesUnderClasspath = "wiremock/weather"),
        @ConfigureWireMock(name = "info", baseUrlProperties = "info.service.url", filesUnderClasspath = "wiremock/info")
})
class GatewayServiceApplicationTests {

    @Test
    void contextLoads() {
    }

}
