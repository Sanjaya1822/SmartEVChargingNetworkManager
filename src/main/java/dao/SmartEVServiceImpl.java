package dao;

import exception.*;
import entity.*;
import entity.Driver;
import util.DBConnection;

import java.io.FileWriter;
import java.io.IOException;
import java.math.BigDecimal;
import java.sql.*;
import java.time.LocalDateTime;
import java.time.LocalDate;
import java.util.*;

public class SmartEVServiceImpl implements SmartEVService {

    private Connection connection() throws SQLException {
        return DBConnection.getConnection();
    }

    @Override
    public int addStation(String name, String city, String address,
                          String operator) throws SmartEVException {

        validateText(name, "Station name");
        validateText(city, "City");
        validateText(address, "Address");
        validateText(operator, "Operator");

        String sql = "INSERT INTO Station(name, city, address, operator_name) "
                   + "VALUES(?, ?, ?, ?)";

        try (PreparedStatement ps = connection().prepareStatement(
                sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, name);
            ps.setString(2, city);
            ps.setString(3, address);
            ps.setString(4, operator);

            ps.executeUpdate();
            return key(ps);

        } catch (SQLException e) {
            throw new SmartEVException(
                    "Unable to add station: " + e.getMessage());
        }
    }

    @Override
    public int addCharger(int stationId, int connectorId,
                          BigDecimal power, BigDecimal tariff,
                          String status) throws SmartEVException {

        positive(power, "Power");
        validateChargerStatus(status);
        requireExists("Station", "station_id", stationId);
        requireExists("ConnectorType", "connector_type_id", connectorId);

        if (tariff == null || tariff.signum() < 0) {
            throw new ValidationException(
                    "Tariff must be zero or greater.");
        }

        String sql = "INSERT INTO Charger "
                   + "(station_id, connector_type_id, power_kw, "
                   + "tariff_per_kwh, status) VALUES(?, ?, ?, ?, ?)";

        try (PreparedStatement ps = connection().prepareStatement(
                sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setInt(1, stationId);
            ps.setInt(2, connectorId);
            ps.setBigDecimal(3, power);
            ps.setBigDecimal(4, tariff);
            ps.setString(5, status.trim().toUpperCase(Locale.ROOT));

            ps.executeUpdate();
            return key(ps);

        } catch (SQLException e) {
            throw new SmartEVException(
                    "Unable to add charger: " + e.getMessage());
        }
    }

    @Override
    public void updateStation(int id, String name, String city,
                              String address, String operator)
            throws SmartEVException {

        validateText(name, "Station name");
        validateText(city, "City");
        validateText(address, "Address");
        validateText(operator, "Operator");

        String sql = "UPDATE Station SET name=?, city=?, address=?, "
                   + "operator_name=? WHERE station_id=?";

        try (PreparedStatement ps = connection().prepareStatement(sql)) {

            ps.setString(1, name);
            ps.setString(2, city);
            ps.setString(3, address);
            ps.setString(4, operator);
            ps.setInt(5, id);

            if (ps.executeUpdate() == 0) {
                throw new RecordNotFoundException("Station not found.");
            }

        } catch (SmartEVException e) {
            throw e;
        } catch (SQLException e) {
            throw new SmartEVException(
                    "Station update failed: " + e.getMessage());
        }
    }

    @Override
    public void deleteStation(int id) throws SmartEVException {

        String sql = "DELETE FROM Station WHERE station_id=?";

        try (PreparedStatement ps = connection().prepareStatement(sql)) {

            ps.setInt(1, id);

            if (ps.executeUpdate() == 0) {
                throw new RecordNotFoundException("Station not found.");
            }

        } catch (SmartEVException e) {
            throw e;
        } catch (SQLException e) {
            throw new SmartEVException(
                    "Station cannot be deleted while it has chargers: "
                    + e.getMessage());
        }
    }

    @Override
    public void updateChargerStatus(int id, String status)
            throws SmartEVException {

        if (status == null ||
                !Set.of("AVAILABLE", "IN_USE", "MAINTENANCE")
                        .contains(status.toUpperCase())) {

            throw new ValidationException(
                    "Status must be AVAILABLE, IN_USE or MAINTENANCE.");
        }

        String sql = "UPDATE Charger SET status=? WHERE charger_id=?";

        try (PreparedStatement ps = connection().prepareStatement(sql)) {

            ps.setString(1, status.toUpperCase());
            ps.setInt(2, id);

            if (ps.executeUpdate() == 0) {
                throw new RecordNotFoundException("Charger not found.");
            }

        } catch (SmartEVException e) {
            throw e;
        } catch (SQLException e) {
            throw new SmartEVException(
                    "Charger update failed: " + e.getMessage());
        }
    }

    @Override
    public void updateCharger(int id, int connectorId,
                              BigDecimal power, BigDecimal tariff,
                              String status) throws SmartEVException {

        positive(power, "Power");

        if (tariff == null || tariff.signum() < 0) {
            throw new ValidationException(
                    "Tariff cannot be negative.");
        }

        if (status == null ||
                !Set.of("AVAILABLE", "IN_USE", "MAINTENANCE")
                        .contains(status.toUpperCase())) {

            throw new ValidationException("Invalid charger status.");
        }

        String sql = "UPDATE Charger SET connector_type_id=?, "
                   + "power_kw=?, tariff_per_kwh=?, status=? "
                   + "WHERE charger_id=?";

        try (PreparedStatement ps = connection().prepareStatement(sql)) {

            ps.setInt(1, connectorId);
            ps.setBigDecimal(2, power);
            ps.setBigDecimal(3, tariff);
            ps.setString(4, status.toUpperCase());
            ps.setInt(5, id);

            if (ps.executeUpdate() == 0) {
                throw new RecordNotFoundException("Charger not found.");
            }

        } catch (SmartEVException e) {
            throw e;
        } catch (SQLException e) {
            throw new SmartEVException(
                    "Charger update failed: " + e.getMessage());
        }
    }

    @Override
    public List<Station> searchStations(String city)
            throws SmartEVException {

        String sql = "SELECT station_id, name, city, address, "
                   + "operator_name FROM Station "
                   + "WHERE city LIKE ? ORDER BY name";

        return mapRows(sql, ps -> ps.setString(1, "%" + (city == null ? "" : city) + "%"),
                rs -> new Station(rs.getInt("station_id"), rs.getString("name"),
                        rs.getString("city"), rs.getString("address"), rs.getString("operator_name")));
    }

    @Override
    public void deleteCharger(int id) throws SmartEVException {

        String sql = "DELETE FROM Charger WHERE charger_id=?";

        try (PreparedStatement ps = connection().prepareStatement(sql)) {

            ps.setInt(1, id);

            if (ps.executeUpdate() == 0) {
                throw new RecordNotFoundException("Charger not found.");
            }

        } catch (SmartEVException e) {
            throw e;
        } catch (SQLException e) {
            throw new SmartEVException(
                    "Charger cannot be deleted while it has reservations: "
                    + e.getMessage());
        }
    }

    @Override
    public int registerDriver(String name, String email,
                              String phone, BigDecimal wallet)
            throws SmartEVException {

        validateText(name, "Name");
        validateText(email, "Email");
        if (!email.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")) {
            throw new ValidationException("Enter a valid email address.");
        }
        if (phone == null || !phone.matches("\\d{10,15}")) {
            throw new ValidationException("Phone must contain 10 to 15 digits.");
        }

        if (wallet == null || wallet.signum() < 0) {
            throw new ValidationException(
                    "Wallet cannot be negative.");
        }

        String sql = "INSERT INTO Driver "
                   + "(full_name, email, phone, wallet_balance) "
                   + "VALUES(?, ?, ?, ?)";

        try (PreparedStatement ps = connection().prepareStatement(
                sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, name);
            ps.setString(2, email);
            ps.setString(3, phone);
            ps.setBigDecimal(4, wallet);

            ps.executeUpdate();
            return key(ps);

        } catch (SQLException e) {
            throw new SmartEVException(
                    "Unable to register driver: " + e.getMessage());
        }
    }

    @Override
    public int registerVehicle(int driverId, String reg,
                               String make, String model,
                               BigDecimal battery,
                               List<Integer> connectorIds)
            throws SmartEVException {

        validateText(reg, "Registration");
        if (reg.trim().length() < 4 || reg.trim().length() > 20) {
            throw new ValidationException("Registration number must be 4 to 20 characters.");
        }
        requireExists("Driver", "driver_id", driverId);
        for (Integer connectorId : connectorIds == null ? List.<Integer>of() : connectorIds) {
            if (connectorId == null) throw new ValidationException("Connector type ID cannot be null.");
            requireExists("ConnectorType", "connector_type_id", connectorId);
        }
        validateText(make, "Make");
        validateText(model, "Model");
        positive(battery, "Battery capacity");

        if (connectorIds == null || connectorIds.isEmpty()) {
            throw new ValidationException(
                    "Select at least one supported connector.");
        }

        Connection c = null;

        try {
            c = connection();
            c.setAutoCommit(false);

            int id;

            String sql = "INSERT INTO Vehicle "
                       + "(driver_id, registration_no, make, model, "
                       + "battery_capacity_kwh) VALUES(?, ?, ?, ?, ?)";

            try (PreparedStatement ps = c.prepareStatement(
                    sql, Statement.RETURN_GENERATED_KEYS)) {

                ps.setInt(1, driverId);
                ps.setString(2, reg);
                ps.setString(3, make);
                ps.setString(4, model);
                ps.setBigDecimal(5, battery);

                ps.executeUpdate();
                id = key(ps);
            }

            String connectorSql =
                    "INSERT INTO VehicleConnector "
                    + "(vehicle_id, connector_type_id) VALUES(?, ?)";

            try (PreparedStatement ps =
                         c.prepareStatement(connectorSql)) {

                for (int connector : connectorIds) {
                    ps.setInt(1, id);
                    ps.setInt(2, connector);
                    ps.addBatch();
                }

                ps.executeBatch();
            }

            c.commit();
            return id;

        } catch (Exception e) {
            rollback(c);
            throw new SmartEVException(
                    "Unable to register vehicle: " + e.getMessage());

        } finally {
            restore(c);
        }
    }

    @Override
    public List<Charger> searchChargers(String city, String connector)
            throws SmartEVException {

        String sql = "SELECT c.charger_id, c.station_id, c.connector_type_id, "
                   + "c.power_kw, c.tariff_per_kwh, c.status "
                   + "FROM Charger c "
                   + "JOIN Station s ON s.station_id = c.station_id "
                   + "JOIN ConnectorType ct ON "
                   + "ct.connector_type_id = c.connector_type_id "
                   + "WHERE s.city LIKE ? AND ct.type_name LIKE ? "
                   + "ORDER BY s.name, c.charger_id";

        return mapRows(sql, ps -> {
            ps.setString(1, "%" + (city == null ? "" : city) + "%");
            ps.setString(2, "%" + (connector == null ? "" : connector) + "%");
        }, rs -> new Charger(rs.getInt("charger_id"), rs.getInt("station_id"),
                rs.getInt("connector_type_id"), rs.getBigDecimal("power_kw"),
                rs.getBigDecimal("tariff_per_kwh"), rs.getString("status")));
    }

    @Override
    public int reserve(int vehicleId, int chargerId,
                       LocalDateTime start, LocalDateTime end)
            throws SmartEVException {

        if (start == null || end == null || !end.isAfter(start)) {
            throw new ValidationException("End time must be after start time.");
        }
        if (start.isBefore(LocalDateTime.now())) {
            throw new ValidationException("Reservation start time cannot be in the past.");
        }
        requireExists("Vehicle", "vehicle_id", vehicleId);

        Connection c = null;

        try {
            c = connection();
            c.setAutoCommit(false);

            String chargerSql =
                    "SELECT status, connector_type_id "
                    + "FROM Charger WHERE charger_id=? FOR UPDATE";

            int connector;

            try (PreparedStatement ps =
                         c.prepareStatement(chargerSql)) {

                ps.setInt(1, chargerId);

                try (ResultSet rs = ps.executeQuery()) {

                    if (!rs.next()) {
                        throw new RecordNotFoundException(
                                "Charger not found.");
                    }

                    if ("MAINTENANCE".equals(rs.getString("status"))) {
                        throw new ChargerUnavailableException("Charger is under maintenance.");
                    }

                    connector = rs.getInt("connector_type_id");
                }
            }

            String compatibilitySql =
                    "SELECT COUNT(*) FROM VehicleConnector "
                    + "WHERE vehicle_id=? AND connector_type_id=?";

            try (PreparedStatement ps =
                         c.prepareStatement(compatibilitySql)) {

                ps.setInt(1, vehicleId);
                ps.setInt(2, connector);

                try (ResultSet rs = ps.executeQuery()) {

                    rs.next();

                    if (rs.getInt(1) == 0) {
                        throw new IncompatibleConnectorException(
                                "Vehicle does not support this connector.");
                    }
                }
            }

            String overlapSql =
                    "SELECT COUNT(*) FROM Reservation "
                    + "WHERE charger_id=? "
                    + "AND status IN('REQUESTED','CONFIRMED') "
                    + "AND start_time < ? AND end_time > ?";

            try (PreparedStatement ps =
                         c.prepareStatement(overlapSql)) {

                ps.setInt(1, chargerId);
                ps.setTimestamp(2, Timestamp.valueOf(end));
                ps.setTimestamp(3, Timestamp.valueOf(start));

                try (ResultSet rs = ps.executeQuery()) {
                    rs.next();

                    if (rs.getInt(1) > 0) {
                        throw new ReservationConflictException(
                                "This charger already has an overlapping reservation.");
                    }
                }
            }

            int id;

            String insertSql =
                    "INSERT INTO Reservation "
                    + "(vehicle_id, charger_id, start_time, end_time, status) "
                    + "VALUES(?, ?, ?, ?, 'REQUESTED')";

            try (PreparedStatement ps = c.prepareStatement(
                    insertSql, Statement.RETURN_GENERATED_KEYS)) {

                ps.setInt(1, vehicleId);
                ps.setInt(2, chargerId);
                ps.setTimestamp(3, Timestamp.valueOf(start));
                ps.setTimestamp(4, Timestamp.valueOf(end));

                ps.executeUpdate();
                id = key(ps);
            }

            c.commit();
            return id;

        } catch (SmartEVException e) {
            rollback(c);
            throw e;

        } catch (SQLException e) {
            rollback(c);
            throw new SmartEVException(
                    "Reservation failed: " + e.getMessage());

        } finally {
            restore(c);
        }
    }

    @Override
    public void confirmReservation(int id) throws SmartEVException {
        String sql = "UPDATE Reservation SET status='CONFIRMED' WHERE reservation_id=? AND status='REQUESTED'";
        try (PreparedStatement ps = connection().prepareStatement(sql)) {
            ps.setInt(1, id);
            if (ps.executeUpdate() == 0) {
                if (!exists("Reservation", "reservation_id", id)) {
                    throw new RecordNotFoundException("Reservation " + id + " not found.");
                }
                throw new ValidationException("Only REQUESTED reservations can be confirmed.");
            }
        } catch (SmartEVException e) { throw e; }
        catch (SQLException e) { throw new SmartEVException("Confirmation failed: " + e.getMessage()); }
    }

    @Override
    public void cancelReservation(int id) throws SmartEVException {

        String sql =
                "UPDATE Reservation SET status='CANCELLED' "
                + "WHERE reservation_id=? "
                + "AND status IN('REQUESTED','CONFIRMED') "
                + "AND NOT EXISTS (SELECT 1 FROM ChargingSession cs "
                + "WHERE cs.reservation_id=Reservation.reservation_id)";

        try (PreparedStatement ps = connection().prepareStatement(sql)) {

            ps.setInt(1, id);

            if (ps.executeUpdate() == 0) {
                if (!mapRows("SELECT session_id FROM ChargingSession "
                        + "WHERE reservation_id=? AND status='IN_PROGRESS'",
                        q -> q.setInt(1, id), rs -> rs.getInt(1)).isEmpty()) {
                    throw new ValidationException(
                            "Cannot cancel while charging is in progress.");
                }
                throw new RecordNotFoundException(
                        "Active reservation not found.");
            }

        } catch (SmartEVException e) {
            throw e;

        } catch (SQLException e) {
            throw new SmartEVException(
                    "Cancel failed: " + e.getMessage());
        }
    }

    @Override
    public int startSession(int reservationId)
            throws SmartEVException {

        Connection c = null;

        try {
            c = connection();
            c.setAutoCommit(false);

            int chargerId;

            String sql =
                    "SELECT charger_id, status FROM Reservation "
                    + "WHERE reservation_id=? FOR UPDATE";

            try (PreparedStatement ps = c.prepareStatement(sql)) {

                ps.setInt(1, reservationId);

                try (ResultSet rs = ps.executeQuery()) {

                    if (!rs.next()) {
                        throw new RecordNotFoundException(
                                "Reservation not found.");
                    }

                    if (!"CONFIRMED".equals(rs.getString("status"))) {
                        throw new ValidationException(
                                "Only confirmed reservations can start.");
                    }

                    chargerId = rs.getInt("charger_id");
                }
            }
            try (PreparedStatement chargerCheck = c.prepareStatement(
                    "SELECT status FROM Charger WHERE charger_id=? FOR UPDATE")) {
                chargerCheck.setInt(1, chargerId);
                try (ResultSet cr = chargerCheck.executeQuery()) {
                    if (!cr.next()) throw new RecordNotFoundException("Charger not found.");
                    if ("MAINTENANCE".equals(cr.getString(1)))
                        throw new ChargerUnavailableException("Charger is under maintenance.");
                    if ("IN_USE".equals(cr.getString(1)))
                        throw new ChargerUnavailableException("Charger is already in use.");
                }
            }
            // The status can be edited by hand, so also check for a running session.
            try (PreparedStatement busy = c.prepareStatement(
                    "SELECT COUNT(*) FROM ChargingSession cs "
                    + "JOIN Reservation r ON r.reservation_id=cs.reservation_id "
                    + "WHERE r.charger_id=? AND cs.status='IN_PROGRESS'")) {
                busy.setInt(1, chargerId);
                try (ResultSet br = busy.executeQuery()) {
                    br.next();
                    if (br.getInt(1) > 0)
                        throw new ChargerUnavailableException("Charger is already in use.");
                }
            }

            int sessionId;

            String insertSql =
                    "INSERT INTO ChargingSession "
                    + "(reservation_id, started_at, status) "
                    + "VALUES(?, NOW(), 'IN_PROGRESS')";

            try (PreparedStatement ps = c.prepareStatement(
                    insertSql, Statement.RETURN_GENERATED_KEYS)) {

                ps.setInt(1, reservationId);
                ps.executeUpdate();

                sessionId = key(ps);
            }

            try (PreparedStatement ps = c.prepareStatement(
                    "UPDATE Charger SET status='IN_USE' WHERE charger_id=?")) {

                ps.setInt(1, chargerId);
                ps.executeUpdate();
            }

            c.commit();
            return sessionId;

        } catch (SmartEVException e) {
            rollback(c);
            throw e;

        } catch (SQLException e) {
            rollback(c);
            throw new SmartEVException(
                    "Cannot start session: " + e.getMessage());

        } finally {
            restore(c);
        }
    }

    @Override
    public BigDecimal endSession(int sessionId, BigDecimal energy)
            throws SmartEVException {

        positive(energy, "Energy");

        Connection c = null;

        try {
            c = connection();
            c.setAutoCommit(false);

            int reservationId;
            int driverId;
            int chargerId;
            BigDecimal tariff;

            String sql =
                    "SELECT cs.reservation_id, r.vehicle_id, "
                    + "r.charger_id, v.driver_id, ch.tariff_per_kwh "
                    + "FROM ChargingSession cs "
                    + "JOIN Reservation r ON r.reservation_id = cs.reservation_id "
                    + "JOIN Vehicle v ON v.vehicle_id = r.vehicle_id "
                    + "JOIN Charger ch ON ch.charger_id = r.charger_id "
                    + "WHERE cs.session_id=? AND cs.status='IN_PROGRESS' "
                    + "FOR UPDATE";

            try (PreparedStatement ps = c.prepareStatement(sql)) {

                ps.setInt(1, sessionId);

                try (ResultSet rs = ps.executeQuery()) {

                    if (!rs.next()) {
                        throw new RecordNotFoundException(
                                "Active charging session not found.");
                    }

                    reservationId = rs.getInt(1);
                    driverId = rs.getInt(4);
                    chargerId = rs.getInt(3);
                    tariff = rs.getBigDecimal(5);
                }
            }

            BigDecimal amount = energy.multiply(tariff)
                    .setScale(2, java.math.RoundingMode.HALF_UP);

            try (PreparedStatement ps = c.prepareStatement(
                    "UPDATE ChargingSession SET ended_at=NOW(), "
                    + "energy_kwh=?, status='COMPLETED' "
                    + "WHERE session_id=?")) {

                ps.setBigDecimal(1, energy);
                ps.setInt(2, sessionId);
                ps.executeUpdate();
            }

            try (PreparedStatement ps = c.prepareStatement(
                    "UPDATE Reservation SET status='COMPLETED' "
                    + "WHERE reservation_id=?")) {

                ps.setInt(1, reservationId);
                ps.executeUpdate();
            }

            try (PreparedStatement ps = c.prepareStatement(
                    "UPDATE Charger SET status='AVAILABLE' "
                    + "WHERE charger_id=?")) {

                ps.setInt(1, chargerId);
                ps.executeUpdate();
            }

            int invoiceId;

            String invoiceSql =
                    "INSERT INTO Invoice "
                    + "(session_id, driver_id, amount, payment_status) "
                    + "VALUES(?, ?, ?, 'UNPAID')";

            try (PreparedStatement ps = c.prepareStatement(
                    invoiceSql, Statement.RETURN_GENERATED_KEYS)) {

                ps.setInt(1, sessionId);
                ps.setInt(2, driverId);
                ps.setBigDecimal(3, amount);

                ps.executeUpdate();
                invoiceId = key(ps);
            }

            String walletSql =
                    "UPDATE Driver SET wallet_balance = wallet_balance - ? "
                    + "WHERE driver_id=? AND wallet_balance>=?";

            try (PreparedStatement ps = c.prepareStatement(walletSql)) {

                ps.setBigDecimal(1, amount);
                ps.setInt(2, driverId);
                ps.setBigDecimal(3, amount);

                if (ps.executeUpdate() == 1) {

                    try (PreparedStatement paid =
                                 c.prepareStatement(
                                         "UPDATE Invoice SET payment_status='PAID' "
                                         + "WHERE invoice_id=?")) {

                        paid.setInt(1, invoiceId);
                        paid.executeUpdate();
                    }
                }
            }

            c.commit();
            return amount;

        } catch (SmartEVException e) {
            rollback(c);
            throw e;

        } catch (SQLException e) {
            rollback(c);
            throw new SmartEVException(
                    "Cannot end session: " + e.getMessage());

        } finally {
            restore(c);
        }
    }

    @Override
    public void settleInvoice(int invoiceId) throws SmartEVException {

        Connection c = null;

        try {
            c = connection();
            c.setAutoCommit(false);

            int driverId;
            BigDecimal amount;

            String sql =
                    "SELECT driver_id, amount, payment_status "
                    + "FROM Invoice WHERE invoice_id=? FOR UPDATE";

            try (PreparedStatement ps = c.prepareStatement(sql)) {

                ps.setInt(1, invoiceId);

                try (ResultSet rs = ps.executeQuery()) {

                    if (!rs.next()) {
                        throw new RecordNotFoundException(
                                "Invoice not found.");
                    }

                    driverId = rs.getInt(1);
                    amount = rs.getBigDecimal(2);

                    if ("PAID".equals(rs.getString(3))) {
                        c.commit();
                        return;
                    }
                }
            }

            String walletSql =
                    "UPDATE Driver SET wallet_balance = wallet_balance - ? "
                    + "WHERE driver_id=? AND wallet_balance>=?";

            try (PreparedStatement ps = c.prepareStatement(walletSql)) {

                ps.setBigDecimal(1, amount);
                ps.setInt(2, driverId);
                ps.setBigDecimal(3, amount);

                if (ps.executeUpdate() == 0) {
                    throw new InsufficientWalletException(
                            "Insufficient wallet balance to settle invoice.");
                }
            }

            try (PreparedStatement ps = c.prepareStatement(
                    "UPDATE Invoice SET payment_status='PAID' "
                    + "WHERE invoice_id=?")) {

                ps.setInt(1, invoiceId);
                ps.executeUpdate();
            }

            c.commit();

        } catch (SmartEVException e) {
            rollback(c);
            throw e;

        } catch (SQLException e) {
            rollback(c);
            throw new SmartEVException(
                    "Settlement failed: " + e.getMessage());

        } finally {
            restore(c);
        }
    }

    @Override
    public List<StationUtilisation> reportUtilisation() throws SmartEVException {
        LocalDate end = LocalDate.now().plusDays(1);
        return reportUtilisation(end.minusDays(30), end);
    }

    @Override
    public List<StationUtilisation> reportUtilisation(LocalDate startDate, LocalDate endDate) throws SmartEVException {
        if (startDate == null || endDate == null || !endDate.isAfter(startDate))
            throw new ValidationException("Report end date must be after start date.");
        String sql = "SELECT s.name, s.city, COALESCE(ROUND(100 * COALESCE(SUM(TIMESTAMPDIFF(SECOND, "
                + "GREATEST(r.start_time, ?), LEAST(r.end_time, ?))),0) / "
                + "NULLIF(COUNT(DISTINCT c.charger_id) * TIMESTAMPDIFF(SECOND, ?, ?) ,0),2),0) utilisation_pct "
                + "FROM Station s LEFT JOIN Charger c ON c.station_id=s.station_id "
                + "LEFT JOIN Reservation r ON r.charger_id=c.charger_id "
                + "AND r.status IN('CONFIRMED','COMPLETED') AND r.start_time < ? AND r.end_time > ? "
                + "GROUP BY s.station_id,s.name,s.city ORDER BY s.city,s.name";
        Timestamp from = Timestamp.valueOf(startDate.atStartOfDay());
        Timestamp to = Timestamp.valueOf(endDate.atStartOfDay());
        return mapRows(sql, ps -> {
            ps.setTimestamp(1, from); ps.setTimestamp(2, to);
            ps.setTimestamp(3, from); ps.setTimestamp(4, to);
            ps.setTimestamp(5, to); ps.setTimestamp(6, from);
        }, rs -> new StationUtilisation(rs.getString("name"), rs.getString("city"),
                rs.getBigDecimal("utilisation_pct")));
    }

    @Override
    public List<CityRevenue> reportRevenueByCity() throws SmartEVException {

        String sql =
                "SELECT s.city, COALESCE(SUM(i.amount),0.00) total_revenue "
                + "FROM Station s LEFT JOIN Charger c ON c.station_id=s.station_id "
                + "LEFT JOIN Reservation r ON r.charger_id=c.charger_id "
                + "LEFT JOIN ChargingSession cs ON cs.reservation_id=r.reservation_id "
                + "LEFT JOIN Invoice i ON i.session_id=cs.session_id AND i.payment_status='PAID' "
                + "GROUP BY s.city ORDER BY total_revenue DESC, s.city";

        return mapRows(sql, ps -> {}, rs ->
                new CityRevenue(rs.getString("city"), rs.getBigDecimal("total_revenue")));
    }

    @Override
    public List<DriverEnergy> reportEnergyByDriver() throws SmartEVException {

        String sql =
                "SELECT d.full_name, "
                + "COALESCE(SUM(cs.energy_kwh), 0) total_kwh "
                + "FROM Driver d "
                + "LEFT JOIN Vehicle v ON v.driver_id=d.driver_id "
                + "LEFT JOIN Reservation r ON r.vehicle_id=v.vehicle_id "
                + "LEFT JOIN ChargingSession cs "
                + "ON cs.reservation_id=r.reservation_id "
                + "AND cs.status='COMPLETED' "
                + "GROUP BY d.driver_id, d.full_name "
                + "ORDER BY total_kwh DESC";

        return mapRows(sql, ps -> {}, rs ->
                new DriverEnergy(rs.getString("full_name"), rs.getBigDecimal("total_kwh")));
    }

    @Override
    public List<Station> listStations() throws SmartEVException {

        String sql =
                "SELECT station_id, name, city, address, operator_name "
                + "FROM Station ORDER BY station_id";

        return mapRows(sql, ps -> {}, rs -> new Station(rs.getInt("station_id"),
                rs.getString("name"), rs.getString("city"), rs.getString("address"),
                rs.getString("operator_name")));
    }

    @Override
    public List<Driver> listDrivers() throws SmartEVException {

        String sql =
                "SELECT driver_id, full_name, email, phone, wallet_balance "
                + "FROM Driver ORDER BY driver_id";

        return mapRows(sql, ps -> {}, rs -> new Driver(rs.getInt("driver_id"),
                rs.getString("full_name"), rs.getString("email"), rs.getString("phone"),
                rs.getBigDecimal("wallet_balance")));
    }

    @Override
    public List<ConnectorType> listConnectorTypes() throws SmartEVException {
        return mapRows("SELECT connector_type_id,type_name,description FROM ConnectorType ORDER BY connector_type_id",
                ps -> {}, rs -> new ConnectorType(rs.getInt("connector_type_id"),
                        rs.getString("type_name"), rs.getString("description")));
    }

    @Override
    public List<Charger> listChargersByStation(int stationId) throws SmartEVException {
        requireExists("Station", "station_id", stationId);
        return mapRows("SELECT charger_id,station_id,connector_type_id,power_kw,tariff_per_kwh,status FROM Charger WHERE station_id=? ORDER BY charger_id",
                ps -> ps.setInt(1, stationId), rs -> new Charger(rs.getInt("charger_id"),
                        rs.getInt("station_id"), rs.getInt("connector_type_id"),
                        rs.getBigDecimal("power_kw"), rs.getBigDecimal("tariff_per_kwh"),
                        rs.getString("status")));
    }

    @Override
    public List<Reservation> listReservations() throws SmartEVException {
        return mapRows("SELECT reservation_id,vehicle_id,charger_id,start_time,end_time,status FROM Reservation ORDER BY reservation_id",
                ps -> {}, rs -> new Reservation(rs.getInt("reservation_id"),rs.getInt("vehicle_id"),
                        rs.getInt("charger_id"),rs.getTimestamp("start_time").toLocalDateTime(),
                        rs.getTimestamp("end_time").toLocalDateTime(),rs.getString("status")));
    }

    @Override
    public List<Reservation> listReservationsByDriver(int driverId) throws SmartEVException {
        requireExists("Driver","driver_id",driverId);
        String sql = "SELECT r.reservation_id,r.vehicle_id,r.charger_id,r.start_time,r.end_time,r.status FROM Reservation r JOIN Vehicle v ON v.vehicle_id=r.vehicle_id WHERE v.driver_id=? ORDER BY r.reservation_id";
        return mapRows(sql, ps -> ps.setInt(1,driverId), rs -> new Reservation(
                rs.getInt("reservation_id"),rs.getInt("vehicle_id"),rs.getInt("charger_id"),
                rs.getTimestamp("start_time").toLocalDateTime(),rs.getTimestamp("end_time").toLocalDateTime(),
                rs.getString("status")));
    }

    @Override
    public List<ChargingSession> listSessions() throws SmartEVException {
        return mapRows("SELECT session_id,reservation_id,started_at,ended_at,energy_kwh,status FROM ChargingSession ORDER BY session_id",
                ps -> {}, rs -> new ChargingSession(rs.getInt("session_id"),rs.getInt("reservation_id"),
                        rs.getTimestamp("started_at").toLocalDateTime(),
                        rs.getTimestamp("ended_at") == null ? null : rs.getTimestamp("ended_at").toLocalDateTime(),
                        rs.getBigDecimal("energy_kwh"),rs.getString("status")));
    }

    @Override
    public List<Invoice> listInvoices(boolean unpaidOnly) throws SmartEVException {
        String sql = "SELECT invoice_id,session_id,driver_id,amount,payment_status FROM Invoice "
                + (unpaidOnly ? "WHERE payment_status='UNPAID' " : "") + "ORDER BY invoice_id";
        return mapRows(sql, ps -> {}, rs -> new Invoice(rs.getInt("invoice_id"),rs.getInt("session_id"),
                rs.getInt("driver_id"),rs.getBigDecimal("amount"),rs.getString("payment_status")));
    }

    @Override
    public List<Vehicle> listVehiclesByDriver(int driverId) throws SmartEVException {
        requireExists("Driver","driver_id",driverId);
        return mapRows("SELECT vehicle_id,driver_id,registration_no,make,model,battery_capacity_kwh FROM Vehicle WHERE driver_id=? ORDER BY vehicle_id",
                ps -> ps.setInt(1,driverId), rs -> new Vehicle(rs.getInt("vehicle_id"),rs.getInt("driver_id"),
                        rs.getString("registration_no"),rs.getString("make"),rs.getString("model"),
                        rs.getBigDecimal("battery_capacity_kwh")));
    }

    @Override
    public Invoice findInvoiceBySession(int sessionId) throws SmartEVException {
        List<Invoice> rows = mapRows("SELECT invoice_id,session_id,driver_id,amount,payment_status FROM Invoice WHERE session_id=?",
                ps -> ps.setInt(1,sessionId), rs -> new Invoice(rs.getInt("invoice_id"),rs.getInt("session_id"),
                        rs.getInt("driver_id"),rs.getBigDecimal("amount"),rs.getString("payment_status")));
        if (rows.isEmpty()) throw new RecordNotFoundException("Invoice for session " + sessionId + " not found.");
        return rows.get(0);
    }

    @Override
    public void exportInvoices(String path) throws SmartEVException {
        String sql = "SELECT i.invoice_id, i.session_id, d.full_name, i.amount, i.payment_status, i.issued_at "
                + "FROM Invoice i JOIN Driver d ON d.driver_id=i.driver_id ORDER BY i.invoice_id";
        try (PreparedStatement ps = connection().prepareStatement(sql);
             ResultSet rs = ps.executeQuery();
             java.io.BufferedWriter writer = java.nio.file.Files.newBufferedWriter(java.nio.file.Path.of(path))) {
            writer.write("invoice_id,session_id,driver,amount,status,issued_at");
            writer.newLine();
            while (rs.next()) {
                for (int i = 1; i <= 6; i++) {
                    if (i > 1) writer.write(',');
                    writer.write(csvField(rs.getString(i)));
                }
                writer.newLine();
            }
        } catch (SQLException | IOException e) {
            throw new SmartEVException("CSV export failed: " + e.getMessage());
        }
    }

    private static String csvField(String value) {
        if (value == null) return "";
        return "\"" + value.replace("\"", "\"\"") + "\"";
    }

    @FunctionalInterface
    private interface Binder {
        void bind(PreparedStatement ps) throws SQLException;
    }

    @FunctionalInterface
    private interface RowMapper<T> { T map(ResultSet rs) throws SQLException; }

    private <T> List<T> mapRows(String sql, Binder binder, RowMapper<T> mapper)
            throws SmartEVException {
        List<T> rows = new ArrayList<>();
        try (PreparedStatement ps = connection().prepareStatement(sql)) {
            binder.bind(ps);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) rows.add(mapper.map(rs));
            }
            return rows;
        } catch (SQLException e) {
            throw new SmartEVException("Database query failed: " + e.getMessage());
        }
    }

    private List<String> query(String sql, Binder binder)
            throws SmartEVException {

        List<String> out = new ArrayList<>();

        try (PreparedStatement ps = connection().prepareStatement(sql)) {

            binder.bind(ps);

            try (ResultSet rs = ps.executeQuery()) {

                ResultSetMetaData md = rs.getMetaData();

                while (rs.next()) {

                    StringJoiner j = new StringJoiner(" | ");

                    for (int i = 1; i <= md.getColumnCount(); i++) {
                        j.add(String.valueOf(rs.getObject(i)));
                    }

                    out.add(j.toString());
                }
            }

            return out;

        } catch (SQLException e) {
            throw new SmartEVException(
                    "Database query failed: " + e.getMessage());
        }
    }

    private boolean exists(String table, String idColumn, int id) throws SQLException {
        String sql = "SELECT 1 FROM " + table + " WHERE " + idColumn + "=?";
        try (PreparedStatement ps = connection().prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) { return rs.next(); }
        }
    }

    private void requireExists(String table, String idColumn, int id) throws SmartEVException {
        try {
            if (!exists(table, idColumn, id)) throw new RecordNotFoundException(table + " record " + id + " not found.");
        } catch (SQLException e) { throw new SmartEVException("Unable to verify " + table + " record: " + e.getMessage()); }
    }

    private static void validateChargerStatus(String status) throws ValidationException {
        if (status == null || !Set.of("AVAILABLE", "IN_USE", "MAINTENANCE").contains(status.trim().toUpperCase(Locale.ROOT)))
            throw new ValidationException("Status must be AVAILABLE, IN_USE or MAINTENANCE.");
    }

    private static int key(PreparedStatement ps) throws SQLException {

        try (ResultSet rs = ps.getGeneratedKeys()) {

            if (rs.next()) {
                return rs.getInt(1);
            }

            throw new SQLException("No generated key returned.");
        }
    }

    private static void validateText(String s, String label)
            throws ValidationException {

        if (s == null || s.isBlank()) {
            throw new ValidationException(
                    label + " cannot be empty.");
        }
    }

    private static void positive(BigDecimal n, String label)
            throws ValidationException {

        if (n == null || n.signum() <= 0) {
            throw new ValidationException(
                    label + " must be greater than zero.");
        }
    }

    private static void rollback(Connection c) {

        try {
            if (c != null) {
                c.rollback();
            }
        } catch (SQLException ignored) {
        }
    }

    private static void restore(Connection c) {

        try {
            if (c != null) {
                c.setAutoCommit(true);
            }
        } catch (SQLException ignored) {
        }
    }
}