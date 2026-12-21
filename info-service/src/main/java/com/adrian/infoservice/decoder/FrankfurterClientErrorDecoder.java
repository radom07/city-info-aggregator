package com.adrian.infoservice.decoder;

import com.adrian.infoservice.exception.CurrencyNotSupportedException;
import feign.Response;
import feign.RetryableException;
import feign.codec.ErrorDecoder;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class FrankfurterClientErrorDecoder implements ErrorDecoder {

    private final ErrorDecoder defaultErrorDecoder = new Default();

    @Override
    public Exception decode(String methodKey, Response response) {
        int status = response.status();
        if (status == 404 || status == 422) {
            return new CurrencyNotSupportedException();
        }
        if (status == 429 || status >= 500) {
            log.warn("Frankfurter returned {} for [{}], retrying", status, methodKey);
            return new RetryableException(
                    status,
                    "Frankfurter is unavailable",
                    response.request().httpMethod(),
                    (Long) null,
                    response.request()
            );
        }
        return defaultErrorDecoder.decode(methodKey, response);
    }
}
