package com.thaloz.job019;

import java.math.BigDecimal;
import java.util.Currency;
import java.util.Objects;

/**
 * Immutable payment. Values are validated on creation, so an invalid payment can never exist.
 *
 * @param id       payment identifier, not blank
 * @param amount   payment amount, not null and not negative
 * @param currency ISO 4217 currency code, e.g. "USD"
 * @param status   payment status, not null
 */
public record Payment(String id, BigDecimal amount, String currency, PaymentStatusEnum status) {

    public Payment {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("id must not be blank");
        }
        Objects.requireNonNull(amount, "amount must not be null");
        if (amount.signum() < 0) {
            throw new IllegalArgumentException("amount must not be negative: " + amount);
        }
        Objects.requireNonNull(currency, "currency must not be null");
        try {
            Currency.getInstance(currency);
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("currency must be a valid ISO 4217 code: " + currency, e);
        }
        Objects.requireNonNull(status, "status must not be null");
    }
}
