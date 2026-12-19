CREATE DATABASE IF NOT EXISTS courier_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE courier_db;
CREATE TABLE IF NOT EXISTS users (
 id INT AUTO_INCREMENT PRIMARY KEY, name VARCHAR(100) NOT NULL,
 email VARCHAR(120) NOT NULL UNIQUE, contact VARCHAR(20) NOT NULL,
 password_hash VARCHAR(255) NOT NULL, role ENUM('ADMIN','USER') NOT NULL DEFAULT 'USER'
);
CREATE TABLE IF NOT EXISTS shipments (
 id INT AUTO_INCREMENT PRIMARY KEY, tracking_number VARCHAR(35) NOT NULL UNIQUE,
 customer_id INT NOT NULL, sender_name VARCHAR(100) NOT NULL, sender_phone VARCHAR(10) NOT NULL,
 sender_address VARCHAR(300) NOT NULL, receiver_name VARCHAR(100) NOT NULL,
 receiver_phone VARCHAR(10) NOT NULL, receiver_address VARCHAR(300) NOT NULL,
 weight DECIMAL(6,2) NOT NULL CHECK(weight BETWEEN 0.01 AND 1000),
 charge DECIMAL(8,2) NOT NULL CHECK(charge>=0),
 status VARCHAR(30) NOT NULL CHECK(status IN ('Booked','Picked up','In transit','Out for delivery','Delivered','Cancelled')),
 current_location VARCHAR(120) NOT NULL, expected_date DATE NOT NULL,
 created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP, version INT NOT NULL DEFAULT 0,
 FOREIGN KEY(customer_id) REFERENCES users(id)
);
CREATE TABLE IF NOT EXISTS tracking_events (
 id INT AUTO_INCREMENT PRIMARY KEY, shipment_id INT NOT NULL,
 status VARCHAR(30) NOT NULL, location VARCHAR(120) NOT NULL, note VARCHAR(300) NOT NULL,
 updated_by INT NOT NULL, created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
 FOREIGN KEY(shipment_id) REFERENCES shipments(id) ON DELETE CASCADE,
 FOREIGN KEY(updated_by) REFERENCES users(id)
);
