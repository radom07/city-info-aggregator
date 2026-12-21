package com.adrian.gatewayservice.mapper;

import com.adrian.gatewayservice.client.city.CityResponse;
import com.adrian.gatewayservice.client.info.InfoResponse;
import com.adrian.gatewayservice.client.weather.WeatherResponse;
import com.adrian.gatewayservice.dto.CityDto;
import com.adrian.gatewayservice.dto.InfoDto;
import com.adrian.gatewayservice.dto.WeatherDto;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface GatewayMapper {
    CityDto toDto(CityResponse response);
    WeatherDto toDto(WeatherResponse response);
    InfoDto toDto(InfoResponse infoResponse);
}
