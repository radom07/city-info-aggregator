package com.adrian.cityservice.controller;

import com.adrian.cityservice.dto.CityDto;
import com.adrian.cityservice.service.CityService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/internal/city")
@RequiredArgsConstructor
@Slf4j
public class CityController {

    private final CityService cityService;

    @GetMapping
    public CityDto getCityData(@RequestParam("query") String query) {
        log.info("Received GET /internal/city?query={} request", query);
        return cityService.getCityData(query);
    }
}
