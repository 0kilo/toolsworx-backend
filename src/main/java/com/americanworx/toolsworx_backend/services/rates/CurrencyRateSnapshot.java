package com.americanworx.toolsworx_backend.services.rates;

import java.util.List;
import java.util.Map;

public record CurrencyRateSnapshot(String base,
                                   long timestamp,
                                   Map<String, Double> conversionRates,
                                   List<CurrencyRate> rates) {}
