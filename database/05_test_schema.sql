CREATE DATABASE IF NOT EXISTS SmartEVDB_Test;
USE SmartEVDB_Test;

DROP VIEW IF EXISTS vw_invoice_revenue;
DROP TABLE IF EXISTS Invoice;
DROP TABLE IF EXISTS ChargingSession;
DROP TABLE IF EXISTS Reservation;
DROP TABLE IF EXISTS VehicleConnector;
DROP TABLE IF EXISTS Vehicle;
DROP TABLE IF EXISTS Driver;
DROP TABLE IF EXISTS Charger;
DROP TABLE IF EXISTS ConnectorType;
DROP TABLE IF EXISTS Station;

CREATE TABLE Station (
  station_id INT AUTO_INCREMENT PRIMARY KEY,
  name VARCHAR(100) NOT NULL,
  city VARCHAR(80) NOT NULL,
  address VARCHAR(255) NOT NULL,
  operator_name VARCHAR(100) NOT NULL,
  UNIQUE(name, city)
);
CREATE TABLE ConnectorType (
  connector_type_id INT AUTO_INCREMENT PRIMARY KEY,
  type_name VARCHAR(40) NOT NULL UNIQUE,
  description VARCHAR(255)
);
CREATE TABLE Charger (
  charger_id INT AUTO_INCREMENT PRIMARY KEY,
  station_id INT NOT NULL,
  connector_type_id INT NOT NULL,
  power_kw DECIMAL(7,2) NOT NULL,
  tariff_per_kwh DECIMAL(10,2) NOT NULL,
  status ENUM('AVAILABLE','IN_USE','MAINTENANCE') NOT NULL DEFAULT 'AVAILABLE',
  CONSTRAINT fk_charger_station FOREIGN KEY(station_id) REFERENCES Station(station_id),
  CONSTRAINT fk_charger_connector FOREIGN KEY(connector_type_id) REFERENCES ConnectorType(connector_type_id),
  CHECK(power_kw > 0), CHECK(tariff_per_kwh >= 0)
);
CREATE TABLE Driver (
  driver_id INT AUTO_INCREMENT PRIMARY KEY,
  full_name VARCHAR(100) NOT NULL,
  email VARCHAR(120) NOT NULL UNIQUE,
  phone VARCHAR(20) NOT NULL,
  wallet_balance DECIMAL(12,2) NOT NULL DEFAULT 0,
  CHECK(wallet_balance >= 0)
);
CREATE TABLE Vehicle (
  vehicle_id INT AUTO_INCREMENT PRIMARY KEY,
  driver_id INT NOT NULL,
  registration_no VARCHAR(20) NOT NULL UNIQUE,
  make VARCHAR(60) NOT NULL,
  model VARCHAR(60) NOT NULL,
  battery_capacity_kwh DECIMAL(8,2) NOT NULL,
  FOREIGN KEY(driver_id) REFERENCES Driver(driver_id),
  CHECK(battery_capacity_kwh > 0)
);
CREATE TABLE VehicleConnector (
  vehicle_id INT NOT NULL,
  connector_type_id INT NOT NULL,
  PRIMARY KEY(vehicle_id, connector_type_id),
  FOREIGN KEY(vehicle_id) REFERENCES Vehicle(vehicle_id) ON DELETE CASCADE,
  FOREIGN KEY(connector_type_id) REFERENCES ConnectorType(connector_type_id)
);
CREATE TABLE Reservation (
  reservation_id INT AUTO_INCREMENT PRIMARY KEY,
  vehicle_id INT NOT NULL,
  charger_id INT NOT NULL,
  start_time DATETIME NOT NULL,
  end_time DATETIME NOT NULL,
  status ENUM('REQUESTED','CONFIRMED','COMPLETED','CANCELLED') NOT NULL DEFAULT 'REQUESTED',
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  FOREIGN KEY(vehicle_id) REFERENCES Vehicle(vehicle_id),
  FOREIGN KEY(charger_id) REFERENCES Charger(charger_id),
  CHECK(end_time > start_time),
  INDEX idx_reservation_slot(charger_id, start_time, end_time, status)
);
CREATE TABLE ChargingSession (
  session_id INT AUTO_INCREMENT PRIMARY KEY,
  reservation_id INT NOT NULL UNIQUE,
  started_at DATETIME NOT NULL,
  ended_at DATETIME NULL,
  energy_kwh DECIMAL(10,3) NULL,
  status ENUM('IN_PROGRESS','COMPLETED') NOT NULL DEFAULT 'IN_PROGRESS',
  FOREIGN KEY(reservation_id) REFERENCES Reservation(reservation_id),
  CHECK(energy_kwh IS NULL OR energy_kwh >= 0)
);
CREATE TABLE Invoice (
  invoice_id INT AUTO_INCREMENT PRIMARY KEY,
  session_id INT NOT NULL UNIQUE,
  driver_id INT NOT NULL,
  amount DECIMAL(12,2) NOT NULL,
  issued_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  payment_status ENUM('UNPAID','PAID') NOT NULL DEFAULT 'UNPAID',
  FOREIGN KEY(session_id) REFERENCES ChargingSession(session_id),
  FOREIGN KEY(driver_id) REFERENCES Driver(driver_id),
  CHECK(amount >= 0)
);

CREATE OR REPLACE VIEW vw_invoice_revenue AS
SELECT s.city, COALESCE(SUM(i.amount),0) AS total_revenue
FROM Station s
JOIN Charger c ON c.station_id=s.station_id
JOIN Reservation r ON r.charger_id=c.charger_id
JOIN ChargingSession cs ON cs.reservation_id=r.reservation_id
JOIN Invoice i ON i.session_id=cs.session_id
WHERE i.payment_status='PAID'
GROUP BY s.city;
