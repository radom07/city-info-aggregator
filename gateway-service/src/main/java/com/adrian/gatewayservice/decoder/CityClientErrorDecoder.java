package com.adrian.gatewayservice.decoder;

import com.adrian.gatewayservice.exception.CityNotFoundException;
import feign.Response;
import feign.codec.ErrorDecoder;

public class CityClientErrorDecoder implements ErrorDecoder {

    private final ErrorDecoder defaultErrorDecoder = new Default();

    @Override
    public Exception decode(String methodKey, Response response) {
        if (response.status() == 404) {
            return new CityNotFoundException();
        }
        return defaultErrorDecoder.decode(methodKey, response);
    }
}
