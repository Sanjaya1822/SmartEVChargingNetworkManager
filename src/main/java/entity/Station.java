package entity;

public class Station {

    private int stationId;
    private String name;
    private String city;
    private String address;
    private String operatorName;

    // Default constructor
    public Station() {
    }

    // Parameterized constructor
    public Station(int stationId, String name, String city,
                   String address, String operatorName) {

        this.stationId = stationId;
        this.name = name;
        this.city = city;
        this.address = address;
        this.operatorName = operatorName;
    }

    // Getters and Setters
    public int getStationId() {
        return stationId;
    }

    public void setStationId(int stationId) {
        this.stationId = stationId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getOperatorName() {
        return operatorName;
    }

    public void setOperatorName(String operatorName) {
        this.operatorName = operatorName;
    }
}