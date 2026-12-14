package com.thaloz.job019;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatNullPointerException;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;

class PaymentTest {

    private static final BigDecimal TEN = new BigDecimal("10.00");

    @Test
    void createsValidPayment() {
        Payment payment = new Payment("P1", TEN, "USD", PaymentStatusEnum.SUCCESS);

        assertThat(payment.id()).isEqualTo("P1");
        assertThat(payment.amount()).isEqualTo(TEN);
        assertThat(payment.currency()).isEqualTo("USD");
        assertThat(payment.status()).isEqualTo(PaymentStatusEnum.SUCCESS);
    }

    @Test
    void acceptsZeroAmount() {
        assertThat(new Payment("P1", BigDecimal.ZERO, "USD", PaymentStatusEnum.PENDING).amount())
                .isZero();
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   "})
    void rejectsBlankId(String id) {
        assertThatIllegalArgumentException()
                .isThrownBy(() -> new Payment(id, TEN, "USD", PaymentStatusEnum.SUCCESS))
                .withMessageContaining("id");
    }

    @Test
    void rejectsNullAmount() {
        assertThatNullPointerException()
                .isThrownBy(() -> new Payment("P1", null, "USD", PaymentStatusEnum.SUCCESS))
                .withMessageContaining("amount");
    }

    @Test
    void rejectsNegativeAmount() {
        assertThatIllegalArgumentException()
                .isThrownBy(() -> new Payment("P1", new BigDecimal("-0.01"), "USD", PaymentStatusEnum.SUCCESS))
                .withMessageContaining("amount");
    }

    @Test
    void rejectsNullCurrency() {
        assertThatNullPointerException()
                .isThrownBy(() -> new Payment("P1", TEN, null, PaymentStatusEnum.SUCCESS))
                .withMessageContaining("currency");
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "R$", "usd", "XYZ", "US"})
    void rejectsInvalidCurrencyCode(String currency) {
        assertThatIllegalArgumentException()
                .isThrownBy(() -> new Payment("P1", TEN, currency, PaymentStatusEnum.SUCCESS))
                .withMessageContaining("ISO 4217");
    }

    @Test
    void rejectsNullStatus() {
        assertThatNullPointerException()
                .isThrownBy(() -> new Payment("P1", TEN, "USD", null))
                .withMessageContaining("status");
    }
}
