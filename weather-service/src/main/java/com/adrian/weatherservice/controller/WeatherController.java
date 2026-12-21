package com.adrian.weatherservice.controller;

import com.adrian.weatherservice.dto.WeatherDto;
import com.adrian.weatherservice.service.WeatherService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/internal/weather")
@RequiredArgsConstructor
@Slf4j
public class WeatherController {

    private final WeatherService weatherService;

    @GetMapping()
    public WeatherDto getWeather(
            @RequestParam("lat") double lat,
            @RequestParam("lon") double lon,
            @RequestParam(value = "units", defaultValue = "metric") String units) {
        log.info("Received GET /internal/weather?lat={}&lon={}&units={} request", lat, lon, units);
        return weatherService.getWeather(lat, lon, units);
    }
}
