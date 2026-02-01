package com.americanworx.toolsworx_backend.services.rates;

import org.springframework.stereotype.Component;

import com.americanworx.toolsworx_backend.services.rates.CryptoRateService.CryptoRateSnapshot;

import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicReference;

@Component
public class RateSnapshotCache {

    private final AtomicReference<CurrencyRateSnapshot> currencySnapshot = new AtomicReference<>(
            new CurrencyRateSnapshot("USD", 0L, Map.of(), List.of())
    );
    private final AtomicReference<CryptoRateSnapshot> cryptoSnapshot = new AtomicReference<>(
            new CryptoRateSnapshot(Map.of(), List.of())
    );

    public CurrencyRateSnapshot getCurrencySnapshot() {
        return currencySnapshot.get();
    }

    public void setCurrencySnapshot(CurrencyRateSnapshot snapshot) {
        if (snapshot != null) {
            currencySnapshot.set(snapshot);
        }
    }

    public CryptoRateSnapshot getCryptoSnapshot() {
        return cryptoSnapshot.get();
    }

    public void setCryptoSnapshot(CryptoRateSnapshot snapshot) {
        if (snapshot != null) {
            cryptoSnapshot.set(snapshot);
        }
    }
}
