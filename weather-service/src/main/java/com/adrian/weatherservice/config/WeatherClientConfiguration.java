package com.adrian.weatherservice.config;

import com.adrian.weatherservice.decoder.WeatherClientErrorDecoder;
import feign.Retryer;
import feign.codec.ErrorDecoder;
import org.springframework.context.annotation.Bean;

import java.util.concurrent.TimeUnit;

public class WeatherClientConfiguration {

    @Bean
    ErrorDecoder customErrorDecoder() {
        return new WeatherClientErrorDecoder();
    }

    @Bean
    Retryer retryer() {
        return new Retryer.Default(500L, TimeUnit.SECONDS.toMillis(3L), 3);
    }
}
