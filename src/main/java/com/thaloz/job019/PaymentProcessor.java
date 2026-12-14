package com.thaloz.job019;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
import java.util.stream.Collectors;

public class PaymentProcessor {

    private final List<Payment> payments;

    public PaymentProcessor() {
        this.payments = new ArrayList<Payment>();
    }

    public boolean addPayment(Payment payment) {
        return this.payments.add(Objects.requireNonNull(payment, "payment must not be null"));
    }

    public List<Payment> getAllPayments() {
        return new ArrayList<>(this.payments);
    }

    public List<Payment> getPaymentByStatus(PaymentStatusEnum status) {
        return payments.stream().filter(p -> p.status().equals(status))
                .collect(Collectors.toList());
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

    private static PaymentStats toStats(List<Payment> payments) {
        List<BigDecimal> successAmounts = payments.stream()
                .filter(p -> p.status() == PaymentStatusEnum.SUCCESS)
                .map(Payment::amount)
                .toList();

        BigDecimal totalAmount = successAmounts.stream().reduce(BigDecimal.ZERO, BigDecimal::add);
        // Sem pagamentos SUCCESS: media 0.00, sem divisao por zero
        BigDecimal averageAmount = successAmounts.isEmpty()
                ? BigDecimal.ZERO.setScale(2)
                : totalAmount.divide(BigDecimal.valueOf(successAmounts.size()), 2, RoundingMode.HALF_EVEN);

        return new PaymentStats(payments.size(), successAmounts.size(), totalAmount, averageAmount);
    }

    public List<Payment> getPaymentsSortByAmountDesc() {
        return payments.stream().sorted(Comparator
                        .comparing(Payment::amount).reversed())
                .collect(Collectors.toList());
    }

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


//    public Integer getNumberOfPayments() {
//        return this.payments.size();
//    }
//
//    public Double getTotalAmountPayments() {
//        return payments.stream().map(Payment::amount).reduce(0.0, Double::sum);
//    }
//
//    public Double totalAmountSuccessfulPayments() {
//        return payments.stream().filter(p -> PaymentStatusEnum.SUCCESS.equals(p.status())).
//                map(Payment::amount).reduce(0.0, Double::sum);
//    }
//
//    public Double averageAmountOfSuccessfulPayments() {
//        Double total = payments.stream().filter(p -> PaymentStatusEnum.SUCCESS.equals(p.status())).
//                map(Payment::amount).reduce(0.0, Double::sum);
//
//        return total / this.payments.size();
//    }


//    public static void main(String[] args) {
//
//        PaymentProcessor paymentProcessor = new PaymentProcessor();
//        paymentProcessor.addPayment(new Payment("1", 100.0, "R$", PaymentStatusEnum.SUCCESS));
//        paymentProcessor.addPayment(new Payment("2", 100.0, "R$", PaymentStatusEnum.SUCCESS));
//        paymentProcessor.addPayment(new Payment("1", 100.0, "R$", PaymentStatusEnum.SUCCESS));
//        System.out.println(paymentProcessor.getNumberOfPayments());
//        System.out.println(paymentProcessor.getTotalAmountPayments());
//        System.out.println(paymentProcessor.totalAmountSuccessfulPayments());
//        System.out.println(paymentProcessor.averageAmountOfSuccessfulPayments());
//
//    }

}
