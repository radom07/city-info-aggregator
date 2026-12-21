package com.adrian.infoservice.client.frankfurter;

import com.adrian.infoservice.config.FrankfurterClientConfiguration;
import com.adrian.infoservice.fallback.FrankfurterClientFallbackFactory;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@FeignClient(
        name = "frankfurter",
        configuration = FrankfurterClientConfiguration.class,
        fallbackFactory = FrankfurterClientFallbackFactory.class
)
public interface FrankfurterClient {

    @GetMapping("/rates")
    List<FrankfurterRate> getRates(@RequestParam("base") String base,
                                   @RequestParam("quotes") String quotes);
}
