package com.adrian.infoservice.client;

import com.adrian.infoservice.client.frankfurter.FrankfurterClient;
import com.adrian.infoservice.client.frankfurter.FrankfurterRate;
import com.adrian.infoservice.exception.CurrencyNotSupportedException;
import com.adrian.infoservice.exception.FrankfurterUnavailableException;
import com.github.tomakehurst.wiremock.WireMockServer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpStatus;
import org.wiremock.spring.ConfigureWireMock;
import org.wiremock.spring.EnableWireMock;
import org.wiremock.spring.InjectWireMock;

import java.math.BigDecimal;
import java.util.List;

import static com.github.tomakehurst.wiremock.client.WireMock.*;
import static com.github.tomakehurst.wiremock.stubbing.Scenario.STARTED;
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
class FrankfurterClientTest {

    private static final String BASE = "PLN";
    private static final String QUOTES = "EUR,USD";
    private static final String PATH = "/rates";
    private static final String FILE = "rates/pln.json";

    @InjectWireMock("frankfurter")
    WireMockServer wireMock;

    @Autowired
    FrankfurterClient frankfurterClient;

    @BeforeEach
    void reset() {
        wireMock.resetAll();
    }

    @Test
    void getRates_DataCorrect_ReturnRates() {
        // given
        wireMock.stubFor(get(urlPathEqualTo(PATH))
                .withQueryParam("base", equalTo(BASE))
                .willReturn(aResponse()
                        .withStatus(200)
                        .withHeader("Content-Type", "application/json")
                        .withBodyFile(FILE)));
        // when
        List<FrankfurterRate> rates = frankfurterClient.getRates(BASE, QUOTES);
        // then
        assertAll(
                () -> assertEquals(2, rates.size()),
                () -> assertEquals("EUR", rates.getFirst().quote()),
                () -> assertEquals(new BigDecimal("0.2365"), rates.getFirst().rate())
        );
        wireMock.verify(1, getRequestedFor(urlPathEqualTo(PATH)));
    }

    @Test
    void getRates_CurrencyNotFound_FallbackRethrowsCurrencyNotSupportedException() {
        // given
        wireMock.stubFor(get(urlPathEqualTo(PATH))
                .willReturn(aResponse().withStatus(404)));
        // when
        CurrencyNotSupportedException e = assertThrows(
                CurrencyNotSupportedException.class, () -> frankfurterClient.getRates(BASE, QUOTES)
        );
        // then
        assertEquals(HttpStatus.NOT_FOUND, e.getStatus());
        wireMock.verify(1, getRequestedFor(urlPathEqualTo(PATH)));
    }

    @Test
    void getRates_ServiceUnavailableThenSuccess_ReturnRates() {
        // given
        wireMock.stubFor(get(urlPathEqualTo(PATH)).inScenario("retry")
                .whenScenarioStateIs(STARTED)
                .willReturn(aResponse().withStatus(503))
                .willSetStateTo("second-attempt"));
        wireMock.stubFor(get(urlPathEqualTo(PATH)).inScenario("retry")
                .whenScenarioStateIs("second-attempt")
                .willReturn(aResponse().withStatus(503))
                .willSetStateTo("third-attempt"));
        wireMock.stubFor(get(urlPathEqualTo(PATH)).inScenario("retry")
                .whenScenarioStateIs("third-attempt")
                .willReturn(aResponse()
                        .withStatus(200)
                        .withHeader("Content-Type", "application/json")
                        .withBodyFile(FILE)));
        // when
        List<FrankfurterRate> rates = frankfurterClient.getRates(BASE, QUOTES);
        // then
        assertEquals(2, rates.size());
        wireMock.verify(3, getRequestedFor(urlPathEqualTo(PATH)));
    }

    @Test
    void getRates_ServiceUnavailableAllAttempts_FallbackThrowsFrankfurterUnavailableException() {
        // given
        wireMock.stubFor(get(urlPathEqualTo(PATH))
                .willReturn(aResponse().withStatus(503)));
        // when
        FrankfurterUnavailableException e = assertThrows(
                FrankfurterUnavailableException.class, () -> frankfurterClient.getRates(BASE, QUOTES)
        );
        // then
        assertAll(
                () -> assertEquals(HttpStatus.SERVICE_UNAVAILABLE, e.getStatus()),
                () -> assertEquals("Frankfurter is temporarily unavailable", e.getMessage())
        );
        wireMock.verify(3, getRequestedFor(urlPathEqualTo(PATH)));
    }
}
