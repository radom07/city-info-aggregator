package com.adrian.gatewayservice.config;

import com.adrian.gatewayservice.decoder.CityClientErrorDecoder;
import feign.codec.ErrorDecoder;
import org.springframework.context.annotation.Bean;

public class CityClientConfiguration {

    @Bean
    ErrorDecoder customErrorDecoder() {
        return new CityClientErrorDecoder();
    }
}
