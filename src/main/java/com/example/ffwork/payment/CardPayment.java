package com.example.ffwork.payment;

import com.example.ffwork.money.Money;

public class CardPayment extends Payment{

    private final String last4Digit;

    public CardPayment(Money amount, String paymentId, String last4Digit) {
        super(amount, paymentId);
        if (last4Digit == null || !last4Digit.matches("\\d{4}")) {
            throw new IllegalArgumentException("Invalid card format. Must be exactly 4 digits.");
        }
        this.last4Digit = last4Digit;
    }
    public String getLast4Digit() {
        return last4Digit;
    }
    @Override
    public void capture() {
        setStatus(PaymentStatus.CAPTURED);
    }
}
