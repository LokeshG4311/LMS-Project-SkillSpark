package com.skillspark.backend.dto;

import java.math.BigDecimal;

public class PaymentRequest {
    private String membershipPlan;      // "pro", "premium"
    private String paymentMethod;       // "CARD", "UPI", "NETBANKING"
    private String paymentDetails;      // JSON string (mask sensitive data!)
    private BigDecimal amount;

    // Getters and Setters

    public String getMembershipPlan() {
        return membershipPlan;
    }

    public void setMembershipPlan(String membershipPlan) {
        this.membershipPlan = membershipPlan;
    }

    public String getPaymentMethod() {
        return paymentMethod;
    }

    public void setPaymentMethod(String paymentMethod) {
        this.paymentMethod = paymentMethod;
    }

    public String getPaymentDetails() {
        return paymentDetails;
    }

    public void setPaymentDetails(String paymentDetails) {
        this.paymentDetails = paymentDetails;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }
}
