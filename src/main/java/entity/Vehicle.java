package entity;

import java.math.BigDecimal;

public class Vehicle {

    private int vehicleId;
    private int driverId;
    private String registrationNo;
    private String make;
    private String model;
    private BigDecimal batteryCapacityKwh;

    // Default constructor
    public Vehicle() {
    }

    // Parameterized constructor
    public Vehicle(int vehicleId, int driverId, String registrationNo,
                   String make, String model, BigDecimal batteryCapacityKwh) {

        this.vehicleId = vehicleId;
        this.driverId = driverId;
        this.registrationNo = registrationNo;
        this.make = make;
        this.model = model;
        this.batteryCapacityKwh = batteryCapacityKwh;
    }

    // Getters and Setters
    public int getVehicleId() {
        return vehicleId;
    }

    public void setVehicleId(int vehicleId) {
        this.vehicleId = vehicleId;
    }

    public int getDriverId() {
        return driverId;
    }

    public void setDriverId(int driverId) {
        this.driverId = driverId;
    }

    public String getRegistrationNo() {
        return registrationNo;
    }

    public void setRegistrationNo(String registrationNo) {
        this.registrationNo = registrationNo;
    }

    public String getMake() {
        return make;
    }

    public void setMake(String make) {
        this.make = make;
    }

    public String getModel() {
        return model;
    }

    public void setModel(String model) {
        this.model = model;
    }

    public BigDecimal getBatteryCapacityKwh() {
        return batteryCapacityKwh;
    }

    public void setBatteryCapacityKwh(BigDecimal batteryCapacityKwh) {
        this.batteryCapacityKwh = batteryCapacityKwh;
    }
}