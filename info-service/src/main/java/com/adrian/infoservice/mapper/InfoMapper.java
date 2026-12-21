package com.adrian.infoservice.mapper;

import com.adrian.infoservice.client.frankfurter.FrankfurterRate;
import com.adrian.infoservice.client.wikipedia.WikipediaResponse;
import com.adrian.infoservice.dto.InfoDto;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Mapper(componentModel = "spring")
public interface InfoMapper {

    default InfoDto toInfoDto(
            List<WikipediaResponse.Page> pages,
            String localCurrency,
            List<FrankfurterRate> rates
    ) {
        return new InfoDto(
                toInfoItemDtos(pages),
                toFxDto(localCurrency, rates)
        );
    }

    List<InfoDto.InfoItemDto> toInfoItemDtos(List<WikipediaResponse.Page> pages);

    @Mapping(target = "snippet", source = "extract")
    @Mapping(target = "url", source = "fullurl")
    @Mapping(target = "imageUrl", source = "thumbnail.source")
    InfoDto.InfoItemDto toInfoItemDto(WikipediaResponse.Page page);

    @Mapping(target = "localCurrency", source = "localCurrency")
    @Mapping(target = "rates", source = "rates", qualifiedByName = "ratesListToMap")
    @Mapping(target = "source", constant = "Frankfurter")
    InfoDto.FxDto toFxDto(String localCurrency, List<FrankfurterRate> rates);

    @Named("ratesListToMap")
    default Map<String, BigDecimal> mapRates(List<FrankfurterRate> rates) {
        if (rates == null || rates.isEmpty()) {
            return Map.of();
        }
        return rates.stream()
                .collect(Collectors.toMap(
                        FrankfurterRate::quote,
                        FrankfurterRate::rate,
                        (existing, replacement) -> existing
                ));
    }
}
