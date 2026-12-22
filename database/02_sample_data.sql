USE SmartEVDB;
INSERT INTO Station(name,city,address,operator_name) VALUES
('Green Hub','Coimbatore','Avinashi Road','GreenCharge'),('Volt Point','Chennai','OMR','VoltOps'),
('Eco Station','Madurai','Anna Nagar','EcoGrid'),('Power Plaza','Salem','Five Roads','PowerNet'),
('Rapid Charge','Trichy','Cantonment','RapidEV');

INSERT INTO ConnectorType(type_name,description) VALUES
('CCS2','Combined Charging System Type 2'),('TYPE2','AC Type 2'),('CHADEMO','CHAdeMO DC'),
('GB/T','GB/T connector'),('CCS1','Combined Charging System Type 1');

INSERT INTO Driver(full_name,email,phone,wallet_balance) VALUES
('Arun Kumar','arun@example.com','9000000001',2037.75),('Priya S','priya@example.com','9000000002',1171.00),
('Karthik R','karthik@example.com','9000000003',2558.00),('Meena K','meena@example.com','9000000004',425.00),
('Rahul M','rahul@example.com','9000000005',690.00);

INSERT INTO Charger(station_id,connector_type_id,power_kw,tariff_per_kwh,status) VALUES
(1,1,60,18.50,'AVAILABLE'),(1,2,22,12.00,'AVAILABLE'),(2,1,120,20.00,'AVAILABLE'),
(3,3,50,17.00,'AVAILABLE'),(4,4,30,15.00,'MAINTENANCE'),
(5,2,11,10.00,'AVAILABLE'),(2,2,22,13.50,'AVAILABLE'),(3,1,90,19.00,'AVAILABLE');

INSERT INTO Vehicle(driver_id,registration_no,make,model,battery_capacity_kwh) VALUES
(1,'TN38AB1001','Tata','Nexon EV',40.50),(2,'TN09CD2002','MG','ZS EV',50.30),
(3,'TN58EF3003','Hyundai','Kona',39.20),(4,'TN30GH4004','BYD','Atto 3',60.50),
(5,'TN45IJ5005','Mahindra','XUV400',39.40);

INSERT INTO VehicleConnector VALUES
(1,1),(1,2),(2,1),(2,2),(3,1),(3,3),(4,1),(4,2),(5,2),(5,4);

INSERT INTO Reservation(vehicle_id,charger_id,start_time,end_time,status) VALUES
(1,1,'2026-11-01 09:00:00','2026-11-01 10:00:00','COMPLETED'),
(2,3,'2026-11-02 10:00:00','2026-11-02 11:00:00','COMPLETED'),
(3,4,'2026-11-03 11:00:00','2026-11-03 12:00:00','COMPLETED'),
(4,8,'2026-11-04 12:00:00','2026-11-04 13:00:00','COMPLETED'),
(5,6,'2026-11-05 13:00:00','2026-11-05 14:00:00','COMPLETED'),
(1,2,'2026-11-06 09:00:00','2026-11-06 10:00:00','COMPLETED'),
(2,7,'2026-11-07 10:00:00','2026-11-07 11:00:00','COMPLETED'),
(3,1,'2026-11-08 11:00:00','2026-11-08 12:00:00','COMPLETED'),
(4,3,'2026-11-09 12:00:00','2026-11-09 13:00:00','COMPLETED'),
(5,6,'2026-11-10 13:00:00','2026-11-10 14:00:00','COMPLETED'),
(1,1,'2026-12-20 09:00:00','2026-12-20 10:00:00','CONFIRMED'),
(2,3,'2026-12-21 10:00:00','2026-12-21 11:00:00','CONFIRMED'),
(3,4,'2026-12-22 11:00:00','2026-12-22 12:00:00','CONFIRMED'),
(4,8,'2026-12-23 12:00:00','2026-12-23 13:00:00','CONFIRMED'),
(5,6,'2026-12-24 13:00:00','2026-12-24 14:00:00','CONFIRMED'),
(1,2,'2026-12-25 09:00:00','2026-12-25 10:00:00','REQUESTED'),
(2,7,'2026-12-26 10:00:00','2026-12-26 11:00:00','CANCELLED');

INSERT INTO ChargingSession(reservation_id,started_at,ended_at,energy_kwh,status) VALUES
(1,'2026-11-01 09:00:00','2026-11-01 09:40:00',18.500,'COMPLETED'),
(2,'2026-11-02 10:00:00','2026-11-02 10:35:00',22.000,'COMPLETED'),
(3,'2026-11-03 11:00:00','2026-11-03 11:45:00',16.000,'COMPLETED'),
(4,'2026-11-04 12:00:00','2026-11-04 12:50:00',25.000,'COMPLETED'),
(5,'2026-11-05 13:00:00','2026-11-05 13:30:00',12.000,'COMPLETED'),
(6,'2026-11-06 09:00:00','2026-11-06 09:30:00',10.000,'COMPLETED'),
(7,'2026-11-07 10:00:00','2026-11-07 10:30:00',14.000,'COMPLETED'),
(8,'2026-11-08 11:00:00','2026-11-08 11:30:00',20.000,'COMPLETED'),
(9,'2026-11-09 12:00:00','2026-11-09 12:30:00',15.000,'COMPLETED'),
(10,'2026-11-10 13:00:00','2026-11-10 13:30:00',9.000,'COMPLETED');

INSERT INTO Invoice(session_id,driver_id,amount,payment_status) VALUES
(1,1,342.25,'PAID'),(2,2,440.00,'PAID'),(3,3,272.00,'PAID'),(4,4,475.00,'PAID'),
(5,5,120.00,'PAID'),(6,1,120.00,'PAID'),(7,2,189.00,'PAID'),
(8,3,370.00,'PAID'),(9,4,300.00,'PAID'),(10,5,90.00,'PAID');
