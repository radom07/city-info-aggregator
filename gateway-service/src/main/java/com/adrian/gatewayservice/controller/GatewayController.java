package com.adrian.gatewayservice.controller;

import com.adrian.gatewayservice.dto.CitySummaryDto;
import com.adrian.gatewayservice.dto.ErrorDto;
import com.adrian.gatewayservice.service.GatewayService;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/cities")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Gateway")
public class GatewayController {

    private final GatewayService gatewayService;

    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Return data successfully",
                    content = {@Content(mediaType = "application/json",
                            schema = @Schema(implementation = CitySummaryDto.class))}),
            @ApiResponse(responseCode = "206", description = "Partial data - weather or info service unavailable (meta.degraded=true)",
                    content = {@Content(mediaType = "application/json",
                            schema = @Schema(implementation = CitySummaryDto.class))}),
            @ApiResponse(responseCode = "404", description = "City not found",
                    content = {@Content(mediaType = "application/json",
                            schema = @Schema(implementation = ErrorDto.class))}),
            @ApiResponse(responseCode = "503", description = "City service unavailable",
                    content = {@Content(mediaType = "application/json",
                            schema = @Schema(implementation = ErrorDto.class))})
    })
    @GetMapping("/{city}")
    public ResponseEntity<CitySummaryDto> getCityInfo(
            @PathVariable @Parameter(name = "city", description = "City name", example = "Warsaw") String city,
            @RequestParam(value = "lang", defaultValue = "pl")
            @Parameter(description = "language", example = "pl") String lang,
            @RequestParam(value = "units", defaultValue = "metric")
            @Parameter(description = "metric or imperial", example = "metric") String units) {
        log.info("Received GET /api/cities/{}?lang={}&units={} request", city, lang, units);
        CitySummaryDto summary = gatewayService.getCityInfo(city, lang, units);
        HttpStatus status = summary.meta().degraded() ? HttpStatus.PARTIAL_CONTENT : HttpStatus.OK;
        return ResponseEntity.status(status).body(summary);
    }
}
