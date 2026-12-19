# HTTP acceptance checks

Run these only against a disposable test database. The script creates customer accounts and shipments, edits them and deletes test records. It expects a fresh schema with only the bootstrapped administrator (ID 1). Do not run it against records you need to keep.

Requirements: Python 3 standard library, the application running on Tomcat, and a fresh schema from database/schema.sql followed by AdminBootstrap. Run from this tests folder:

```
python http_acceptance.py
```

Default URL: http://localhost:8080/CourierTrackingManagement. Override it with COURIER_TEST_URL. The script writes TEST_RESULTS.json to the current directory. It includes additional sample records for manual inspection. The bundled report records 42 checks passed in the development harness on Tomcat 9.0.98 / H2 MySQL mode. MySQL and Eclipse validation remain local acceptance steps.
