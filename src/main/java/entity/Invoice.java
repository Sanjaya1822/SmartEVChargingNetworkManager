package entity;

import java.math.BigDecimal;

public class Invoice {

    private int invoiceId;
    private int sessionId;
    private int driverId;
    private BigDecimal amount;
    private String paymentStatus;

    // Default constructor
    public Invoice() {
    }

    // Parameterized constructor
    public Invoice(int invoiceId, int sessionId, int driverId,
                   BigDecimal amount, String paymentStatus) {

        this.invoiceId = invoiceId;
        this.sessionId = sessionId;
        this.driverId = driverId;
        this.amount = amount;
        this.paymentStatus = paymentStatus;
    }

    // Getters and Setters
    public int getInvoiceId() {
        return invoiceId;
    }

    public void setInvoiceId(int invoiceId) {
        this.invoiceId = invoiceId;
    }

    public int getSessionId() {
        return sessionId;
    }

    public void setSessionId(int sessionId) {
        this.sessionId = sessionId;
    }

    public int getDriverId() {
        return driverId;
    }

    public void setDriverId(int driverId) {
        this.driverId = driverId;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public String getPaymentStatus() {
        return paymentStatus;
    }

    public void setPaymentStatus(String paymentStatus) {
        this.paymentStatus = paymentStatus;
    }
}