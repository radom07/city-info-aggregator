package com.adrian.gatewayservice.client.info;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

public record InfoResponse(
        List<InfoItemDto> info,
        FxDto fx
) {
    public record InfoItemDto(
            String title,
            String snippet,
            String url,
            String imageUrl
    ) {}

    public record FxDto(
            String localCurrency,
            Map<String, BigDecimal> rates,
            String source
    ) {}
}