package com.adrian.cityservice.client;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

public record GeocodingResponse(
        List<GeocodingResult> results
) {
    public record GeocodingResult(
            String name,
            @JsonProperty("country_code") String country,
            @JsonProperty("latitude") double lat,
            @JsonProperty("longitude") double lon
    ) {}
}
