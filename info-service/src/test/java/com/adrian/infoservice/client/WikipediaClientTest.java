package com.adrian.infoservice.client;

import com.adrian.infoservice.client.wikipedia.WikipediaClient;
import com.adrian.infoservice.client.wikipedia.WikipediaResponse;
import com.adrian.infoservice.exception.WikipediaUnavailableException;
import com.github.tomakehurst.wiremock.WireMockServer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpStatus;
import org.wiremock.spring.ConfigureWireMock;
import org.wiremock.spring.EnableWireMock;
import org.wiremock.spring.InjectWireMock;

import java.net.URI;

import static com.github.tomakehurst.wiremock.client.WireMock.*;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.NONE)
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
class WikipediaClientTest {

    private static final double LAT = 50.06;
    private static final double LON = 19.94;
    private static final int LIMIT = 3;
    private static final String PATH = "/w/api.php";
    private static final String FILE = "api/nearby.json";

    @InjectWireMock("wikipedia")
    WireMockServer wireMock;

    @Autowired
    WikipediaClient wikipediaClient;

    @BeforeEach
    void reset() {
        wireMock.resetAll();
    }

    @Test
    void searchNearby_DataCorrect_ReturnWikipediaResponse() {
        // given
        wireMock.stubFor(get(urlPathEqualTo(PATH))
                .withQueryParam("generator", equalTo("geosearch"))
                .willReturn(aResponse()
                        .withStatus(200)
                        .withHeader("Content-Type", "application/json")
                        .withBodyFile(FILE)));
        // when
        WikipediaResponse response = wikipediaClient.searchNearby(URI.create(wireMock.baseUrl()), LAT, LON, LIMIT);
        // then
        WikipediaResponse.Page first = response.query().pages().getFirst();
        assertAll(
                () -> assertEquals(2, response.query().pages().size()),
                () -> assertEquals("Rynek Główny w Krakowie", first.title()),
                () -> assertEquals("https://upload.wikimedia.org/rynek.jpg", first.thumbnail().source())
        );
        wireMock.verify(1, getRequestedFor(urlPathEqualTo(PATH)));
    }

    @Test
    void searchNearby_ServiceUnavailableAllAttempts_FallbackThrowsWikipediaUnavailableException() {
        // given
        wireMock.stubFor(get(urlPathEqualTo(PATH))
                .willReturn(aResponse().withStatus(503)));
        // when
        WikipediaUnavailableException e = assertThrows(
                WikipediaUnavailableException.class,
                () -> wikipediaClient.searchNearby(URI.create(wireMock.baseUrl()), LAT, LON, LIMIT)
        );
        // then
        assertAll(
                () -> assertEquals(HttpStatus.SERVICE_UNAVAILABLE, e.getStatus()),
                () -> assertEquals("Wikipedia is temporarily unavailable", e.getMessage())
        );
        wireMock.verify(3, getRequestedFor(urlPathEqualTo(PATH)));
    }
}
