package com.mycompany.loansystem;

public class LoanHistorySummary {
    private final int userId;
    private final String requesterName;
    private final String requesterUsername;
    private final int totalRequests;
    private final int approvedRequests;
    private final int rejectedRequests;
    private final int pendingRequests;
    private final double totalRequestedAmount;
    private final double totalApprovedAmount;
    private final double totalRejectedAmount;

    public LoanHistorySummary(
            int userId,
            String requesterName,
            String requesterUsername,
            int totalRequests,
            int approvedRequests,
            int rejectedRequests,
            int pendingRequests,
            double totalRequestedAmount,
            double totalApprovedAmount,
            double totalRejectedAmount) {
        this.userId = userId;
        this.requesterName = requesterName;
        this.requesterUsername = requesterUsername;
        this.totalRequests = totalRequests;
        this.approvedRequests = approvedRequests;
        this.rejectedRequests = rejectedRequests;
        this.pendingRequests = pendingRequests;
        this.totalRequestedAmount = totalRequestedAmount;
        this.totalApprovedAmount = totalApprovedAmount;
        this.totalRejectedAmount = totalRejectedAmount;
    }

    public int getUserId() {
        return userId;
    }

    public String getRequesterName() {
        return requesterName;
    }

    public String getRequesterUsername() {
        return requesterUsername;
    }

    public int getTotalRequests() {
        return totalRequests;
    }

    public int getApprovedRequests() {
        return approvedRequests;
    }

    public int getRejectedRequests() {
        return rejectedRequests;
    }

    public int getPendingRequests() {
        return pendingRequests;
    }

    public double getTotalRequestedAmount() {
        return totalRequestedAmount;
    }

    public double getTotalApprovedAmount() {
        return totalApprovedAmount;
    }

    public double getTotalRejectedAmount() {
        return totalRejectedAmount;
    }
}
