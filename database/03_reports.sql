USE SmartEVDB;
-- R1: utilisation = reserved hours / available charger-hours * 100.
-- Set the inclusive start date and exclusive end date below for the report period.
SET @period_start = '2026-11-01 00:00:00';
SET @period_end = '2026-12-01 00:00:00';
SELECT s.station_id, s.name, s.city,
       COALESCE(ROUND(100 * COALESCE(SUM(TIMESTAMPDIFF(SECOND,
           GREATEST(r.start_time, @period_start), LEAST(r.end_time, @period_end))) / 3600, 0)
       / NULLIF(COUNT(DISTINCT c.charger_id) * TIMESTAMPDIFF(SECOND, @period_start, @period_end) / 3600, 0), 2), 0) AS utilisation_pct
FROM Station s LEFT JOIN Charger c ON c.station_id=s.station_id
LEFT JOIN Reservation r ON r.charger_id=c.charger_id
  AND r.status IN ('CONFIRMED','COMPLETED')
  AND r.start_time < @period_end AND r.end_time > @period_start
GROUP BY s.station_id, s.name, s.city ORDER BY s.city, s.name;

-- R2: include every city, including cities with zero paid revenue.
SELECT s.city, COALESCE(SUM(i.amount), 0.00) AS total_revenue
FROM Station s
LEFT JOIN Charger c ON c.station_id=s.station_id
LEFT JOIN Reservation r ON r.charger_id=c.charger_id
LEFT JOIN ChargingSession cs ON cs.reservation_id=r.reservation_id
LEFT JOIN Invoice i ON i.session_id=cs.session_id AND i.payment_status='PAID'
GROUP BY s.city ORDER BY total_revenue DESC, s.city;

-- R3: energy consumed by driver.
SELECT d.driver_id, d.full_name, COALESCE(SUM(cs.energy_kwh),0) AS total_kwh
FROM Driver d LEFT JOIN Vehicle v ON v.driver_id=d.driver_id
LEFT JOIN Reservation r ON r.vehicle_id=v.vehicle_id
LEFT JOIN ChargingSession cs ON cs.reservation_id=r.reservation_id AND cs.status='COMPLETED'
GROUP BY d.driver_id,d.full_name ORDER BY total_kwh DESC;
