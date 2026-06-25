package com.mycompany.loansystem;

public class PaymentInstallment {
    private final int period;
    private final double interest;
    private final double payment;
    private final double amortization;
    private final double remainingBalance;

    public PaymentInstallment(int period, double interest, double payment, double amortization, double remainingBalance) {
        this.period = period;
        this.interest = interest;
        this.payment = payment;
        this.amortization = amortization;
        this.remainingBalance = remainingBalance;
    }

    public int getPeriod() {
        return period;
    }

    public double getInterest() {
        return interest;
    }

    public double getPayment() {
        return payment;
    }

    public double getAmortization() {
        return amortization;
    }

    public double getRemainingBalance() {
        return remainingBalance;
    }
}
