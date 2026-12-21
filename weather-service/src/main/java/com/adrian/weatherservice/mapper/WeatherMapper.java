package com.adrian.weatherservice.mapper;

import com.adrian.weatherservice.client.WeatherResponse;
import com.adrian.weatherservice.dto.WeatherDto;
import org.mapstruct.Mapper;

import java.time.Instant;
import java.util.List;

@Mapper(componentModel = "spring")
public interface WeatherMapper {

    default WeatherDto toDto(WeatherResponse response, List<WeatherResponse.Hour> hours, boolean imperial) {
        WeatherResponse.Current c = response.current();
        return new WeatherDto(
                imperial ? c.tempF() : c.tempC(),
                imperial ? c.feelsLikeF() : c.feelsLikeC(),
                c.condition().text(),
                hours.stream().map(h -> toHourDto(h, imperial)).toList()
        );
    }

    default WeatherDto.ForecastHourDto toHourDto(WeatherResponse.Hour hour, boolean imperial) {
        return new WeatherDto.ForecastHourDto(
                Instant.ofEpochSecond(hour.timeEpoch()),
                imperial ? hour.tempF() : hour.tempC()
        );
    }
}
