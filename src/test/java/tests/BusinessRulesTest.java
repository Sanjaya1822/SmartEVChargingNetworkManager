package tests;

import dao.SmartEVService;
import dao.SmartEVServiceImpl;
import exception.*;
import org.junit.jupiter.api.*;
import util.DBConnection;

import java.math.BigDecimal;
import java.sql.*;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/** Integration tests against the isolated SmartEVDB_Test database. */
class BusinessRulesTest {
    private final SmartEVService service = new SmartEVServiceImpl();
    private int stationId, connectorId, driverId, vehicleId, chargerId;

    @BeforeEach
    void setUp() throws Exception {
        System.setProperty("smartev.db.config", "src/test/resources/db-test.properties");
        DBConnection.close();
        try (Connection c = DBConnection.getConnection(); Statement st = c.createStatement()) {
            // Never clear anything except a test database.
            assertTrue(c.getCatalog().endsWith("_Test"), "Refusing to clear " + c.getCatalog());
            st.executeUpdate("SET FOREIGN_KEY_CHECKS=0");
            for (String table : List.of("Invoice", "ChargingSession", "Reservation", "VehicleConnector", "Vehicle", "Charger", "Driver", "ConnectorType", "Station"))
                st.executeUpdate("DELETE FROM " + table);
            st.executeUpdate("ALTER TABLE Station AUTO_INCREMENT=1");
            st.executeUpdate("ALTER TABLE ConnectorType AUTO_INCREMENT=1");
            st.executeUpdate("ALTER TABLE Driver AUTO_INCREMENT=1");
            st.executeUpdate("ALTER TABLE Charger AUTO_INCREMENT=1");
            st.executeUpdate("ALTER TABLE Vehicle AUTO_INCREMENT=1");
            st.executeUpdate("ALTER TABLE Reservation AUTO_INCREMENT=1");
            st.executeUpdate("ALTER TABLE ChargingSession AUTO_INCREMENT=1");
            st.executeUpdate("ALTER TABLE Invoice AUTO_INCREMENT=1");
            st.executeUpdate("SET FOREIGN_KEY_CHECKS=1");
        }
        stationId = service.addStation("Test Station", "Coimbatore", "Test Road", "Test Operator");
        connectorId = insertConnector("CCS2");
        driverId = service.registerDriver("Test Driver", "test@example.com", "9876543210", new BigDecimal("1000.00"));
        vehicleId = service.registerVehicle(driverId, "TN01AB1234", "Tata", "Nexon", new BigDecimal("40.00"), List.of(connectorId));
        chargerId = service.addCharger(stationId, connectorId, new BigDecimal("60"), new BigDecimal("18.50"), "AVAILABLE");
    }

    @AfterEach
    void tearDown() throws Exception { DBConnection.close(); System.clearProperty("smartev.db.config"); }

    private int insertConnector(String name) throws SQLException {
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(
                "INSERT INTO ConnectorType(type_name,description) VALUES(?,?)", Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, name); ps.setString(2, name + " connector"); ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) { rs.next(); return rs.getInt(1); }
        }
    }

    private int scalar(String sql, int id) throws SQLException {
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setInt(1, id); try (ResultSet rs = ps.executeQuery()) { rs.next(); return rs.getInt(1); }
        }
    }

    private BigDecimal decimal(String sql, int id) throws SQLException {
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setInt(1, id); try (ResultSet rs = ps.executeQuery()) { rs.next(); return rs.getBigDecimal(1); }
        }
    }

    private String status(int reservation) throws SQLException {
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement("SELECT status FROM Reservation WHERE reservation_id=?")) {
            ps.setInt(1, reservation); try (ResultSet rs = ps.executeQuery()) { assertTrue(rs.next()); return rs.getString(1); }
        }
    }

    private LocalDateTime future(int days, int hour) { return LocalDateTime.now().plusDays(days).withHour(hour).withMinute(0).withSecond(0).withNano(0); }

    @Test void tc01_nonOverlappingReservationIsRequested() throws Exception {
        int id = service.reserve(vehicleId, chargerId, future(2, 9), future(2, 10));
        assertEquals("REQUESTED", status(id));
    }

    @Test void tc02_overlappingReservationThrowsConflict() throws Exception {
        service.reserve(vehicleId, chargerId, future(2, 9), future(2, 11));
        assertThrows(ReservationConflictException.class, () -> service.reserve(vehicleId, chargerId, future(2, 10), future(2, 12)));
    }

    @Test void tc03_backToBackReservationIsAllowed() throws Exception {
        service.reserve(vehicleId, chargerId, future(2, 9), future(2, 10));
        assertDoesNotThrow(() -> service.reserve(vehicleId, chargerId, future(2, 10), future(2, 11)));
    }

    @Test void tc04_compatibleConnectorIsAllowed() {
        assertDoesNotThrow(() -> service.reserve(vehicleId, chargerId, future(2, 9), future(2, 10)));
    }

    @Test void tc05_incompatibleConnectorThrows() throws Exception {
        int other = insertConnector("CHADEMO");
        int otherCharger = service.addCharger(stationId, other, new BigDecimal("50"), new BigDecimal("17"), "AVAILABLE");
        assertThrows(IncompatibleConnectorException.class, () -> service.reserve(vehicleId, otherCharger, future(2, 9), future(2, 10)));
    }

    @Test void tc06_availableChargerCanBeReserved() {
        assertDoesNotThrow(() -> service.reserve(vehicleId, chargerId, future(2, 9), future(2, 10)));
    }

    @Test void tc07_maintenanceChargerCannotBeReserved() throws Exception {
        service.updateChargerStatus(chargerId, "MAINTENANCE");
        assertThrows(ChargerUnavailableException.class, () -> service.reserve(vehicleId, chargerId, future(2, 9), future(2, 10)));
    }

    @Test void tc08_inUseChargerCanTakeFutureSlot() throws Exception {
        service.updateChargerStatus(chargerId, "IN_USE");
        assertDoesNotThrow(() -> service.reserve(vehicleId, chargerId, future(3, 9), future(3, 10)));
    }

    @Test void tc09_confirmMovesRequestedToConfirmed() throws Exception {
        int id = service.reserve(vehicleId, chargerId, future(2, 9), future(2, 10));
        service.confirmReservation(id); assertEquals("CONFIRMED", status(id));
    }

    @Test void tc10_confirmingNonRequestedThrowsValidation() throws Exception {
        int id = service.reserve(vehicleId, chargerId, future(2, 9), future(2, 10));
        service.confirmReservation(id);
        assertThrows(ValidationException.class, () -> service.confirmReservation(id));
    }

    @Test void tc11_requestedReservationCanBeCancelled() throws Exception {
        int id = service.reserve(vehicleId, chargerId, future(2, 9), future(2, 10));
        service.cancelReservation(id); assertEquals("CANCELLED", status(id));
    }

    @Test void tc12_completedSessionCreatesInvoiceWithRoundedAmount() throws Exception {
        int r = service.reserve(vehicleId, chargerId, future(2, 9), future(2, 11));
        service.confirmReservation(r);
        int session = service.startSession(r);
        BigDecimal amount = service.endSession(session, new BigDecimal("0.667"));
        assertEquals(new BigDecimal("12.34"), amount);
        assertEquals(1, scalar("SELECT COUNT(*) FROM Invoice WHERE session_id=? AND amount=12.34", session));
        assertEquals("COMPLETED", status(r));
    }

    @Test void tc13_secondInvoiceCalculation() throws Exception {
        service.updateCharger(chargerId, connectorId, new BigDecimal("60"), new BigDecimal("20"), "AVAILABLE");
        int r = service.reserve(vehicleId, chargerId, future(2, 9), future(2, 11)); service.confirmReservation(r);
        int session = service.startSession(r);
        assertEquals(new BigDecimal("440.00"), service.endSession(session, new BigDecimal("22")));
    }

    @Test void tc14_settleInvoiceDebitsWallet() throws Exception {
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement("UPDATE Driver SET wallet_balance=0 WHERE driver_id=?")) { ps.setInt(1, driverId); ps.executeUpdate(); }
        int r = service.reserve(vehicleId, chargerId, future(2, 9), future(2, 11)); service.confirmReservation(r);
        int session = service.startSession(r); service.endSession(session, new BigDecimal("10"));
        int invoice = scalar("SELECT invoice_id FROM Invoice WHERE session_id=?", session);
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement("UPDATE Driver SET wallet_balance=1000 WHERE driver_id=?")) { ps.setInt(1, driverId); ps.executeUpdate(); }
        service.settleInvoice(invoice);
        assertEquals(new BigDecimal("815.00"), decimal("SELECT wallet_balance FROM Driver WHERE driver_id=?", driverId));
        assertEquals(1, scalar("SELECT COUNT(*) FROM Invoice WHERE invoice_id=? AND payment_status='PAID'", invoice));
    }

    @Test void tc15_insufficientWalletLeavesBalanceUnchanged() throws Exception {
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement("UPDATE Driver SET wallet_balance=1 WHERE driver_id=?")) { ps.setInt(1, driverId); ps.executeUpdate(); }
        int r = service.reserve(vehicleId, chargerId, future(2, 9), future(2, 11)); service.confirmReservation(r);
        int session = service.startSession(r); service.endSession(session, new BigDecimal("10"));
        int invoice = scalar("SELECT invoice_id FROM Invoice WHERE session_id=?", session);
        assertThrows(InsufficientWalletException.class, () -> service.settleInvoice(invoice));
        assertEquals(new BigDecimal("1.00"), decimal("SELECT wallet_balance FROM Driver WHERE driver_id=?", driverId));
    }

    @Test void tc16_emptyStationNameRejected() { assertThrows(ValidationException.class, () -> service.addStation(" ", "City", "Address", "Operator")); }
    @Test void tc17_invalidEmailRejected() { assertThrows(ValidationException.class, () -> service.registerDriver("Bad Email", "not-an-email", "9876543210", BigDecimal.TEN)); }
    @Test void tc18_negativeWalletRejected() { assertThrows(ValidationException.class, () -> service.registerDriver("Bad Wallet", "bad@example.com", "9876543210", new BigDecimal("-1"))); }
    @Test void tc19_zeroEnergyRejected() { assertThrows(ValidationException.class, () -> service.endSession(99999, BigDecimal.ZERO)); }
    @Test void tc20_negativeEnergyRejected() { assertThrows(ValidationException.class, () -> service.endSession(99999, new BigDecimal("-1"))); }
    @Test void tc21_endBeforeStartRejected() { assertThrows(ValidationException.class, () -> service.reserve(vehicleId, chargerId, future(2, 11), future(2, 10))); }
    @Test void tc22_blankChargerStatusRejected() { assertThrows(ValidationException.class, () -> service.addCharger(stationId, connectorId, BigDecimal.TEN, BigDecimal.ONE, " ")); }
    @Test void tc23_nonexistentStationThrowsNotFound() { assertThrows(RecordNotFoundException.class, () -> service.deleteStation(999999)); }
    @Test void tc24_nonexistentChargerThrowsNotFound() { assertThrows(RecordNotFoundException.class, () -> service.updateChargerStatus(999999, "AVAILABLE")); }
    @Test void tc25_nonexistentVehicleThrowsNotFound() { assertThrows(RecordNotFoundException.class, () -> service.reserve(999999, chargerId, future(2, 9), future(2, 10))); }
    @Test void tc26_nonexistentReservationThrowsNotFound() { assertThrows(RecordNotFoundException.class, () -> service.confirmReservation(999999)); }
    @Test void tc27_nonexistentSessionThrowsNotFound() { assertThrows(RecordNotFoundException.class, () -> service.endSession(999999, BigDecimal.ONE)); }
    @Test void tc28_nonexistentInvoiceThrowsNotFound() { assertThrows(RecordNotFoundException.class, () -> service.settleInvoice(999999)); }
    @Test void tc29_r1ReturnsStationUtilisationRows() throws Exception {
        int r = service.reserve(vehicleId, chargerId, future(2, 9), future(2, 10));
        service.confirmReservation(r);
        assertFalse(service.reportUtilisation(future(1, 0).toLocalDate(), future(3, 0).toLocalDate()).isEmpty());
    }

    @Test void tc30_r2IncludesZeroRevenueCity() throws Exception {
        assertTrue(service.reportRevenueByCity().stream().anyMatch(row -> row.city().equals("Coimbatore")));
    }

    @Test void tc31_r3IncludesDriverEnergyRows() throws Exception {
        assertFalse(service.reportEnergyByDriver().isEmpty());
    }

    @Test void tc32_nonexistentDriverIsNotFound() {
        assertThrows(RecordNotFoundException.class, () -> service.registerVehicle(999999, "TN99ZZ9999", "Test", "Car", BigDecimal.TEN, List.of(connectorId)));
    }

    @Test void tc33_nonexistentConnectorIsNotFound() {
        assertThrows(RecordNotFoundException.class, () -> service.addCharger(stationId, 999999, BigDecimal.TEN, BigDecimal.ONE, "AVAILABLE"));
    }

    @Test void tc34_nonexistentChargerOnReservationIsNotFound() {
        assertThrows(RecordNotFoundException.class, () -> service.reserve(vehicleId, 999999, future(2, 9), future(2, 10)));
    }

    @Test void tc35_invalidPhoneRejected() { assertThrows(ValidationException.class, () -> service.registerDriver("Bad Phone", "phone@example.com", "12345", BigDecimal.TEN)); }

    @Test void tc36_startingMaintenanceChargerIsRejected() throws Exception {
        int r = service.reserve(vehicleId, chargerId, future(2, 9), future(2, 10));
        service.confirmReservation(r); service.updateChargerStatus(chargerId, "MAINTENANCE");
        assertThrows(ChargerUnavailableException.class, () -> service.startSession(r));
    }


    @Test
    void tc37_settleInvoiceTwiceIsIdempotent() throws Exception {
        int reservation = service.reserve(vehicleId, chargerId, future(2, 9), future(2, 11));
        service.confirmReservation(reservation);
        int session = service.startSession(reservation);
        service.endSession(session, new BigDecimal("2"));
        int invoice = scalar("SELECT invoice_id FROM Invoice WHERE session_id=?", session);
        service.settleInvoice(invoice);
        BigDecimal afterFirst = decimal("SELECT wallet_balance FROM Driver WHERE driver_id=?", driverId);
        service.settleInvoice(invoice);
        BigDecimal afterSecond = decimal("SELECT wallet_balance FROM Driver WHERE driver_id=?", driverId);
        assertEquals(afterFirst, afterSecond);
    }

    @Test
    void tc38_endSessionInsufficientWalletLeavesInvoiceUnpaid() throws Exception {
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(
                "UPDATE Driver SET wallet_balance=0 WHERE driver_id=?")) {
            ps.setInt(1, driverId); ps.executeUpdate();
        }
        int reservation = service.reserve(vehicleId, chargerId, future(2, 9), future(2, 11));
        service.confirmReservation(reservation);
        int session = service.startSession(reservation);
        service.endSession(session, new BigDecimal("5"));
        assertEquals(new BigDecimal("0.00"),
                decimal("SELECT wallet_balance FROM Driver WHERE driver_id=?", driverId));
        assertEquals(1, scalar("SELECT COUNT(*) FROM Invoice WHERE session_id=? AND payment_status='UNPAID'", session));
    }

    @Test
    void tc39_cancellingCompletedReservationIsRejected() throws Exception {
        int reservation = service.reserve(vehicleId, chargerId, future(2, 9), future(2, 11));
        service.confirmReservation(reservation);
        int session = service.startSession(reservation);
        service.endSession(session, new BigDecimal("1"));
        assertThrows(RecordNotFoundException.class, () -> service.cancelReservation(reservation));
    }

    @Test
    void tc40_startSessionOnRequestedReservationIsRejected() throws Exception {
        int reservation = service.reserve(vehicleId, chargerId, future(2, 9), future(2, 11));
        assertThrows(ValidationException.class, () -> service.startSession(reservation));
    }
    @Test
    void tc41_reportsReturnExactSeededValuesAndRanking() throws Exception {
        LocalDateTime start = future(2, 9);
        LocalDateTime end = future(2, 10);
        int reservation = service.reserve(vehicleId, chargerId, start, end);
        service.confirmReservation(reservation);
        int session = service.startSession(reservation);
        service.endSession(session, new BigDecimal("2.000"));

        int zeroStation = service.addStation("Zero Revenue Station", "Test Zero City",
                "Zero Road", "Test Operator");

        var utilisation = service.reportUtilisation(start.toLocalDate(), start.toLocalDate().plusDays(1));
        var stationRow = utilisation.stream()
                .filter(x -> x.city().equals("Coimbatore")).findFirst().orElseThrow();
        assertEquals(new BigDecimal("4.17"), stationRow.utilisationPct());

        var revenue = service.reportRevenueByCity();
        assertEquals(new BigDecimal("37.00"), revenue.stream()
                .filter(x -> x.city().equals("Coimbatore")).findFirst().orElseThrow().totalRevenue());
        assertEquals(new BigDecimal("0.00"), revenue.stream()
                .filter(x -> x.city().equals("Test Zero City")).findFirst().orElseThrow().totalRevenue());

        var energy = service.reportEnergyByDriver();
        assertEquals("Test Driver", energy.get(0).driverName());
        assertEquals(new BigDecimal("2.000"), energy.get(0).totalKwh());
    }

    @Test
    void tc42_cancellingDuringChargingIsRejected() throws Exception {
        int reservation = service.reserve(vehicleId, chargerId, future(2, 9), future(2, 10));
        service.confirmReservation(reservation);
        service.startSession(reservation);
        assertThrows(ValidationException.class, () -> service.cancelReservation(reservation));
        assertEquals("CONFIRMED", status(reservation));
    }

    @Test
    void tc43_busyChargerCannotStartSecondSession() throws Exception {
        int first = service.reserve(vehicleId, chargerId, future(2, 9), future(2, 10));
        int second = service.reserve(vehicleId, chargerId, future(2, 10), future(2, 11));
        service.confirmReservation(first);
        service.confirmReservation(second);
        service.startSession(first);
        assertThrows(ChargerUnavailableException.class, () -> service.startSession(second));
        service.updateChargerStatus(chargerId, "AVAILABLE");
        assertThrows(ChargerUnavailableException.class, () -> service.startSession(second));
    }

}
