package com.americanworx.toolsworx_backend.services.turnstile;

import java.util.Collections;
import java.util.List;

public class TurnstileVerificationException extends RuntimeException {

    private final List<String> codes;

    public TurnstileVerificationException(String message) {
        super(message);
        this.codes = Collections.emptyList();
    }

    public TurnstileVerificationException(String message, Throwable cause) {
        super(message, cause);
        this.codes = Collections.emptyList();
    }

    public TurnstileVerificationException(String message, List<String> codes) {
        super(message);
        this.codes = codes == null ? Collections.emptyList() : codes;
    }

    public List<String> getCodes() {
        return codes;
    }
}
