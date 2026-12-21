package com.adrian.cityservice.client;

import com.adrian.cityservice.exception.CityNotFoundException;
import com.adrian.cityservice.exception.GeocodingUnavailableException;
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
        name = "geocoding",
        baseUrlProperties = "geocoding.api.url",
        filesUnderClasspath = "wiremock/geocoding"))
class GeocodingClientTest {

    private static final String QUERY = "Krakow";
    private static final String LANGUAGE = "pl";
    private static final String PATH = "/v1/search";
    private static final String FILE = "search/krakow.json";
    private static final String NAME = "Kraków";
    private static final String COUNTRY = "PL";
    private static final double LAT = 50.06143;
    private static final double LON = 19.93658;

    @InjectWireMock("geocoding")
    WireMockServer wireMock;

    @Autowired
    GeocodingClient geocodingClient;

    @BeforeEach
    void reset() {
        wireMock.resetAll();
    }

    @Test
    void search_DataCorrect_ReturnGeocodingResponse() {
        // given
        wireMock.stubFor(get(urlPathEqualTo(PATH))
                .withQueryParam("name", equalTo(QUERY))
                .willReturn(aResponse()
                        .withStatus(200)
                        .withHeader("Content-Type", "application/json")
                        .withBodyFile(FILE)));
        // when
        GeocodingResponse response = geocodingClient.search(QUERY, LANGUAGE, 1);
        // then
        GeocodingResponse.GeocodingResult result = response.results().getFirst();
        assertAll(
                () -> assertEquals(1, response.results().size()),
                () -> assertEquals(NAME, result.name()),
                () -> assertEquals(COUNTRY, result.country()),
                () -> assertEquals(LAT, result.lat()),
                () -> assertEquals(LON, result.lon())
        );
        wireMock.verify(1, getRequestedFor(urlPathEqualTo(PATH)));
    }

    @Test
    void search_BadRequest_FallbackRethrowsCityNotFoundException() {
        // given
        wireMock.stubFor(get(urlPathEqualTo(PATH))
                .willReturn(aResponse().withStatus(400)));
        // when
        CityNotFoundException e = assertThrows(
                CityNotFoundException.class, () -> geocodingClient.search(QUERY, LANGUAGE, 1)
        );
        // then
        assertAll(
                () -> assertEquals(HttpStatus.NOT_FOUND, e.getStatus()),
                () -> assertEquals("City not found", e.getMessage())
        );
        wireMock.verify(1, getRequestedFor(urlPathEqualTo(PATH)));
    }

    @Test
    void search_ServiceUnavailableThenSuccess_ReturnGeocodingResponse() {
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
        GeocodingResponse response = geocodingClient.search(QUERY, LANGUAGE, 1);
        // then
        assertEquals(NAME, response.results().getFirst().name());
        wireMock.verify(3, getRequestedFor(urlPathEqualTo(PATH)));
    }

    @Test
    void search_ServiceUnavailableAllAttempts_FallbackThrowsGeocodingUnavailableException() {
        // given
        wireMock.stubFor(get(urlPathEqualTo(PATH))
                .willReturn(aResponse().withStatus(503)));
        // when
        GeocodingUnavailableException e = assertThrows(
                GeocodingUnavailableException.class, () -> geocodingClient.search(QUERY, LANGUAGE, 1)
        );
        // then
        assertAll(
                () -> assertEquals(HttpStatus.SERVICE_UNAVAILABLE, e.getStatus()),
                () -> assertEquals("Geocoding service is temporarily unavailable", e.getMessage())
        );
        wireMock.verify(3, getRequestedFor(urlPathEqualTo(PATH)));
    }
}