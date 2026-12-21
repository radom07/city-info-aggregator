package com.adrian.cityservice.service;

import com.adrian.cityservice.client.GeocodingClient;
import com.adrian.cityservice.client.GeocodingResponse;
import com.adrian.cityservice.dto.CityDto;
import com.adrian.cityservice.exception.CityNotFoundException;
import com.adrian.cityservice.mapper.CityMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class CityService {

    private static final String LANGUAGE = "pl";

    private final GeocodingClient client;
    private final CityMapper mapper;

    public CityDto getCityData(String query) {
        log.info("Fetching city \"{}\" from Geocoding API", query);
        GeocodingResponse response = client.search(query, LANGUAGE, 1);
        if (response == null || response.results() == null || response.results().isEmpty()) {
            throw new CityNotFoundException(query);
        }
        CityDto city = mapper.toDto(response.results().getFirst());
        log.info("Found city \"{}\" ({}) at {},{}", city.name(), city.country(), city.lat(), city.lon());
        return city;
    }
}
