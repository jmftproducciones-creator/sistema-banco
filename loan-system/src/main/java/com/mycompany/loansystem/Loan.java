package com.mycompany.loansystem;

import java.io.Serializable;
import java.time.LocalDateTime;

public class Loan implements Serializable {
    private static final long serialVersionUID = 1L;

    private final int id;
    private final int userId;
    private final Integer clientId;
    private final String productType;
    private final String requesterName;
    private final String requesterUsername;
    private final double amount;
    private final double interestRate;
    private final int termMonths;
    private String status;
    private final LocalDateTime requestDate;
    private LocalDateTime approvalDate;

    public Loan(
            int id,
            int userId,
            Integer clientId,
            String productType,
            String requesterName,
            String requesterUsername,
            double amount,
            double interestRate,
            int termMonths) {
        this(id, userId, clientId, productType, requesterName, requesterUsername, amount, interestRate, termMonths, "pending", LocalDateTime.now(), null);
    }

    public Loan(
            int id,
            int userId,
            Integer clientId,
            String productType,
            String requesterName,
            String requesterUsername,
            double amount,
            double interestRate,
            int termMonths,
            String status,
            LocalDateTime requestDate,
            LocalDateTime approvalDate) {
        this.id = id;
        this.userId = userId;
        this.clientId = clientId;
        this.productType = productType;
        this.requesterName = requesterName;
        this.requesterUsername = requesterUsername;
        this.amount = amount;
        this.interestRate = interestRate;
        this.termMonths = termMonths;
        this.status = status;
        this.requestDate = requestDate;
        this.approvalDate = approvalDate;
    }

    public int getId() {
        return id;
    }

    public int getUserId() {
        return userId;
    }

    public Integer getClientId() {
        return clientId;
    }

    public String getProductType() {
        return productType == null ? "Prestamo" : productType;
    }

    public String getRequesterName() {
        return requesterName == null ? "Usuario #" + userId : requesterName;
    }

    public String getRequesterUsername() {
        return requesterUsername == null ? "user" + userId : requesterUsername;
    }

    public double getAmount() {
        return amount;
    }

    public double getInterestRate() {
        return interestRate;
    }

    public int getTermMonths() {
        return termMonths;
    }

    public String getStatus() {
        return status;
    }

    public LocalDateTime getRequestDate() {
        return requestDate;
    }

    public LocalDateTime getApprovalDate() {
        return approvalDate;
    }

    public boolean hasClientLinked() {
        return clientId != null;
    }

    public void updateStatus(String status) {
        this.status = status;
        this.approvalDate = LocalDateTime.now();
    }
}
