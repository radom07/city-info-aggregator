package com.adrian.cityservice.dto;

public record CityDto(
        String name,
        String country,
        double lat,
        double lon
) {
}
