package main;

import dao.SmartEVService;
import dao.SmartEVServiceImpl;
import entity.*;
import exception.SmartEVException;
import util.DBConnection;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.List;
import java.util.Scanner;
import java.util.NoSuchElementException;
import exception.*;

public class MainModule {

    private static final Scanner in = new Scanner(System.in);
    private static final SmartEVService service = new SmartEVServiceImpl();

    private static final DateTimeFormatter FORMAT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    public static void main(String[] args) {

        System.out.println("==========================================");
        System.out.println("     SMART EV CHARGING NETWORK MANAGER");
        System.out.println("==========================================");

        boolean running = true;

        while (running) {

            System.out.println("\n1. Add station  2. Add charger  3. List stations");
            System.out.println("4. Register driver  5. List drivers  6. Register vehicle");
            System.out.println("7. Search chargers  8. Reserve charger  9. Cancel reservation");
            System.out.println("10. Start charging  11. End charging  12. Settle invoice");
            System.out.println("13. R1 Station utilisation  14. R2 Revenue by city  15. R3 Energy by driver");
            System.out.println("16. Export invoices CSV");
            System.out.println("23. Confirm reservation");
            System.out.println("24. List connector types  25. List chargers by station");
            System.out.println("26. List reservations  27. List reservations by driver");
            System.out.println("28. List charging sessions  29. List invoices");
            System.out.println("30. List vehicles by driver");
            System.out.println("17. Update station  18. Delete station");
            System.out.println("19. Update charger status  20. Delete charger");
            System.out.println("21. Update charger  22. Search stations");
            System.out.println("0. Exit");

            int choice;
            try {
                choice = readInt("Choose: ");
            } catch (NoSuchElementException endOfInput) {
                running = false;
                break;
            }

            try {
                switch (choice) {

                    case 1 -> addStation();

                    case 2 -> addCharger();

                    case 3 -> print(service.listStations());

                    case 4 -> registerDriver();

                    case 5 -> print(service.listDrivers());

                    case 6 -> registerVehicle();

                    case 7 -> search();

                    case 8 -> reserve();

                    case 9 -> service.cancelReservation(
                            readInt("Reservation ID: ")
                    );

                    case 10 -> {
                        int reservationId = readInt("Reservation ID: ");
                        int sessionId = service.startSession(reservationId);
                        System.out.println("Charging started. Session ID: " + sessionId);
                    }

                    case 11 -> {
                        int sessionId = readInt("Session ID: ");
                        BigDecimal amount = service.endSession(
                                sessionId, readDecimal("Energy delivered (kWh): "));
                        Invoice invoice = service.findInvoiceBySession(sessionId);
                        System.out.println("Session ID: " + sessionId);
                        System.out.println("Invoice ID: " + invoice.getInvoiceId());
                        System.out.println("Amount: ₹" + amount);
                        System.out.println("Payment status: " + invoice.getPaymentStatus());
                    }

                    case 12 -> service.settleInvoice(
                            readInt("Invoice ID: ")
                    );

                    case 13 -> print(service.reportUtilisation(
                            LocalDate.parse(read("Report start date (yyyy-MM-dd): ")),
                            LocalDate.parse(read("Report end date (yyyy-MM-dd): "))
                    ));

                    case 14 -> print(service.reportRevenueByCity());

                    case 15 -> print(service.reportEnergyByDriver());

                    case 16 -> {
                        service.exportInvoices("invoices.csv");
                        System.out.println("Exported invoices.csv");
                    }

                    case 17 -> service.updateStation(
                            readInt("Station ID: "),
                            read("Name: "),
                            read("City: "),
                            read("Address: "),
                            read("Operator: ")
                    );

                    case 18 -> service.deleteStation(
                            readInt("Station ID: ")
                    );

                    case 19 -> service.updateChargerStatus(
                            readInt("Charger ID: "),
                            read("New status: ")
                    );

                    case 20 -> service.deleteCharger(
                            readInt("Charger ID: ")
                    );

                    case 21 -> service.updateCharger(
                            readInt("Charger ID: "),
                            readInt("Connector type ID: "),
                            readDecimal("Power kW: "),
                            readDecimal("Tariff per kWh: "),
                            read("Status: ")
                    );

                    case 22 -> print(
                            service.searchStations(
                                    read("City (blank for all): ")
                            )
                    );

                    case 23 -> service.confirmReservation(readInt("Reservation ID: "));
                    case 24 -> print(service.listConnectorTypes());
                    case 25 -> print(service.listChargersByStation(readInt("Station ID: ")));
                    case 26 -> print(service.listReservations());
                    case 27 -> print(service.listReservationsByDriver(readInt("Driver ID: ")));
                    case 28 -> print(service.listSessions());
                    case 29 -> {
                        String filter = read("Show unpaid only? (Y/N): ");
                        print(service.listInvoices(filter.equalsIgnoreCase("Y")));
                    }
                    case 30 -> print(service.listVehiclesByDriver(readInt("Driver ID: ")));

                    case 0 -> running = false;

                    default -> System.out.println("Invalid menu option.");
                }

            } catch (ReservationConflictException e) {
                System.out.println("Reservation conflict: " + e.getMessage());
            } catch (IncompatibleConnectorException e) {
                System.out.println("Connector mismatch: " + e.getMessage());
            } catch (ChargerUnavailableException e) {
                System.out.println("Charger unavailable: " + e.getMessage());
            } catch (InsufficientWalletException e) {
                System.out.println("Insufficient wallet balance: " + e.getMessage());
            } catch (RecordNotFoundException e) {
                System.out.println("Record not found: " + e.getMessage());
            } catch (ValidationException e) {
                System.out.println("Please check your input: " + e.getMessage());
            } catch (SmartEVException e) {
                System.out.println("Operation failed: " + e.getMessage());

            } catch (Exception e) {
                System.out.println(
                        "Invalid input or unexpected error: " + e.getMessage()
                );
            }
        }

        try {
            DBConnection.close();
        } catch (Exception ignored) {
        }

        System.out.println("Thank you for using Smart EV Manager.");
    }

    // Add station
    private static void addStation() throws SmartEVException {

        int id = service.addStation(
                read("Name: "),
                read("City: "),
                read("Address: "),
                read("Operator: ")
        );

        System.out.println("Station created. ID: " + id);
    }

    // Add charger
    private static void addCharger() throws SmartEVException {

        int id = service.addCharger(
                readInt("Station ID: "),
                readInt("Connector type ID: "),
                readDecimal("Power kW: "),
                readDecimal("Tariff per kWh: "),
                read("Status (AVAILABLE/MAINTENANCE): ")
        );

        System.out.println("Charger created. ID: " + id);
    }

    // Register driver
    private static void registerDriver() throws SmartEVException {

        int id = service.registerDriver(
                read("Full name: "),
                read("Email: "),
                read("Phone: "),
                readDecimal("Opening wallet balance: ")
        );

        System.out.println("Driver registered. ID: " + id);
    }

    // Register vehicle
    private static void registerVehicle() throws SmartEVException {

        int driver = readInt("Driver ID: ");

        String reg = read("Registration number: ");
        String make = read("Make: ");
        String model = read("Model: ");

        BigDecimal battery = readDecimal("Battery capacity kWh: ");

        String[] ids = read(
                "Supported connector IDs (comma-separated): "
        ).split(",");

        List<Integer> connectors = Arrays.stream(ids)
                .map(String::trim)
                .map(Integer::parseInt)
                .toList();

        System.out.println(
                "Vehicle registered. ID: " +
                service.registerVehicle(
                        driver, reg, make, model, battery, connectors
                )
        );
    }

    // Search chargers
    private static void search() throws SmartEVException {

        print(
                service.searchChargers(
                        read("City (blank for all): "),
                        read("Connector type (blank for all): ")
                )
        );
    }

    // Reserve charger
    private static void reserve() throws SmartEVException {

        int vehicle = readInt("Vehicle ID: ");
        int charger = readInt("Charger ID: ");

        LocalDateTime start = LocalDateTime.parse(
                read("Start (yyyy-MM-dd HH:mm): "),
                FORMAT
        );

        LocalDateTime end = LocalDateTime.parse(
                read("End (yyyy-MM-dd HH:mm): "),
                FORMAT
        );

        int reservationId = service.reserve(vehicle, charger, start, end);
        System.out.println("Reservation requested. ID: " + reservationId
                + ", status REQUESTED. Use option 23 to confirm.");
    }

    // Read string input
    private static String read(String label) {

        System.out.print(label);
        return in.nextLine().trim();
    }

    // Read integer input
    private static int readInt(String label) {

        while (true) {
            try {
                return Integer.parseInt(read(label));

            } catch (NumberFormatException e) {
                System.out.println("Enter a valid whole number.");
            }
        }
    }

    // Read decimal input
    private static BigDecimal readDecimal(String label) {

        while (true) {
            try {
                return new BigDecimal(read(label));

            } catch (NumberFormatException e) {
                System.out.println("Enter a valid decimal number.");
            }
        }
    }

    // Display entity and report rows in the console layer.
    private static void print(List<?> rows) {
        if (rows.isEmpty()) {
            System.out.println("No records found.");
            return;
        }
        for (Object row : rows) {
            if (row instanceof Station x) {
                System.out.printf("Station #%d | %s | %s | %s | %s%n",
                        x.getStationId(), x.getName(), x.getCity(), x.getAddress(), x.getOperatorName());
            } else if (row instanceof Charger x) {
                System.out.printf("Charger #%d | station=%d | connector=%d | %.2f kW | ₹%.2f/kWh | %s%n",
                        x.getChargerId(), x.getStationId(), x.getConnectorTypeId(),
                        x.getPowerKw(), x.getTariffPerKwh(), x.getStatus());
            } else if (row instanceof Driver x) {
                System.out.printf("Driver #%d | %s | %s | %s | wallet ₹%.2f%n",
                        x.getDriverId(), x.getFullName(), x.getEmail(), x.getPhone(), x.getWalletBalance());
            } else if (row instanceof Vehicle x) {
                System.out.printf("Vehicle #%d | driver=%d | %s | %s %s | %.2f kWh%n",
                        x.getVehicleId(), x.getDriverId(), x.getRegistrationNo(), x.getMake(),
                        x.getModel(), x.getBatteryCapacityKwh());
            } else if (row instanceof Reservation x) {
                System.out.printf("Reservation #%d | vehicle=%d | charger=%d | %s to %s | %s%n",
                        x.getReservationId(), x.getVehicleId(), x.getChargerId(),
                        x.getStartTime(), x.getEndTime(), x.getStatus());
            } else if (row instanceof ChargingSession x) {
                System.out.printf("Session #%d | reservation=%d | %s | energy=%s kWh%n",
                        x.getSessionId(), x.getReservationId(), x.getStatus(), x.getEnergyKwh());
            } else if (row instanceof Invoice x) {
                System.out.printf("Invoice #%d | session=%d | driver=%d | ₹%.2f | %s%n",
                        x.getInvoiceId(), x.getSessionId(), x.getDriverId(), x.getAmount(), x.getPaymentStatus());
            } else if (row instanceof ConnectorType x) {
                System.out.printf("Connector #%d | %s | %s%n",
                        x.getConnectorTypeId(), x.getTypeName(), x.getDescription());
            } else if (row instanceof StationUtilisation x) {
                System.out.printf("%s (%s) | utilisation %.2f%%%n",
                        x.stationName(), x.city(), x.utilisationPct());
            } else if (row instanceof CityRevenue x) {
                System.out.printf("%s | revenue ₹%.2f%n", x.city(), x.totalRevenue());
            } else if (row instanceof DriverEnergy x) {
                System.out.printf("%s | energy %.3f kWh%n", x.driverName(), x.totalKwh());
            } else {
                System.out.println(row);
            }
        }
    }
}
