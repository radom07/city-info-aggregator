package com.adrian.weatherservice.dto;

import com.fasterxml.jackson.annotation.JsonFormat;

import java.time.Instant;
import java.util.List;

public record WeatherDto(
        double temp,
        double feelsLike,
        String condition,
        List<ForecastHourDto> forecastHours
) {
    public record ForecastHourDto(
            @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm'Z'", timezone = "UTC")
            Instant t,
            double temp
    ) {}
}
