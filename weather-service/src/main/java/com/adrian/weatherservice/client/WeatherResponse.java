package com.adrian.weatherservice.client;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

public record WeatherResponse(
        Current current,
        Forecast forecast
) {
    public record Current(
            @JsonProperty("last_updated_epoch") long lastUpdatedEpoch,
            @JsonProperty("temp_c") double tempC,
            @JsonProperty("temp_f") double tempF,
            @JsonProperty("feelslike_c") double feelsLikeC,
            @JsonProperty("feelslike_f") double feelsLikeF,
            Condition condition
    ) {}

    public record Condition(String text) {}

    public record Forecast(@JsonProperty("forecastday") List<ForecastDay> forecastDays) {}

    public record ForecastDay(List<Hour> hour) {}

    public record Hour(
            @JsonProperty("time_epoch") long timeEpoch,
            @JsonProperty("temp_c") double tempC,
            @JsonProperty("temp_f") double tempF
    ) {}
}
