package com.americanworx.toolsworx_backend.services.rates;

import com.americanworx.toolsworx_backend.services.rates.CryptoRateService.CryptoRateSnapshot;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;

@Component
public class RatePollingService {

    private static final Logger logger = LoggerFactory.getLogger(RatePollingService.class);

    private final CurrencyRateService currencyRateService;
    private final CryptoRateService cryptoRateService;
    private final RateSnapshotCache snapshotCache;
    private final SimpMessagingTemplate messagingTemplate;


    public RatePollingService(CurrencyRateService currencyRateService,
                              CryptoRateService cryptoRateService,
                              RateSnapshotCache snapshotCache,
                              SimpMessagingTemplate messagingTemplate) {
        this.currencyRateService = currencyRateService;
        this.cryptoRateService = cryptoRateService;
        this.snapshotCache = snapshotCache;
        this.messagingTemplate = messagingTemplate;
    }

    @PostConstruct
    public void init() {
        refreshCurrency();
        refreshCrypto();
    }

    @Scheduled(fixedDelayString = "${toolsworx.currency.refresh-ms:1800000}")
    public void refreshCurrency() {
        try {
            CurrencyRateSnapshot snapshot = currencyRateService.fetchSnapshot();
            snapshotCache.setCurrencySnapshot(snapshot);
            messagingTemplate.convertAndSend("/topic/rates/currency", snapshot);
            logger.debug("Published currency snapshot with {} rates", snapshot.rates().size());
        } catch (Exception ex) {
            logger.warn("Unable to refresh currency rates", ex);
        }
    }

    @Scheduled(fixedDelayString = "${toolsworx.crypto.refresh-ms:600000}")
    public void refreshCrypto() {
        try {
            CryptoRateSnapshot snapshot = cryptoRateService.fetchSnapshot();
            snapshotCache.setCryptoSnapshot(snapshot);
            messagingTemplate.convertAndSend("/topic/rates/crypto", snapshot);
            logger.debug("Published crypto snapshot with {} prices", snapshot.prices().size());
        } catch (Exception ex) {
            logger.warn("Unable to refresh crypto prices", ex);
        }
    }
}
