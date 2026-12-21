package com.adrian.gatewayservice.fallback;

import com.adrian.gatewayservice.client.city.CityClient;
import com.adrian.gatewayservice.exception.CityNotFoundException;
import com.adrian.gatewayservice.exception.CityServiceUnavailableException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.openfeign.FallbackFactory;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class CityClientFallbackFactory implements FallbackFactory<CityClient> {
    @Override
    public CityClient create(Throwable cause) {
        return query -> {
            if (cause instanceof CityNotFoundException ex) {
                throw ex;
            }
            log.warn("Fallback triggered for city \"{}\" due to: {}", query, cause.getMessage());
            throw new CityServiceUnavailableException(cause);
        };
    }
}