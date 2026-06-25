package com.mycompany.loansystem;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public final class PaymentCalculator {
    public static final String PRODUCT_LOAN = "Prestamo";
    public static final String PRODUCT_FIXED_DEPOSIT = "Plazo fijo";

    private PaymentCalculator() {
    }

    public static List<PaymentOption> buildOptions(String productType, double amount, double interestRate, int termMonths) {
        List<PaymentOption> options = new ArrayList<>();
        if (PRODUCT_FIXED_DEPOSIT.equals(productType)) {
            options.add(buildFixedDepositOption(amount, interestRate, termMonths));
        } else {
            options.add(buildConstantAmortizationOption(amount, interestRate, termMonths));
            options.add(buildFixedInstallmentOption(amount, interestRate, termMonths));
        }
        return options;
    }

    private static PaymentOption buildFixedDepositOption(double amount, double interestRate, int termMonths) {
        int termDays = termMonths;
        double interest = (termDays * amount * interestRate) / (100.0 * 365.0);
        double totalWithdrawal = amount + interest;
        LocalDate withdrawalDate = LocalDate.now().plusDays(termDays);

        List<PaymentInstallment> installments = new ArrayList<>();
        installments.add(new PaymentInstallment(1, interest, totalWithdrawal, amount, 0));
        List<String[]> detailRows = new ArrayList<>();
        detailRows.add(new String[]{"Capital", String.valueOf(amount)});
        detailRows.add(new String[]{"Tiempo (dias)", String.valueOf(termDays)});
        detailRows.add(new String[]{"Tasa (%)", String.valueOf(interestRate)});
        detailRows.add(new String[]{"Intereses cobrados", String.valueOf(interest)});
        detailRows.add(new String[]{"Fecha de retiro", withdrawalDate.toString()});
        detailRows.add(new String[]{"Capital a retirar", String.valueOf(totalWithdrawal)});

        return new PaymentOption(
                "Plazo fijo",
                "Replica la primera hoja del Excel con interes simple diario y retiro al vencimiento.",
                installments,
                detailRows);
    }

    private static PaymentOption buildConstantAmortizationOption(double amount, double interestRate, int termMonths) {
        List<PaymentInstallment> installments = new ArrayList<>();
        double remainingBalance = amount;
        double amortization = amount / termMonths;

        for (int period = 1; period <= termMonths; period++) {
            double interest = remainingBalance * (interestRate / 100.0);
            double payment = interest + amortization;
            remainingBalance = Math.max(0, remainingBalance - amortization);
            installments.add(new PaymentInstallment(period, interest, payment, amortization, remainingBalance));
        }

        return new PaymentOption(
                "Amortizacion constante",
                "Replica la hoja del Excel con amortizacion fija y cuota variable.",
                installments);
    }

    private static PaymentOption buildFixedInstallmentOption(double amount, double interestRate, int termMonths) {
        List<PaymentInstallment> installments = new ArrayList<>();
        double remainingBalance = amount;
        double monthlyRate = (interestRate / 100.0) / 12.0;
        double payment = calculatePmt(monthlyRate, termMonths, amount);

        for (int period = 1; period <= termMonths; period++) {
            double interest = remainingBalance * monthlyRate;
            double amortization = payment - interest;
            remainingBalance = Math.max(0, remainingBalance - amortization);
            installments.add(new PaymentInstallment(period, interest, payment, amortization, remainingBalance));
        }

        return new PaymentOption(
                "Cuota fija",
                "Replica la hoja del Excel con la formula PMT y cuota constante.",
                installments);
    }

    private static double calculatePmt(double rate, int periods, double presentValue) {
        if (periods <= 0) {
            throw new IllegalArgumentException("El plazo debe ser mayor que cero.");
        }

        if (rate == 0) {
            return presentValue / periods;
        }

        double factor = Math.pow(1 + rate, periods);
        return (presentValue * rate * factor) / (factor - 1);
    }
}
