package com.adrian.infoservice.controller;

import com.adrian.infoservice.dto.InfoDto;
import com.adrian.infoservice.service.InfoService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/internal/info")
@RequiredArgsConstructor
@Slf4j
public class InfoController {

    private final InfoService infoService;

    @GetMapping()
    public InfoDto getInfo(
            @RequestParam("lat") double lat,
            @RequestParam("lon") double lon,
            @RequestParam("country") String country,
            @RequestParam(value = "lang", defaultValue = "pl") String lang,
            @RequestParam(value = "limit", defaultValue = "3") int limit
    ) {
        log.info("Received GET /internal/info?lat={}&lon={}&country={}&lang={}&limit={} request",
                lat, lon, country, lang, limit);
        return infoService.getInfo(lat, lon, country, lang, limit);
    }
}
