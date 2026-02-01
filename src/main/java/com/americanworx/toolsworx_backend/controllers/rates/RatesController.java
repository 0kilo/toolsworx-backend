package com.americanworx.toolsworx_backend.controllers.rates;

import com.americanworx.toolsworx_backend.services.rates.CurrencyRate;
import com.americanworx.toolsworx_backend.services.rates.CurrencyRateService;
import com.americanworx.toolsworx_backend.services.rates.CurrencyRateSnapshot;
import com.americanworx.toolsworx_backend.services.rates.CryptoPrice;
import com.americanworx.toolsworx_backend.services.rates.CryptoRateService;
import com.americanworx.toolsworx_backend.services.rates.RateSnapshotCache;
import com.fasterxml.jackson.annotation.JsonProperty;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@CrossOrigin(origins = "https://toolsworx.com,https://www.toolsworx.com,http://localhost:3000", maxAge = 3600)

@RestController
@RequestMapping("/api/rates")
public class RatesController {
    private static final Logger logger = LoggerFactory.getLogger(RatesController.class);

    private final CurrencyRateService currencyRateService;
    private final CryptoRateService cryptoRateService;
    private final RateSnapshotCache snapshotCache;

    public RatesController(CurrencyRateService currencyRateService,
                           CryptoRateService cryptoRateService,
                           RateSnapshotCache snapshotCache) {
        this.currencyRateService = currencyRateService;
        this.cryptoRateService = cryptoRateService;
        this.snapshotCache = snapshotCache;
    }

    @GetMapping("/currency")
    public CurrencyRatesResponse currency() {
        logger.info("Serving currency rates");
        CurrencyRateSnapshot snapshot = snapshotCache.getCurrencySnapshot();
        if (snapshot == null || snapshot.rates().isEmpty()) {
            snapshot = currencyRateService.fetchSnapshot();
            snapshotCache.setCurrencySnapshot(snapshot);
        }
        return new CurrencyRatesResponse(
                true,
                snapshot.rates().size(),
                snapshot.base(),
                snapshot.timestamp(),
                snapshot.conversionRates(),
                snapshot.rates()
        );
    }

    @GetMapping("/crypto")
    public CryptoRatesResponse crypto() {
        logger.info("Serving crypto rates");
        var snapshot = snapshotCache.getCryptoSnapshot();
        if (snapshot == null || snapshot.prices().isEmpty()) {
            snapshot = cryptoRateService.fetchSnapshot();
            snapshotCache.setCryptoSnapshot(snapshot);
        }
        return new CryptoRatesResponse(true, snapshot.prices().size(), snapshot.geckoPrices(), snapshot.prices());
    }

    public record CurrencyRatesResponse(boolean success,
                                        int count,
                                        @JsonProperty("base_code") String baseCode,
                                        @JsonProperty("time_last_update_unix") long timeLastUpdateUnix,
                                        @JsonProperty("conversion_rates") Map<String, Double> conversionRates,
                                        List<CurrencyRate> rates) {}

    public record CryptoRatesResponse(boolean success,
                                      int count,
                                      @JsonProperty("gecko_prices") Map<String, CryptoRateService.CryptoGeckoEntry> geckoPrices,
                                      List<CryptoPrice> prices) {}
}
