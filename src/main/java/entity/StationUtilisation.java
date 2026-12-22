package entity;
import java.math.BigDecimal;
public record StationUtilisation(String stationName, String city, BigDecimal utilisationPct) { }
