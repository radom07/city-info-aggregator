package com.adrian.cityservice.config;

import com.adrian.cityservice.decoder.GeocodingClientErrorDecoder;
import feign.Retryer;
import feign.codec.ErrorDecoder;
import org.springframework.context.annotation.Bean;

import java.util.concurrent.TimeUnit;

public class GeocodingClientConfiguration {

    @Bean
    ErrorDecoder customErrorDecoder() {
        return new GeocodingClientErrorDecoder();
    }

    @Bean
    Retryer retryer() {
        return new Retryer.Default(500L, TimeUnit.SECONDS.toMillis(3L), 3);
    }
}
