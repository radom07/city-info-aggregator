package com.adrian.cityservice.fallback;

import com.adrian.cityservice.client.GeocodingClient;
import com.adrian.cityservice.exception.CityNotFoundException;
import com.adrian.cityservice.exception.GeocodingUnavailableException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.openfeign.FallbackFactory;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class GeocodingClientFallbackFactory implements FallbackFactory<GeocodingClient> {
    @Override
    public GeocodingClient create(Throwable cause) {
        return (name, language, count) -> {
            if (cause instanceof CityNotFoundException ex) {
                throw ex;
            }
            log.warn("Fallback triggered for city \"{}\" due to: {}", name, cause.getMessage());
            throw new GeocodingUnavailableException(cause);
        };
    }
}