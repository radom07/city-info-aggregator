package com.adrian.weatherservice.service;

import com.adrian.weatherservice.client.WeatherClient;
import com.adrian.weatherservice.client.WeatherResponse;
import com.adrian.weatherservice.dto.WeatherDto;
import com.adrian.weatherservice.mapper.WeatherMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class WeatherService {

    @Value("${weatherapi.key}")
    private String key;

    private final WeatherClient client;
    private final WeatherMapper mapper;

    public WeatherDto getWeather(double lat, double lon, String units) {
        String coordinates = lat + "," + lon;
        log.info("Fetching weather for \"{}\" from Weather API", coordinates);
        WeatherResponse response = client.getForecast(key, coordinates, 2);
        long currentEpoch = response.current().lastUpdatedEpoch();
        List<WeatherResponse.Hour> next24Hours = response.forecast().forecastDays().stream()
                .flatMap(day -> day.hour().stream())
                .filter(hour -> hour.timeEpoch() >= currentEpoch)
                .limit(24)
                .toList();

        boolean imperial = "imperial".equalsIgnoreCase(units);
        WeatherDto weather = mapper.toDto(response, next24Hours, imperial);
        log.info("Fetched weather for \"{}\": {} {}, {} forecast hours",
                coordinates, weather.temp(), imperial ? "F" : "C", weather.forecastHours().size());
        return weather;
    }
}
