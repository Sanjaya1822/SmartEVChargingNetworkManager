package entity;

import java.time.LocalDateTime;

public class Reservation {

    private int reservationId;
    private int vehicleId;
    private int chargerId;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private String status;

    // Default constructor
    public Reservation() {
    }

    // Parameterized constructor
    public Reservation(int reservationId, int vehicleId, int chargerId,
                       LocalDateTime startTime, LocalDateTime endTime,
                       String status) {

        this.reservationId = reservationId;
        this.vehicleId = vehicleId;
        this.chargerId = chargerId;
        this.startTime = startTime;
        this.endTime = endTime;
        this.status = status;
    }

    // Getters and Setters
    public int getReservationId() {
        return reservationId;
    }

    public void setReservationId(int reservationId) {
        this.reservationId = reservationId;
    }

    public int getVehicleId() {
        return vehicleId;
    }

    public void setVehicleId(int vehicleId) {
        this.vehicleId = vehicleId;
    }

    public int getChargerId() {
        return chargerId;
    }

    public void setChargerId(int chargerId) {
        this.chargerId = chargerId;
    }

    public LocalDateTime getStartTime() {
        return startTime;
    }

    public void setStartTime(LocalDateTime startTime) {
        this.startTime = startTime;
    }

    public LocalDateTime getEndTime() {
        return endTime;
    }

    public void setEndTime(LocalDateTime endTime) {
        this.endTime = endTime;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}