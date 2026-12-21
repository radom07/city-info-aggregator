package com.adrian.gatewayservice.client.weather;

import com.fasterxml.jackson.annotation.JsonFormat;

import java.time.Instant;
import java.util.List;

public record WeatherResponse(
        double temp,
        double feelsLike,
        String condition,
        List<ForecastHour> forecastHours
) {
    public record ForecastHour(
            @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm'Z'", timezone = "UTC")
            Instant t,
            double temp
    ) {
    }
}
