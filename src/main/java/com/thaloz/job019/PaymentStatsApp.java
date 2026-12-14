package com.thaloz.job019;

import java.math.BigDecimal;

public class PaymentStatsApp {

    public static void main(String[] args) {

        PaymentProcessor processor = new PaymentProcessor();

        processor.addPayment(new Payment("P001", new BigDecimal("150.50"), "USD", PaymentStatusEnum.SUCCESS));
        processor.addPayment(new Payment("P002", new BigDecimal("200.00"), "USD", PaymentStatusEnum.FAILED));
        processor.addPayment(new Payment("P003", new BigDecimal("50.25"), "EUR", PaymentStatusEnum.SUCCESS));
        processor.addPayment(new Payment("P004", new BigDecimal("300.75"), "GBP", PaymentStatusEnum.SUCCESS));
        processor.addPayment(new Payment("P005", new BigDecimal("10.00"), "USD", PaymentStatusEnum.PENDING));

        System.out.println("---- All Payments ----");
        processor.getAllPayments().forEach(System.out::println);
        System.out.println();

        System.out.println("---- Successful Payments ----");
        processor.getPaymentsByStatus(PaymentStatusEnum.SUCCESS).forEach(System.out::println);
        System.out.println();

        System.out.println("---- Payments Stats by Currency ----");
        processor.calculateStatisticsByCurrency().forEach((currency, stats) -> System.out.printf(
                "%s -> total: %d, successful: %d, total amount: %s, average amount: %s%n",
                currency.getCurrencyCode(), stats.totalCount(), stats.successCount(),
                stats.totalAmount(), stats.averageAmount()));
        System.out.println();
        System.out.println("---- Payments sorted by amount (descending) ----");
        processor.getPaymentsSortedByAmountDesc().forEach(System.out::println);
        System.out.println();

        System.out.println("---- Payments parallel processing simulation ----");
        processor.processPaymentParallel();


    }
}
