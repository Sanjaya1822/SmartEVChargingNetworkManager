package entity;

public class ConnectorType {

    private int connectorTypeId;
    private String typeName;
    private String description;

    // Default constructor
    public ConnectorType() {
    }

    // Parameterized constructor
    public ConnectorType(int connectorTypeId, String typeName, String description) {
        this.connectorTypeId = connectorTypeId;
        this.typeName = typeName;
        this.description = description;
    }

    // Getters and Setters
    public int getConnectorTypeId() {
        return connectorTypeId;
    }

    public void setConnectorTypeId(int connectorTypeId) {
        this.connectorTypeId = connectorTypeId;
    }

    public String getTypeName() {
        return typeName;
    }

    public void setTypeName(String typeName) {
        this.typeName = typeName;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }
}