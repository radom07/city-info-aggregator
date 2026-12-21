package com.adrian.weatherservice;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.wiremock.spring.ConfigureWireMock;
import org.wiremock.spring.EnableWireMock;

@SpringBootTest
@EnableWireMock(@ConfigureWireMock(name = "weather", baseUrlProperties = "weather.api.url"))
class WeatherServiceApplicationTests {

    @Test
    void contextLoads() {
    }

}
