package com.adrian.cityservice.client;

import com.adrian.cityservice.config.GeocodingClientConfiguration;
import com.adrian.cityservice.fallback.GeocodingClientFallbackFactory;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(
        name = "geocoding",
        configuration = GeocodingClientConfiguration.class,
        fallbackFactory = GeocodingClientFallbackFactory.class
)
public interface GeocodingClient {

    @GetMapping("/v1/search")
    GeocodingResponse search(
            @RequestParam("name") String name,
            @RequestParam("language") String language,
            @RequestParam("count") int count
    );
}
