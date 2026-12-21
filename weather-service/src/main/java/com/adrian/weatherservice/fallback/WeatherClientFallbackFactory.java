package com.adrian.weatherservice.fallback;

import com.adrian.weatherservice.client.WeatherClient;
import com.adrian.weatherservice.exception.WeatherUnavailableException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.openfeign.FallbackFactory;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class WeatherClientFallbackFactory implements FallbackFactory<WeatherClient> {
    @Override
    public WeatherClient create(Throwable cause) {
        return (key, coordinates, days) -> {
            log.warn("Fallback triggered for weather at \"{}\" due to: {}", coordinates, cause.getClass().getSimpleName());
            throw new WeatherUnavailableException(cause);
        };
    }
}
