package com.adrian.gatewayservice.fallback;

import com.adrian.gatewayservice.client.weather.WeatherClient;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.openfeign.FallbackFactory;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class WeatherClientFallbackFactory implements FallbackFactory<WeatherClient> {
    @Override
    public WeatherClient create(Throwable cause) {
        return (lat, lon, units) -> {
            log.warn("Fallback triggered for weather at {},{} due to: {}", lat, lon, cause.getMessage());
            return null;
        };
    }
}
