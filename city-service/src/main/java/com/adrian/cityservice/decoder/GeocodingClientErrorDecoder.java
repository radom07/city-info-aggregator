package com.adrian.cityservice.decoder;

import com.adrian.cityservice.exception.CityNotFoundException;
import feign.Response;
import feign.RetryableException;
import feign.codec.ErrorDecoder;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class GeocodingClientErrorDecoder implements ErrorDecoder {

    private final ErrorDecoder defaultErrorDecoder = new Default();

    @Override
    public Exception decode(String methodKey, Response response) {
        int status = response.status();
        if (status == 400 || status == 404) {
            return new CityNotFoundException();
        }
        if (status == 429 || status >= 500) {
            log.warn("Geocoding API returned {} for [{}], retrying", status, methodKey);
            return new RetryableException(
                    status,
                    "Geocoding API is unavailable",
                    response.request().httpMethod(),
                    (Long) null,
                    response.request()
            );
        }
        return defaultErrorDecoder.decode(methodKey, response);
    }
}
