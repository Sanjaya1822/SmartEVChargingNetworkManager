package entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class ChargingSession {

    private int sessionId;
    private int reservationId;
    private LocalDateTime startedAt;
    private LocalDateTime endedAt;
    private BigDecimal energyKwh;
    private String status;

    // Default constructor
    public ChargingSession() {
    }

    // Parameterized constructor
    public ChargingSession(int sessionId, int reservationId,
                           LocalDateTime startedAt, LocalDateTime endedAt,
                           BigDecimal energyKwh, String status) {

        this.sessionId = sessionId;
        this.reservationId = reservationId;
        this.startedAt = startedAt;
        this.endedAt = endedAt;
        this.energyKwh = energyKwh;
        this.status = status;
    }

    // Getters and Setters
    public int getSessionId() {
        return sessionId;
    }

    public void setSessionId(int sessionId) {
        this.sessionId = sessionId;
    }

    public int getReservationId() {
        return reservationId;
    }

    public void setReservationId(int reservationId) {
        this.reservationId = reservationId;
    }

    public LocalDateTime getStartedAt() {
        return startedAt;
    }

    public void setStartedAt(LocalDateTime startedAt) {
        this.startedAt = startedAt;
    }

    public LocalDateTime getEndedAt() {
        return endedAt;
    }

    public void setEndedAt(LocalDateTime endedAt) {
        this.endedAt = endedAt;
    }

    public BigDecimal getEnergyKwh() {
        return energyKwh;
    }

    public void setEnergyKwh(BigDecimal energyKwh) {
        this.energyKwh = energyKwh;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}