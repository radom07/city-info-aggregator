package com.adrian.cityservice.mapper;

import com.adrian.cityservice.client.GeocodingResponse;
import com.adrian.cityservice.dto.CityDto;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface CityMapper {
    CityDto toDto(GeocodingResponse.GeocodingResult result);
}
