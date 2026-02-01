package com.americanworx.toolsworx_backend.services.rates;

import com.fasterxml.jackson.annotation.JsonProperty;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import java.time.Instant;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class CurrencyRateService {

    private static final Logger LOGGER = LoggerFactory.getLogger(CurrencyRateService.class);

    private final RestTemplate restTemplate;
    private final String baseCurrency;
    private final String apiUrl;

    public CurrencyRateService(RestTemplate restTemplate,
                               @Value("${toolsworx.currency.base:USD}") String baseCurrency,
                               @Value("${toolsworx.currency.url:https://api.exchangerate-api.com/v4/latest}") String apiUrl) {
        this.restTemplate = restTemplate;
        this.baseCurrency = baseCurrency.toUpperCase(Locale.ROOT);
        this.apiUrl = apiUrl.endsWith("/") ? apiUrl : apiUrl + "/";
    }

    public CurrencyRateSnapshot fetchSnapshot() {
        String url = buildUrl();
        LOGGER.debug("Fetching currency rates from {}", url);
        CurrencyApiResponse response = restTemplate.getForObject(url, CurrencyApiResponse.class);
        final long nowSeconds = Instant.now().getEpochSecond();
        if (response == null || response.rates == null) {
            LOGGER.warn("Currency rate API returned empty response");
            return new CurrencyRateSnapshot(baseCurrency, nowSeconds, Collections.emptyMap(), Collections.emptyList());
        }
        final long timestamp = response.timeLastUpdated != null ? response.timeLastUpdated : nowSeconds;
        Map<String, Double> conversionRates = Collections.unmodifiableMap(
                response.rates.entrySet().stream()
                        .filter(entry -> StringUtils.hasText(entry.getKey()) && entry.getValue() != null)
                        .collect(Collectors.toMap(
                                entry -> entry.getKey().toUpperCase(Locale.ROOT),
                                Map.Entry::getValue,
                                (existing, replacement) -> existing
                        ))
        );
        List<CurrencyRate> rates = conversionRates.entrySet().stream()
                .map(entry -> new CurrencyRate(entry.getKey(), entry.getValue(), response.base != null ? response.base : baseCurrency, timestamp))
                .toList();
        LOGGER.info("Fetched {} currency rates", conversionRates.size());
        return new CurrencyRateSnapshot(response.base != null ? response.base : baseCurrency, timestamp, conversionRates, rates);
    }

    private String buildUrl() {
        return UriComponentsBuilder.fromUriString(apiUrl + baseCurrency)
                .build()
                .toString();
    }

    private static final class CurrencyApiResponse {
        private String base;
        private Long timeLastUpdated;
        private Map<String, Double> rates;

        @JsonProperty("time_last_updated")
        public void setTimeLastUpdated(Long timeLastUpdated) {
            this.timeLastUpdated = timeLastUpdated;
        }
    }
}
