package com.adrian.gatewayservice.controller;

import com.github.tomakehurst.wiremock.WireMockServer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.wiremock.spring.ConfigureWireMock;
import org.wiremock.spring.EnableWireMock;
import org.wiremock.spring.InjectWireMock;

import static com.github.tomakehurst.wiremock.client.WireMock.*;
import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.nullValue;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@EnableWireMock({
        @ConfigureWireMock(name = "city", baseUrlProperties = "city.service.url", filesUnderClasspath = "wiremock/city"),
        @ConfigureWireMock(name = "weather", baseUrlProperties = "weather.service.url", filesUnderClasspath = "wiremock/weather"),
        @ConfigureWireMock(name = "info", baseUrlProperties = "info.service.url", filesUnderClasspath = "wiremock/info")
})
class GatewayControllerTest {

    private static final String PATH = "/api/cities/{city}";
    private static final String CITY = "Krakow";
    private static final String CITY_PATH = "/internal/city";
    private static final String WEATHER_PATH = "/internal/weather";
    private static final String INFO_PATH = "/internal/info";
    private static final String FILE = "krakow.json";

    @Autowired
    private MockMvc mockMvc;

    @InjectWireMock("city")
    WireMockServer cityMock;
    @InjectWireMock("weather")
    WireMockServer weatherMock;
    @InjectWireMock("info")
    WireMockServer infoMock;

    @BeforeEach
    void reset() {
        cityMock.resetAll();
        weatherMock.resetAll();
        infoMock.resetAll();
    }

    private void stubOk(WireMockServer server, String path) {
        server.stubFor(get(urlPathEqualTo(path))
                .willReturn(aResponse()
                        .withStatus(200)
                        .withHeader("Content-Type", "application/json")
                        .withBodyFile(FILE)));
    }

    private void stubStatus(WireMockServer server, String path, int status) {
        server.stubFor(get(urlPathEqualTo(path))
                .willReturn(aResponse().withStatus(status)));
    }

    @Test
    void getCityInfo_AllServicesUp_Response200() throws Exception {
        // given
        stubOk(cityMock, CITY_PATH);
        stubOk(weatherMock, WEATHER_PATH);
        stubOk(infoMock, INFO_PATH);
        // when & then
        mockMvc.perform(MockMvcRequestBuilders.get(PATH, CITY)
                        .param("lang", "pl")
                        .param("units", "metric"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.city.name").value("Kraków"))
                .andExpect(jsonPath("$.city.country").value("PL"))
                .andExpect(jsonPath("$.weather.temp").value(2.0))
                .andExpect(jsonPath("$.weather.forecastHours", hasSize(2)))
                .andExpect(jsonPath("$.info[0].title").value("Rynek Główny w Krakowie"))
                .andExpect(jsonPath("$.fx.localCurrency").value("PLN"))
                .andExpect(jsonPath("$.meta.degraded").value(false))
                .andExpect(jsonPath("$.meta.sources", contains("WeatherAPI", "Wikipedia", "Frankfurter")));
        cityMock.verify(1, getRequestedFor(urlPathEqualTo(CITY_PATH)).withQueryParam("query", equalTo(CITY)));
        weatherMock.verify(1, getRequestedFor(urlPathEqualTo(WEATHER_PATH)).withQueryParam("units", equalTo("metric")));
        infoMock.verify(1, getRequestedFor(urlPathEqualTo(INFO_PATH)).withQueryParam("country", equalTo("PL")));
    }

    @Test
    void getCityInfo_InfoServiceDown_Response206WithWeather() throws Exception {
        // given
        stubOk(cityMock, CITY_PATH);
        stubOk(weatherMock, WEATHER_PATH);
        stubStatus(infoMock, INFO_PATH, 503);
        // when & then
        mockMvc.perform(MockMvcRequestBuilders.get(PATH, CITY))
                .andExpect(status().isPartialContent())
                .andExpect(jsonPath("$.weather.temp").value(2.0))
                .andExpect(jsonPath("$.info").value(nullValue()))
                .andExpect(jsonPath("$.fx").value(nullValue()))
                .andExpect(jsonPath("$.meta.degraded").value(true))
                .andExpect(jsonPath("$.meta.sources", contains("WeatherAPI")));
    }

    @Test
    void getCityInfo_WeatherServiceDown_Response206WithInfo() throws Exception {
        // given
        stubOk(cityMock, CITY_PATH);
        stubStatus(weatherMock, WEATHER_PATH, 503);
        stubOk(infoMock, INFO_PATH);
        // when & then
        mockMvc.perform(MockMvcRequestBuilders.get(PATH, CITY))
                .andExpect(status().isPartialContent())
                .andExpect(jsonPath("$.weather").value(nullValue()))
                .andExpect(jsonPath("$.info[0].title").value("Rynek Główny w Krakowie"))
                .andExpect(jsonPath("$.meta.degraded").value(true))
                .andExpect(jsonPath("$.meta.sources", contains("Wikipedia", "Frankfurter")));
    }

    @Test
    void getCityInfo_CityNotFound_Response404() throws Exception {
        // given
        stubStatus(cityMock, CITY_PATH, 404);
        // when & then
        mockMvc.perform(MockMvcRequestBuilders.get(PATH, "Xyzzy"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.error").value("Not Found"))
                .andExpect(jsonPath("$.message").value("City not found"))
                .andExpect(jsonPath("$.path").value("/api/cities/Xyzzy"));
        weatherMock.verify(0, getRequestedFor(urlPathEqualTo(WEATHER_PATH)));
        infoMock.verify(0, getRequestedFor(urlPathEqualTo(INFO_PATH)));
    }

    @Test
    void getCityInfo_CityServiceDown_Response503() throws Exception {
        // given
        stubStatus(cityMock, CITY_PATH, 503);
        // when & then
        mockMvc.perform(MockMvcRequestBuilders.get(PATH, CITY))
                .andExpect(status().isServiceUnavailable())
                .andExpect(jsonPath("$.status").value(503))
                .andExpect(jsonPath("$.message").value("City service is temporarily unavailable"));
    }
}
