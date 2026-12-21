package com.adrian.infoservice.fallback;

import com.adrian.infoservice.client.frankfurter.FrankfurterClient;
import com.adrian.infoservice.exception.CurrencyNotSupportedException;
import com.adrian.infoservice.exception.FrankfurterUnavailableException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.openfeign.FallbackFactory;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class FrankfurterClientFallbackFactory implements FallbackFactory<FrankfurterClient> {
    @Override
    public FrankfurterClient create(Throwable cause) {
        return (base, quotes) -> {
            if (cause instanceof CurrencyNotSupportedException ex) {
                throw ex;
            }
            log.warn("Fallback triggered for currency \"{}\" due to: {}", base, cause.getMessage());
            throw new FrankfurterUnavailableException(cause);
        };
    }
}
