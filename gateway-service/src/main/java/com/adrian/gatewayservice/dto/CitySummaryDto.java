package com.adrian.gatewayservice.dto;

import com.fasterxml.jackson.annotation.JsonFormat;

import java.time.Instant;
import java.util.List;

public record CitySummaryDto(
        CityDto city,
        WeatherDto weather,
        List<InfoDto.InfoItemDto> info,
        InfoDto.FxDto fx,
        MetaDto meta
) {
    public record MetaDto(
            @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss'Z'", timezone = "UTC")
            Instant requestedAt,
            List<String> sources,
            boolean degraded
    ) {}
}
