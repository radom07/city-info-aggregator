package com.adrian.infoservice.client.wikipedia;

import com.adrian.infoservice.config.WikipediaClientConfiguration;
import com.adrian.infoservice.fallback.WikipediaClientFallbackFactory;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.net.URI;
import java.util.Map;

import static java.util.Map.entry;

@FeignClient(
        name = "wikipedia",
        configuration = WikipediaClientConfiguration.class,
        fallbackFactory = WikipediaClientFallbackFactory.class
)
public interface WikipediaClient {

    @GetMapping("/w/api.php")
    WikipediaResponse query(URI baseUri, @RequestParam Map<String, Object> params);

    default WikipediaResponse searchNearby(URI baseUri, double lat, double lon, int limit) {
        int fetchLimit = Math.min(Math.max(limit * 5, 15), 20);
        return query(baseUri, Map.ofEntries(
                entry("action", "query"),
                entry("format", "json"),
                entry("formatversion", 2),
                entry("generator", "geosearch"),
                entry("ggscoord", lat + "|" + lon),
                entry("ggsradius", 5000),
                entry("ggslimit", fetchLimit),
                entry("prop", "extracts|pageimages|info"),
                entry("exintro", 1),
                entry("explaintext", 1),
                entry("exsentences", 2),
                entry("exlimit", "max"),
                entry("piprop", "thumbnail"),
                entry("pithumbsize", 400),
                entry("pilimit", "max"),
                entry("inprop", "url")
        ));
    }
}
