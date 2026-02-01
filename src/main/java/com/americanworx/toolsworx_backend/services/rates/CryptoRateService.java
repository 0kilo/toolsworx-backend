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
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class CryptoRateService {

    private static final Logger LOGGER = LoggerFactory.getLogger(CryptoRateService.class);

    private final RestTemplate restTemplate;
    private final String geckoUrl;
    private final List<String> ids;
    private final Map<String, String> symbolMap = Map.ofEntries(
            Map.entry("bitcoin", "BTC"),
            Map.entry("ethereum", "ETH"),
            Map.entry("binancecoin", "BNB"),
            Map.entry("ripple", "XRP"),
            Map.entry("cardano", "ADA"),
            Map.entry("dogecoin", "DOGE"),
            Map.entry("solana", "SOL"),
            Map.entry("tether", "USDT"),
            Map.entry("usd-coin", "USDC"),
            Map.entry("tron", "TRX")
    );

    public CryptoRateService(RestTemplate restTemplate,
                             @Value("${toolsworx.crypto.gecko.url}") String geckoUrl,
                             @Value("${toolsworx.crypto.gecko.ids}") String ids) {
        this.restTemplate = restTemplate;
        this.geckoUrl = geckoUrl;
        if (!StringUtils.hasText(ids)) {
            this.ids = List.of();
        } else {
            this.ids = Arrays.stream(ids.split(","))
                    .map(String::trim)
                    .filter(StringUtils::hasText)
                    .map(String::toLowerCase)
                    .toList();
        }
    }

    public CryptoRateSnapshot fetchSnapshot() {
        if (ids.isEmpty()) {
            return new CryptoRateSnapshot(Map.of(), List.of());
        }
        String joined = String.join(",", ids);
        String url = UriComponentsBuilder.fromUriString(geckoUrl)
                .queryParam("ids", joined)
                .queryParam("vs_currencies", "usd")
                .queryParam("include_market_cap", "false")
                .queryParam("include_24hr_vol", "false")
                .queryParam("include_24hr_change", "false")
                .build()
                .toString();
        LOGGER.debug("Querying Crypto rates from {}", url);
        @SuppressWarnings("unchecked")
        Map<String, Map<String, Number>> response = (Map<String, Map<String, Number>>) restTemplate.getForObject(url, LinkedHashMap.class);
        if (response == null) {
            LOGGER.warn("Crypto rate API returned no data for ids {}", joined);
            return new CryptoRateSnapshot(Map.of(), List.of());
        }
        long timestamp = Instant.now().toEpochMilli();
        Map<String, CryptoGeckoEntry> geckoPrices = new LinkedHashMap<>();
        List<CryptoPrice> prices = new ArrayList<>();
        response.forEach((id, values) -> {
            if (values == null) {
                return;
            }
            Number usd = values.get("usd");
            Number lastUpdated = values.get("last_updated_at");
            if (usd == null) {
                return;
            }
            long lastUpdatedAt = lastUpdated != null ? lastUpdated.longValue() : timestamp / 1000;
            double price = usd.doubleValue();
            geckoPrices.put(id, new CryptoGeckoEntry(price, lastUpdatedAt));
            prices.add(new CryptoPrice(id,
                    symbolMap.getOrDefault(id, id.substring(0, Math.min(id.length(), 3)).toUpperCase()),
                    price,
                    lastUpdatedAt));
        });
        LOGGER.info("Fetched {} crypto prices", prices.size());
        return new CryptoRateSnapshot(geckoPrices, prices);
    }

    public record CryptoGeckoEntry(double usd, @JsonProperty("last_updated_at") long lastUpdatedAt) {}

    public record CryptoRateSnapshot(Map<String, CryptoGeckoEntry> geckoPrices, List<CryptoPrice> prices) {}
}
