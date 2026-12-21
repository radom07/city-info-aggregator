package com.adrian.gatewayservice.client.info;

import com.adrian.gatewayservice.fallback.InfoClientFallbackFactory;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(
        name = "info",
        fallbackFactory = InfoClientFallbackFactory.class
)
public interface InfoClient {

    @GetMapping("/internal/info")
    InfoResponse getInfo(
            @RequestParam("lat") double lat,
            @RequestParam("lon") double lon,
            @RequestParam("country") String country,
            @RequestParam("lang") String lang,
            @RequestParam("limit") int limit
    );
}
