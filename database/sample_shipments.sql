USE courier_db;
-- Register a customer first, then replace this email with that customer's email.
SET @customer_id = (SELECT id FROM users WHERE email='customer@example.com' AND role='USER');
SET @admin_id = (SELECT id FROM users WHERE email='admin@portal.com' AND role='ADMIN');
-- If either account is missing, the required foreign-key columns reject the insert.
START TRANSACTION;
INSERT INTO shipments(tracking_number,customer_id,sender_name,sender_phone,sender_address,receiver_name,receiver_phone,receiver_address,weight,charge,status,current_location,expected_date)
VALUES(CONCAT('CT-',UPPER(REPLACE(UUID(),'-',''))),@customer_id,'Vamshi','9876543210','Hyderabad, Telangana','Priya','9876543211','Bengaluru, Karnataka',2.50,180.00,'Booked','Hyderabad booking centre',DATE_ADD(CURDATE(),INTERVAL 4 DAY));
SET @shipment_id=LAST_INSERT_ID();
INSERT INTO tracking_events(shipment_id,status,location,note,updated_by)
VALUES(@shipment_id,'Booked','Hyderabad booking centre','Parcel received and booked',@admin_id);
COMMIT;
-- Run once per desired sample. Each execution creates a new shipment.
