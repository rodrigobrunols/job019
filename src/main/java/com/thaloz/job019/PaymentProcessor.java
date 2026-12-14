package com.thaloz.job019;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Currency;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.TreeMap;
import java.util.stream.Collectors;

/**
 * In-memory payment processing: filters, per-currency statistics and sorting.
 */
public class PaymentProcessor {

    private final List<Payment> payments = new ArrayList<>();

    public boolean addPayment(Payment payment) {
        return payments.add(Objects.requireNonNull(payment, "payment must not be null"));
    }

    /** Returns a copy, so callers cannot change the internal list. */
    public List<Payment> getAllPayments() {
        return new ArrayList<>(payments);
    }

    public List<Payment> getPaymentsByStatus(PaymentStatusEnum status) {
        return payments.stream()
                .filter(p -> p.status() == status)
                .toList();
    }

    /**
     * Statistics per currency. Amounts in different currencies are never added together.
     *
     * @return one {@link PaymentStats} per currency, ordered by currency code
     */
    public Map<Currency, PaymentStats> calculateStatisticsByCurrency() {
        Map<Currency, PaymentStats> stats = payments.stream()
                .collect(Collectors.groupingBy(
                        p -> Currency.getInstance(p.currency()),
                        () -> new TreeMap<>(Comparator.comparing(Currency::getCurrencyCode)),
                        Collectors.collectingAndThen(Collectors.toList(), PaymentProcessor::toStats)));
        return Collections.unmodifiableMap(stats);
    }

    /** Sorted by amount, highest first. Amounts are compared as numbers, across currencies. */
    public List<Payment> getPaymentsSortedByAmountDesc() {
        return payments.stream()
                .sorted(Comparator.comparing(Payment::amount).reversed())
                .toList();
    }

    /**
     * Simulation only: processes each payment on the common fork-join pool and prints the thread name.
     * Real money movement needs idempotency keys (so a retry never charges twice) and a queue for
     * retries, instead of fire-and-forget parallel work.
     */
    public void processPaymentParallel() {
        payments.parallelStream().forEach(p -> {
            try {
                Thread.sleep(10);
                System.out.println("Processed in parallel: " + p.id() + " by " + Thread.currentThread().getName());
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        });
    }

    private static PaymentStats toStats(List<Payment> payments) {
        List<BigDecimal> successAmounts = payments.stream()
                .filter(p -> p.status() == PaymentStatusEnum.SUCCESS)
                .map(Payment::amount)
                .toList();

        // Sem pagamentos SUCCESS: total e media 0.00, sem divisao por zero
        if (successAmounts.isEmpty()) {
            BigDecimal zero = BigDecimal.ZERO.setScale(2);
            return new PaymentStats(payments.size(), 0, zero, zero);
        }

        BigDecimal totalAmount = successAmounts.stream().reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal averageAmount = totalAmount.divide(
                BigDecimal.valueOf(successAmounts.size()), 2, RoundingMode.HALF_EVEN);

        return new PaymentStats(payments.size(), successAmounts.size(), totalAmount, averageAmount);
    }
}
