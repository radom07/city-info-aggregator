package com.adrian.infoservice.service;

import com.adrian.infoservice.client.frankfurter.FrankfurterClient;
import com.adrian.infoservice.client.frankfurter.FrankfurterRate;
import com.adrian.infoservice.client.wikipedia.WikipediaClient;
import com.adrian.infoservice.client.wikipedia.WikipediaResponse;
import com.adrian.infoservice.dto.InfoDto;
import com.adrian.infoservice.exception.CurrencyNotSupportedException;
import com.adrian.infoservice.exception.UnsupportedLanguageException;
import com.adrian.infoservice.mapper.InfoMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.net.URI;
import java.util.Comparator;
import java.util.Currency;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class InfoService {

    private static final List<String> TARGET_CURRENCIES = List.of("PLN", "EUR", "USD");
    private static final Set<String> SUPPORTED_LANGS = Set.of("pl", "en", "de", "fr", "es", "it");

    private final FrankfurterClient frankfurterClient;
    private final WikipediaClient wikipediaClient;
    private final InfoMapper infoMapper;

    @Value("${wikipedia.url-template}")
    private String wikipediaUrlTemplate;

    public InfoDto getInfo(double lat, double lon, String countryCode, String lang, int limit) {
        List<WikipediaResponse.Page> pages = fetchPages(lat, lon, lang, limit);
        String localCurrency = resolveCurrencyCode(countryCode);
        List<FrankfurterRate> rates = fetchRates(localCurrency);
        log.info("Returning {} attractions and {} rates for {},{} (currency {})",
                pages.size(), rates.size(), lat, lon, localCurrency);
        return infoMapper.toInfoDto(pages, localCurrency, rates);
    }

    private List<WikipediaResponse.Page> fetchPages(double lat, double lon, String lang, int limit) {
        URI baseUri = resolveWikipediaUri(lang);
        log.info("Fetching attractions near {},{} from {}", lat, lon, baseUri);
        WikipediaResponse response = wikipediaClient.searchNearby(baseUri, lat, lon, limit);

        if (response == null || response.query() == null || response.query().pages() == null) {
            log.info("Wikipedia returned no pages near {},{}", lat, lon);
            return List.of();
        }

        return response.query().pages().stream()
                .filter(page -> page.extract() != null && !page.extract().isBlank())
                .sorted(Comparator
                        .comparing((WikipediaResponse.Page page) -> page.thumbnail() == null)
                        .thenComparingInt(page -> page.index() == null ? Integer.MAX_VALUE : page.index()))
                .limit(limit)
                .toList();
    }

    private URI resolveWikipediaUri(String lang) {
        String normalized = (lang == null) ? "pl" : lang.trim().toLowerCase(Locale.ROOT);
        if (!SUPPORTED_LANGS.contains(normalized)) {
            throw new UnsupportedLanguageException(lang);
        }
        return URI.create(wikipediaUrlTemplate.replace("{lang}", normalized));
    }

    private List<FrankfurterRate> fetchRates(String localCurrency) {
        if ("UNKNOWN".equals(localCurrency)) {
            log.info("Unknown local currency, skipping Frankfurter");
            return List.of();
        }

        String quotes = TARGET_CURRENCIES.stream()
                .filter(currency -> !currency.equals(localCurrency))
                .collect(Collectors.joining(","));

        log.info("Fetching rates {} -> {} from Frankfurter", localCurrency, quotes);
        try {
            return frankfurterClient.getRates(localCurrency, quotes);
        } catch (CurrencyNotSupportedException e) {
            log.warn("Currency '{}' not supported by Frankfurter API", localCurrency);
            return List.of();
        }
    }

    private String resolveCurrencyCode(String countryCode) {
        if (countryCode == null || countryCode.isBlank()) {
            return "UNKNOWN";
        }
        try {
            return Currency.getInstance(Locale.of("", countryCode.trim().toUpperCase(Locale.ROOT)))
                    .getCurrencyCode();
        } catch (IllegalArgumentException e) {
            log.warn("Invalid country code '{}', falling back to UNKNOWN currency", countryCode);
            return "UNKNOWN";
        }
    }
}
