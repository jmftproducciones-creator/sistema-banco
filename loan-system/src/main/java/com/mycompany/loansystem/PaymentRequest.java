package com.mycompany.loansystem;

import java.time.LocalDateTime;

public class PaymentRequest {
    private final int id;
    private final int loanId;
    private final int userId;
    private final String proofPath;
    private final String status;
    private final LocalDateTime requestDate;
    private final LocalDateTime reviewDate;

    public PaymentRequest(
            int id,
            int loanId,
            int userId,
            String proofPath,
            String status,
            LocalDateTime requestDate,
            LocalDateTime reviewDate) {
        this.id = id;
        this.loanId = loanId;
        this.userId = userId;
        this.proofPath = proofPath;
        this.status = status;
        this.requestDate = requestDate;
        this.reviewDate = reviewDate;
    }

    public int getId() {
        return id;
    }

    public int getLoanId() {
        return loanId;
    }

    public int getUserId() {
        return userId;
    }

    public String getProofPath() {
        return proofPath;
    }

    public String getStatus() {
        return status;
    }

    public LocalDateTime getRequestDate() {
        return requestDate;
    }

    public LocalDateTime getReviewDate() {
        return reviewDate;
    }
}
