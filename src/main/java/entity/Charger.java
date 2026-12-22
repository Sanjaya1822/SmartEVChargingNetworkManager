package entity;

import java.math.BigDecimal;

public class Charger {

    private int chargerId;
    private int stationId;
    private int connectorTypeId;
    private BigDecimal powerKw;
    private BigDecimal tariffPerKwh;
    private String status;

    // Default constructor
    public Charger() {
    }

    // Parameterized constructor
    public Charger(int chargerId, int stationId, int connectorTypeId,
                   BigDecimal powerKw, BigDecimal tariffPerKwh,
                   String status) {

        this.chargerId = chargerId;
        this.stationId = stationId;
        this.connectorTypeId = connectorTypeId;
        this.powerKw = powerKw;
        this.tariffPerKwh = tariffPerKwh;
        this.status = status;
    }

    // Getters and Setters
    public int getChargerId() {
        return chargerId;
    }

    public void setChargerId(int chargerId) {
        this.chargerId = chargerId;
    }

    public int getStationId() {
        return stationId;
    }

    public void setStationId(int stationId) {
        this.stationId = stationId;
    }

    public int getConnectorTypeId() {
        return connectorTypeId;
    }

    public void setConnectorTypeId(int connectorTypeId) {
        this.connectorTypeId = connectorTypeId;
    }

    public BigDecimal getPowerKw() {
        return powerKw;
    }

    public void setPowerKw(BigDecimal powerKw) {
        this.powerKw = powerKw;
    }

    public BigDecimal getTariffPerKwh() {
        return tariffPerKwh;
    }

    public void setTariffPerKwh(BigDecimal tariffPerKwh) {
        this.tariffPerKwh = tariffPerKwh;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}