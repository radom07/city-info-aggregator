package com.adrian.weatherservice.client;

import com.adrian.weatherservice.config.WeatherClientConfiguration;
import com.adrian.weatherservice.fallback.WeatherClientFallbackFactory;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(
        name = "weather",
        configuration = WeatherClientConfiguration.class,
        fallbackFactory = WeatherClientFallbackFactory.class
)
public interface WeatherClient {

    @GetMapping("/forecast.json")
    WeatherResponse getForecast(
            @RequestParam("key") String key,
            @RequestParam("q") String coordinates,
            @RequestParam("days") int days
    );
}
