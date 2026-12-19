# Courier Tracking Management System

A Java 21 / Tomcat 9 Eclipse Dynamic Web Project using MySQL, JDBC, Servlets and JSP. The interface uses mustard yellow (#D4A51D) and white.

## Run in Eclipse

1. Install JDK 21, Eclipse IDE for Enterprise Java and Web Developers, Apache Tomcat 9 and MySQL 8.0.16 or later.
2. Extract this ZIP. Select File > Import > General > Existing Projects into Workspace. Choose the CourierTrackingManagement folder (the folder containing .project).
3. In MySQL Workbench, run `database/schema.sql`. It creates courier_db and three tables. CREATE TABLE IF NOT EXISTS does not migrate an incompatible existing table.
4. Open `src/main/java/com/demo/util/DBConnection.java`. Set USER and PASSWORD for your MySQL installation. Defaults are localhost:3306/courier_db, root, and an empty password. Alternatively set COURIER_DB_URL, COURIER_DB_USER and COURIER_DB_PASSWORD in the Eclipse run configuration environment.
5. Configure JavaSE-21 in Installed JREs. Add Apache Tomcat v9.0 in Servers and the project's Targeted Runtimes. The project uses javax.servlet and Dynamic Web Module 4.0; Tomcat 10/11 require a code migration.
6. Run `com.demo.bootstrap.AdminBootstrap` as a Java Application after creating the tables. If the MySQL driver is not found, add the bundled WEB-INF/lib/mysql-connector-j-9.7.0.jar to that Java launch's classpath. Run the bootstrap only for initial local setup.
7. Right-click the project > Run As > Run on Server. Open http://localhost:8080/CourierTrackingManagement/ (use your actual Tomcat port).
8. Sign in as admin@portal.com with Admin@123. Register a customer using the registration page, then log back in as admin and choose that customer when booking a shipment.

The administrator credentials are for a local demonstration. Change them in AdminBootstrap before the first run for a different environment. The bootstrap preserves existing accounts and does not reset their passwords.

## Features

- Administrator: create, view/search, edit and delete shipments; view registered customers and own profile.
- Customer: view/search only assigned shipments, inspect tracking history and own profile.
- Generated unique tracking number: CT- plus 32 hexadecimal characters.
- Sender/receiver names, phone numbers and addresses; weight (kg), charge (INR), expected date, current location and status.
- Every create/edit writes a tracking event in the same JDBC transaction as the shipment change.
- Status progression: Booked, Picked up, In transit, Out for delivery, Delivered. Cancellation is allowed before delivery. Forward skips are permitted. Status cannot go backwards. Delivered/Cancelled statuses remain final, although an admin can correct other details.
- Version checking prevents stale updates and deletes. Delete permanently removes the shipment and its history.
- PBKDF2 password hashing, login sessions, POST CSRF tokens, prepared SQL parameters and escaped JSP output.
- Tracking is staff-entered. It does not provide live GPS, carrier API integration, SMS, payments or automatic delivery estimates.

## Project structure

- bootstrap: initial administrator account
- controller: LoginServlet, RegisterServlet, LogoutServlet, ShipmentServlet
- service: UserService/Impl and ShipmentService/Impl, validation and status rules
- dao: UserDao/Impl and ShipmentDao/Impl, JDBC and transactions
- model: User, Shipment and TrackingEvent
- filter: AuthenticationFilter, login and CSRF checks
- util: DBConnection and PasswordUtil
- exceptions: application exception types
- src/main/webapp/WEB-INF/views: dashboard, list, form, detail/history, customers, profile and error JSPs
- src/main/webapp/css/style.css: responsive mustard and white theme
- database/schema.sql: MySQL database and table creation
- database/sample_shipments.sql: optional sample shipment, after registering a customer
- tests: HTTP acceptance script and test report

## Routes

All paths are under /CourierTrackingManagement.

| Method | Path | Purpose |
| --- | --- | --- |
| POST | /register, /login, /logout | Account actions |
| GET | /shipments/dashboard | Counts within the account's access scope |
| GET | /shipments/list?q= | Search by tracking number or receiver |
| GET | /shipments/detail?id= | Details and event timeline |
| GET | /shipments/new, /shipments/edit?id= | Admin forms |
| POST | /shipments/create, /shipments/update, /shipments/delete | Admin CRUD |
| GET | /shipments/users | Admin customer list |
| GET | /shipments/profile | Own account details |

## Validation

Names: required, up to 100 characters. Phones: 10 digits. Addresses: up to 300 characters. Location: up to 120 characters. Tracking note: required, up to 300 characters. Weight: 0.01–1000 kg, at most 2 decimals. Charge: 0–999999.99 INR, at most 2 decimals. New bookings require a delivery date today or later. Customer must be a registered USER. Status must be supported. Tracking numbers do not change after creation.

## Verification

42 HTTP checks passed on embedded Tomcat 9.0.98 and H2 in MySQL compatibility mode. These exercise the real servlets, JSPs, services and DAO classes. Tests include role/ownership restrictions, CSRF, CRUD, form validation, history, concurrent-edit detection, status rules, search, text escaping and session invalidation. The test report is in tests/TEST_RESULTS.json. H2 compatibility testing is not a substitute for testing against MySQL in your Eclipse environment. The Eclipse GUI and a real MySQL server were not used for these checks.

## Common fixes

- Driver not found: ensure both bundled JARs remain in WEB-INF/lib and add MySQL Connector/J to the bootstrap Java launch if needed.
- javax.servlet cannot be resolved: select Tomcat 9 under Targeted Runtimes.
- Database connection fails: verify service, port, schema, username and password.
- 404: check the deployed context name and Tomcat port.
- 403 after a long idle period: reopen login and submit the fresh form.
- 409 while editing: another change occurred. Reload the record before editing again.

## Local demonstration

Register a customer, log in as admin, book a parcel, search for its tracking number, update status/location, and open its history. Log in as that customer to show the assigned parcel. Log in as another customer to show that private shipment details are hidden. Finally delete a test parcel as admin.
