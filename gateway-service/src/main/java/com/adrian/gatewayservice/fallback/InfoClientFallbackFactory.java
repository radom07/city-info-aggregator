package com.adrian.gatewayservice.fallback;

import com.adrian.gatewayservice.client.info.InfoClient;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.openfeign.FallbackFactory;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class InfoClientFallbackFactory implements FallbackFactory<InfoClient> {
    @Override
    public InfoClient create(Throwable cause) {
        return (lat, lon, country, lang, limit) -> {
            log.warn("Fallback triggered for info at {},{} due to: {}", lat, lon, cause.getMessage());
            return null;
        };
    }
}
