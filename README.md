# Hospital Management System

A distributed Java coursework application with a Java RMI service, MySQL persistence, and a Jetty/Thymeleaf browser interface. It demonstrates administrator, staff, doctor and patient workflows using fictional records only.

## Features

- Patient registration and role-specific dashboards
- Doctor profiles and appointment conflict checks
- Synthetic medical records and patient ownership checks
- Bill totals, illustrative payments, and room allocation
- Local RMI backend and web server

## Run locally

Use JDK 21, Maven 3.8+ and a local MySQL server. Use a fresh synthetic database. The schema does not create a shared administrator account.

```sh
mysql -u YOUR_LOCAL_USER -p < sql/schema.sql
export HOSPITAL_DB_URL='jdbc:mysql://127.0.0.1:3306/hospital_db?sslMode=DISABLED&allowPublicKeyRetrieval=true&serverTimezone=UTC'
export HOSPITAL_DB_USERNAME='YOUR_LOCAL_USER'
printf 'Local database password: '; read -rs HOSPITAL_DB_PASSWORD; printf '\n'; export HOSPITAL_DB_PASSWORD
mvn clean package
```

Create the first administrator with a private, unique password of 12–72 UTF-8 bytes.

```sh
printf 'Demo administrator password: '; read -rs HOSPITAL_ADMIN_PASSWORD; printf '\n'; export HOSPITAL_ADMIN_PASSWORD
mvn exec:java -Dexec.mainClass=com.hospital.util.AdminSetup
unset HOSPITAL_ADMIN_PASSWORD
```

The default administrator username is `portfolio-admin`. Set `HOSPITAL_ADMIN_USERNAME` to choose another one. Start the backend first, then the web interface in another terminal with the same local database environment variables.

```sh
mvn exec:java -Dexec.mainClass=com.hospital.server.RMIServer
```

```sh
mvn exec:java -Dexec.mainClass=com.hospital.web.WebServer
```

Open http://127.0.0.1:8080. Both server listeners are restricted to loopback in the demo. You can register fictional patient accounts, create a doctor in the administrator dashboard and try an appointment.

## Structure

- `src/main/java/com/hospital/` — models, DAO persistence, services, and web/console clients
- `src/main/resources/` — local-default configuration, Thymeleaf templates and CSS
- `sql/schema.sql` — fresh schema without shared accounts or private records
- `tests/smoke.py` — local synthetic HTTP workflows

## Verification

The Maven build and a fresh two-process RMI/Jetty run against disposable MySQL passed. The integration journey checked unique administrator creation, sign-in refusal, two fictional patient accounts, direct unauthorized staff writes, patient ownership, failed-registration rollback, unassigned doctor record refusal, appointment conflict, a 105.00 bill from 100.00 plus 5.00 tax, medical record ownership, and room allocation/vacating. The actual listeners were checked for loopback binding and stored account passwords were hashed.

The smoke test expects a fresh synthetic database and newly created demo administrator. Run `python3 tests/smoke.py --base http://127.0.0.1:8080 --admin-password YOUR_SYNTHETIC_TEST_PASSWORD` against the disposable setup only.

This is a local coursework demonstration. It is not suitable for real patient records or public clinical deployment. No live payment transfer is implemented. Private configuration and patient data must remain outside Git.
