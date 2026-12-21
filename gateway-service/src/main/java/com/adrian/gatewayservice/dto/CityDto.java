package com.adrian.gatewayservice.dto;

public record CityDto(
        String name,
        String country,
        double lat,
        double lon
) {
}
