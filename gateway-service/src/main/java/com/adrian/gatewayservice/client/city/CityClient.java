package com.adrian.gatewayservice.client.city;

import com.adrian.gatewayservice.config.CityClientConfiguration;
import com.adrian.gatewayservice.fallback.CityClientFallbackFactory;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(
        name = "city",
        configuration = CityClientConfiguration.class,
        fallbackFactory = CityClientFallbackFactory.class
)
public interface CityClient {

    @GetMapping("/internal/city")
    CityResponse getCity(@RequestParam("query") String query);
}
