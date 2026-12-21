package com.adrian.infoservice.dto;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

public record InfoDto(
        List<InfoItemDto> info,
        FxDto fx
) {
    public record InfoItemDto(
            String title,
            String snippet,
            String url,
            String imageUrl
    ) {
    }

    public record FxDto(
            String localCurrency,
            Map<String, BigDecimal> rates,
            String source
    ) {
    }
}