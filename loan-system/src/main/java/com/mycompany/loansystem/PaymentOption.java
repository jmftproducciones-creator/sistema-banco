package com.mycompany.loansystem;

import java.util.Collections;
import java.util.List;

public class PaymentOption {
    private final String name;
    private final String description;
    private final List<PaymentInstallment> installments;
    private final List<String[]> detailRows;

    public PaymentOption(String name, String description, List<PaymentInstallment> installments) {
        this(name, description, installments, Collections.emptyList());
    }

    public PaymentOption(String name, String description, List<PaymentInstallment> installments, List<String[]> detailRows) {
        this.name = name;
        this.description = description;
        this.installments = installments;
        this.detailRows = detailRows;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public List<PaymentInstallment> getInstallments() {
        return installments;
    }

    public List<String[]> getDetailRows() {
        return detailRows;
    }

    public boolean hasDetailRows() {
        return !detailRows.isEmpty();
    }

    public double getTotalInterest() {
        return installments.stream().mapToDouble(PaymentInstallment::getInterest).sum();
    }

    public double getTotalPayment() {
        return installments.stream().mapToDouble(PaymentInstallment::getPayment).sum();
    }
}
