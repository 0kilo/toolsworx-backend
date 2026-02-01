package com.americanworx.toolsworx_backend.services.rates;

public record CurrencyRate(String currency, double price, String base, long timestamp) {
}
