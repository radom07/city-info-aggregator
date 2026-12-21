package com.adrian.infoservice.config;

import com.adrian.infoservice.decoder.WikipediaClientErrorDecoder;
import feign.Retryer;
import feign.codec.ErrorDecoder;
import org.springframework.context.annotation.Bean;

import java.util.concurrent.TimeUnit;

public class WikipediaClientConfiguration {

    @Bean
    ErrorDecoder customErrorDecoder() {
        return new WikipediaClientErrorDecoder();
    }

    @Bean
    Retryer retryer() {
        return new Retryer.Default(500L, TimeUnit.SECONDS.toMillis(3L), 3);
    }
}
