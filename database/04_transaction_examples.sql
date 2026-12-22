USE SmartEVDB;
-- COMMIT path: create a new UNPAID invoice for an existing completed session
-- that has not previously been invoiced. Run only when such a session exists.
START TRANSACTION;
SET @demo_driver = (SELECT driver_id FROM Driver ORDER BY driver_id LIMIT 1);
SET @demo_session = (SELECT cs.session_id FROM ChargingSession cs
  WHERE cs.status='COMPLETED'
    AND NOT EXISTS (SELECT 1 FROM Invoice i WHERE i.session_id=cs.session_id)
  ORDER BY cs.session_id LIMIT 1);
SET @demo_amount = 25.00;
INSERT INTO Invoice(session_id, driver_id, amount, payment_status)
SELECT @demo_session, @demo_driver, @demo_amount, 'UNPAID'
WHERE @demo_session IS NOT NULL;
SET @demo_invoice = LAST_INSERT_ID();
UPDATE Driver SET wallet_balance=wallet_balance-@demo_amount
 WHERE driver_id=@demo_driver AND wallet_balance>=@demo_amount;
-- In an interactive session, COMMIT only when the preceding UPDATE affected 1 row.
COMMIT;

-- ROLLBACK path: an intentionally unaffordable debit affects zero rows.
START TRANSACTION;
UPDATE Driver SET wallet_balance=wallet_balance-999999999.00
 WHERE driver_id=@demo_driver AND wallet_balance>=999999999.00;
-- Expected affected rows: 0. No invoice is marked PAID.
ROLLBACK;
