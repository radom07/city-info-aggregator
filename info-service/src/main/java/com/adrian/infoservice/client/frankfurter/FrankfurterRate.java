package com.adrian.infoservice.client.frankfurter;

import java.math.BigDecimal;

public record FrankfurterRate(
        String date,
        String base,
        String quote,
        BigDecimal rate
) {
}
