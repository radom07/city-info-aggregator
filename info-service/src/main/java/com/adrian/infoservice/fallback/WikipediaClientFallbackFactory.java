package com.adrian.infoservice.fallback;

import com.adrian.infoservice.client.wikipedia.WikipediaClient;
import com.adrian.infoservice.exception.WikipediaUnavailableException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.openfeign.FallbackFactory;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class WikipediaClientFallbackFactory implements FallbackFactory<WikipediaClient> {
    @Override
    public WikipediaClient create(Throwable cause) {
        return (baseUri, params) -> {
            log.warn("Fallback triggered for Wikipedia \"{}\" due to: {}", baseUri, cause.getMessage());
            throw new WikipediaUnavailableException(cause);
        };
    }
}
