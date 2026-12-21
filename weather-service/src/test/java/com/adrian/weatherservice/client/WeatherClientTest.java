package com.adrian.weatherservice.client;

import com.adrian.weatherservice.exception.WeatherUnavailableException;
import com.github.tomakehurst.wiremock.WireMockServer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpStatus;
import org.wiremock.spring.ConfigureWireMock;
import org.wiremock.spring.EnableWireMock;
import org.wiremock.spring.InjectWireMock;

import static com.github.tomakehurst.wiremock.client.WireMock.*;
import static com.github.tomakehurst.wiremock.stubbing.Scenario.STARTED;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.NONE)
@EnableWireMock(@ConfigureWireMock(
        name = "weather",
        baseUrlProperties = "weather.api.url",
        filesUnderClasspath = "wiremock/weather"))
class WeatherClientTest {

    private static final String KEY = "test-api-key";
    private static final String COORDINATES = "50.06,19.94";
    private static final int DAYS = 2;
    private static final String PATH = "/forecast.json";
    private static final String FILE = "forecast/krakow.json";

    @InjectWireMock("weather")
    WireMockServer wireMock;

    @Autowired
    WeatherClient weatherClient;

    @BeforeEach
    void reset() {
        wireMock.resetAll();
    }

    @Test
    void getForecast_DataCorrect_ReturnWeatherResponse() {
        // given
        wireMock.stubFor(get(urlPathEqualTo(PATH))
                .withQueryParam("key", equalTo(KEY))
                .withQueryParam("q", equalTo(COORDINATES))
                .willReturn(aResponse()
                        .withStatus(200)
                        .withHeader("Content-Type", "application/json")
                        .withBodyFile(FILE)));
        // when
        WeatherResponse response = weatherClient.getForecast(KEY, COORDINATES, DAYS);
        // then
        assertAll(
                () -> assertEquals(2.0, response.current().tempC()),
                () -> assertEquals(35.6, response.current().tempF()),
                () -> assertEquals("Cloudy", response.current().condition().text()),
                () -> assertEquals(3, response.forecast().forecastDays().getFirst().hour().size())
        );
        wireMock.verify(1, getRequestedFor(urlPathEqualTo(PATH)));
    }

    @Test
    void getForecast_ServiceUnavailableThenSuccess_ReturnWeatherResponse() {
        // given
        wireMock.stubFor(get(urlPathEqualTo(PATH)).inScenario("retry")
                .whenScenarioStateIs(STARTED)
                .willReturn(aResponse().withStatus(503))
                .willSetStateTo("second-attempt"));
        wireMock.stubFor(get(urlPathEqualTo(PATH)).inScenario("retry")
                .whenScenarioStateIs("second-attempt")
                .willReturn(aResponse().withStatus(429))
                .willSetStateTo("third-attempt"));
        wireMock.stubFor(get(urlPathEqualTo(PATH)).inScenario("retry")
                .whenScenarioStateIs("third-attempt")
                .willReturn(aResponse()
                        .withStatus(200)
                        .withHeader("Content-Type", "application/json")
                        .withBodyFile(FILE)));
        // when
        WeatherResponse response = weatherClient.getForecast(KEY, COORDINATES, DAYS);
        // then
        assertEquals("Cloudy", response.current().condition().text());
        wireMock.verify(3, getRequestedFor(urlPathEqualTo(PATH)));
    }

    @Test
    void getForecast_ServiceUnavailableAllAttempts_FallbackThrowsWeatherUnavailableException() {
        // given
        wireMock.stubFor(get(urlPathEqualTo(PATH))
                .willReturn(aResponse().withStatus(503)));
        // when
        WeatherUnavailableException e = assertThrows(
                WeatherUnavailableException.class, () -> weatherClient.getForecast(KEY, COORDINATES, DAYS)
        );
        // then
        assertAll(
                () -> assertEquals(HttpStatus.SERVICE_UNAVAILABLE, e.getStatus()),
                () -> assertEquals("Weather service is temporarily unavailable", e.getMessage())
        );
        wireMock.verify(3, getRequestedFor(urlPathEqualTo(PATH)));
    }

    @Test
    void getForecast_Unauthorized_NoRetryAndFallbackThrowsWeatherUnavailableException() {
        // given
        wireMock.stubFor(get(urlPathEqualTo(PATH))
                .willReturn(aResponse().withStatus(401)));
        // when
        WeatherUnavailableException e = assertThrows(
                WeatherUnavailableException.class, () -> weatherClient.getForecast(KEY, COORDINATES, DAYS)
        );
        // then
        assertEquals(HttpStatus.SERVICE_UNAVAILABLE, e.getStatus());
        wireMock.verify(1, getRequestedFor(urlPathEqualTo(PATH)));
    }
}
