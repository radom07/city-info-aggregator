package com.adrian.gatewayservice.service;

import com.adrian.gatewayservice.client.city.CityClient;
import com.adrian.gatewayservice.client.city.CityResponse;
import com.adrian.gatewayservice.client.info.InfoClient;
import com.adrian.gatewayservice.client.info.InfoResponse;
import com.adrian.gatewayservice.client.weather.WeatherClient;
import com.adrian.gatewayservice.client.weather.WeatherResponse;
import com.adrian.gatewayservice.dto.CityDto;
import com.adrian.gatewayservice.dto.CitySummaryDto;
import com.adrian.gatewayservice.dto.InfoDto;
import com.adrian.gatewayservice.dto.WeatherDto;
import com.adrian.gatewayservice.mapper.GatewayMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class GatewayService {

    private final CityClient cityClient;
    private final WeatherClient weatherClient;
    private final InfoClient infoClient;
    private final GatewayMapper gatewayMapper;
    private final Clock clock;

    public CitySummaryDto getCityInfo(String city, String lang, String units) {
        Instant requestedAt = Instant.now(clock);
        CityDto cityDto = getCityDto(city);
        WeatherDto weatherDto = getWeatherDto(units, cityDto);
        InfoDto infoDto = getInfoDto(cityDto, lang);
        CitySummaryDto.MetaDto metaDto = getMetaDto(weatherDto, infoDto, requestedAt);

        long tookMs = Duration.between(requestedAt, Instant.now(clock)).toMillis();
        if (metaDto.degraded()) {
            log.warn("Returning partial response for \"{}\" in {} ms (weather: {}, info: {})",
                    cityDto.name(), tookMs, weatherDto != null ? "OK" : "MISSING", infoDto != null ? "OK" : "MISSING");
        } else {
            log.info("Returning full response for \"{}\" in {} ms, sources: {}", cityDto.name(), tookMs, metaDto.sources());
        }

        return new CitySummaryDto(
                cityDto,
                weatherDto,
                infoDto == null ? null : infoDto.info(),
                infoDto == null ? null : infoDto.fx(),
                metaDto
        );
    }

    private CityDto getCityDto(String city) {
        log.info("Fetching city \"{}\" from city-service", city);
        CityResponse cityResponse = cityClient.getCity(city);
        return gatewayMapper.toDto(cityResponse);
    }

    private WeatherDto getWeatherDto(String units, CityDto cityDto) {
        log.info("Fetching weather for \"{}\" from weather-service", cityDto.name());
        WeatherResponse weatherResponse = weatherClient.getWeather(cityDto.lat(), cityDto.lon(), units);
        return gatewayMapper.toDto(weatherResponse);
    }

    private InfoDto getInfoDto(CityDto cityDto, String lang) {
        log.info("Fetching info for \"{}\" from info-service", cityDto.name());
        InfoResponse infoResponse = infoClient.getInfo(cityDto.lat(), cityDto.lon(), cityDto.country(), lang, 3);
        return gatewayMapper.toDto(infoResponse);
    }

    private static CitySummaryDto.MetaDto getMetaDto(WeatherDto weatherDto, InfoDto infoDto, Instant requestedAt) {
        List<String> sources = new ArrayList<>();
        if (weatherDto != null) {
            sources.add("WeatherAPI");
        }
        if (infoDto != null && infoDto.info() != null && !infoDto.info().isEmpty()) {
            sources.add("Wikipedia");
        }
        if (infoDto != null && infoDto.fx() != null && infoDto.fx().source() != null) {
            sources.add(infoDto.fx().source());
        }
        boolean degraded = weatherDto == null || infoDto == null;
        return new CitySummaryDto.MetaDto(requestedAt, sources, degraded);
    }
}
