package com.adrian.gatewayservice.client.city;

public record CityResponse(
        String name,
        String country,
        double lat,
        double lon
) {
}
