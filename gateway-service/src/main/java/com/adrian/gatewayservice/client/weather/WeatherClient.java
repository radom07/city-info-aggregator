package com.adrian.gatewayservice.client.weather;

import com.adrian.gatewayservice.fallback.WeatherClientFallbackFactory;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(
        name = "weather",
        fallbackFactory = WeatherClientFallbackFactory.class
)
public interface WeatherClient {

    @GetMapping("/internal/weather")
    WeatherResponse getWeather(
            @RequestParam("lat") double lat,
            @RequestParam("lon") double lon,
            @RequestParam("units") String units
    );
}
