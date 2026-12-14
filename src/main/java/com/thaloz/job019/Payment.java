package com.thaloz.job019;

import java.math.BigDecimal;

public class Payment {

    private String id;
    private BigDecimal amount;
    private String currency;
    private PaymentStatusEnum status;

    public Payment(String id, BigDecimal amount, String currency, PaymentStatusEnum status) {
        this.id = id;
        this.amount = amount;
        this.currency = currency;
        this.status = status;
    }

    public Payment() {
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public String getCurrency() {
        return currency;
    }

    public void setCurrency(String currency) {
        this.currency = currency;
    }

    public PaymentStatusEnum getStatus() {
        return status;
    }

    public void setStatus(PaymentStatusEnum status) {
        this.status = status;
    }

    @Override
    public String toString() {
        return "Payment{" + "id='" + id + '\'' + ", amount=" + amount + ", currency='" + currency + '\'' + ", status=" + status + '}';
    }
}
