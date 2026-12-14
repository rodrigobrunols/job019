package com.thaloz.job019;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.Currency;
import java.util.List;
import java.util.Map;

import static com.thaloz.job019.PaymentStatusEnum.FAILED;
import static com.thaloz.job019.PaymentStatusEnum.PENDING;
import static com.thaloz.job019.PaymentStatusEnum.SUCCESS;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;
import static org.assertj.core.api.Assertions.assertThatNullPointerException;

class PaymentProcessorTest {

    private static final Currency USD = Currency.getInstance("USD");
    private static final Currency EUR = Currency.getInstance("EUR");

    private PaymentProcessor processor;

    @BeforeEach
    void setUp() {
        processor = new PaymentProcessor();
    }

    private static Payment payment(String id, String amount, String currency, PaymentStatusEnum status) {
        return new Payment(id, new BigDecimal(amount), currency, status);
    }

    @Test
    void addAndGetAllReturnsPaymentsInInsertionOrder() {
        Payment p1 = payment("P1", "10.00", "USD", SUCCESS);
        Payment p2 = payment("P2", "20.00", "EUR", FAILED);

        assertThat(processor.addPayment(p1)).isTrue();
        assertThat(processor.addPayment(p2)).isTrue();

        assertThat(processor.getAllPayments()).containsExactly(p1, p2);
    }

    @Test
    void getAllReturnsDefensiveCopy() {
        processor.addPayment(payment("P1", "10.00", "USD", SUCCESS));

        List<Payment> copy = processor.getAllPayments();
        copy.clear();

        assertThat(processor.getAllPayments()).hasSize(1);
    }

    @Test
    void addRejectsNull() {
        assertThatNullPointerException().isThrownBy(() -> processor.addPayment(null));
    }

    @Test
    void filtersByStatus() {
        Payment ok1 = payment("P1", "10.00", "USD", SUCCESS);
        Payment failed = payment("P2", "20.00", "USD", FAILED);
        Payment ok2 = payment("P3", "30.00", "EUR", SUCCESS);
        List.of(ok1, failed, ok2).forEach(processor::addPayment);

        assertThat(processor.getPaymentsByStatus(SUCCESS)).containsExactly(ok1, ok2);
        assertThat(processor.getPaymentsByStatus(FAILED)).containsExactly(failed);
        assertThat(processor.getPaymentsByStatus(PENDING)).isEmpty();
    }

    @Test
    void statsAreCalculatedPerCurrencyWithoutMixingAmounts() {
        processor.addPayment(payment("P1", "100.00", "USD", SUCCESS));
        processor.addPayment(payment("P2", "50.00", "USD", SUCCESS));
        processor.addPayment(payment("P3", "999.99", "USD", FAILED));
        processor.addPayment(payment("P4", "10.00", "USD", PENDING));
        processor.addPayment(payment("P5", "20.00", "EUR", SUCCESS));

        Map<Currency, PaymentStats> stats = processor.calculateStatisticsByCurrency();

        assertThat(stats).containsOnlyKeys(EUR, USD);
        assertThat(stats.get(USD)).isEqualTo(new PaymentStats(4, 2, new BigDecimal("150.00"), new BigDecimal("75.00")));
        assertThat(stats.get(EUR)).isEqualTo(new PaymentStats(1, 1, new BigDecimal("20.00"), new BigDecimal("20.00")));
    }

    @Test
    void statsAreOrderedByCurrencyCode() {
        processor.addPayment(payment("P1", "1.00", "USD", SUCCESS));
        processor.addPayment(payment("P2", "1.00", "BRL", SUCCESS));
        processor.addPayment(payment("P3", "1.00", "EUR", SUCCESS));

        assertThat(processor.calculateStatisticsByCurrency().keySet())
                .extracting(Currency::getCurrencyCode)
                .containsExactly("BRL", "EUR", "USD");
    }

    @Test
    void averageIsRoundedHalfEvenToTwoDecimals() {
        // 0.05 / 2 = 0.025 -> HALF_EVEN arredonda para 0.02 (HALF_UP daria 0.03)
        processor.addPayment(payment("P1", "0.01", "USD", SUCCESS));
        processor.addPayment(payment("P2", "0.04", "USD", SUCCESS));
        // 0.07 / 2 = 0.035 -> 0.04
        processor.addPayment(payment("P3", "0.03", "EUR", SUCCESS));
        processor.addPayment(payment("P4", "0.04", "EUR", SUCCESS));
        // 10.00 / 3 = 3.333... -> 3.33
        processor.addPayment(payment("P5", "10.00", "GBP", SUCCESS));
        processor.addPayment(payment("P6", "0.00", "GBP", SUCCESS));
        processor.addPayment(payment("P7", "0.00", "GBP", SUCCESS));

        Map<Currency, PaymentStats> stats = processor.calculateStatisticsByCurrency();

        assertThat(stats.get(USD).averageAmount()).isEqualTo(new BigDecimal("0.02"));
        assertThat(stats.get(EUR).averageAmount()).isEqualTo(new BigDecimal("0.04"));
        assertThat(stats.get(Currency.getInstance("GBP")).averageAmount()).isEqualTo(new BigDecimal("3.33"));
    }

    @Test
    void currencyWithNoSuccessfulPaymentsHasZeroTotalsAndAverage() {
        processor.addPayment(payment("P1", "10.00", "USD", FAILED));
        processor.addPayment(payment("P2", "20.00", "USD", PENDING));

        PaymentStats usd = processor.calculateStatisticsByCurrency().get(USD);

        assertThat(usd.totalCount()).isEqualTo(2);
        assertThat(usd.successCount()).isZero();
        assertThat(usd.totalAmount()).isEqualByComparingTo(BigDecimal.ZERO);
        assertThat(usd.averageAmount()).isEqualTo(new BigDecimal("0.00"));
    }

    @Test
    void emptyProcessorReturnsEmptyResults() {
        assertThat(processor.getAllPayments()).isEmpty();
        assertThat(processor.getPaymentsByStatus(SUCCESS)).isEmpty();
        assertThat(processor.calculateStatisticsByCurrency()).isEmpty();
        assertThat(processor.getPaymentsSortedByAmountDesc()).isEmpty();
    }

    @Test
    void sortsByAmountDescending() {
        Payment small = payment("P1", "9.99", "USD", SUCCESS);
        Payment large = payment("P2", "100.00", "USD", FAILED);
        Payment medium = payment("P3", "10.5", "USD", PENDING);
        List.of(small, large, medium).forEach(processor::addPayment);

        assertThat(processor.getPaymentsSortedByAmountDesc()).containsExactly(large, medium, small);
    }

    @Test
    void invalidPaymentValuesThrowBeforeReachingTheProcessor() {
        assertThatIllegalArgumentException().isThrownBy(() -> payment(" ", "1.00", "USD", SUCCESS));
        assertThatIllegalArgumentException().isThrownBy(() -> payment("P1", "-1.00", "USD", SUCCESS));
        assertThatIllegalArgumentException().isThrownBy(() -> payment("P1", "1.00", "R$", SUCCESS));
        assertThatNullPointerException().isThrownBy(() -> new Payment("P1", BigDecimal.ONE, "USD", null));

        assertThat(processor.getAllPayments()).isEmpty();
    }
}
