-- Hospital Management System - MySQL Schema
-- Run: mysql -u root -p < sql/schema.sql

CREATE DATABASE IF NOT EXISTS hospital_db
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE hospital_db;

-- Users & authentication
CREATE TABLE IF NOT EXISTS users (
    user_id       INT AUTO_INCREMENT PRIMARY KEY,
    username      VARCHAR(50)  NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    full_name     VARCHAR(100) NOT NULL,
    role          ENUM('ADMIN', 'RECEPTIONIST', 'DOCTOR', 'PATIENT') NOT NULL,
    email         VARCHAR(100),
    phone         VARCHAR(20),
    is_active     BOOLEAN DEFAULT TRUE,
    created_at    TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Doctors (linked to users when role = DOCTOR)
CREATE TABLE IF NOT EXISTS doctors (
    doctor_id      INT AUTO_INCREMENT PRIMARY KEY,
    user_id        INT UNIQUE,
    specialization VARCHAR(100) NOT NULL,
    license_number VARCHAR(50)  NOT NULL UNIQUE,
    department     VARCHAR(100),
    consultation_fee DECIMAL(10, 2) DEFAULT 0.00,
  FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE SET NULL
);

-- Patients (optionally linked to users when role = PATIENT)
CREATE TABLE IF NOT EXISTS patients (
    patient_id   INT AUTO_INCREMENT PRIMARY KEY,
    user_id      INT UNIQUE,
    first_name   VARCHAR(50)  NOT NULL,
    last_name    VARCHAR(50)  NOT NULL,
    date_of_birth DATE        NOT NULL,
    gender       ENUM('MALE', 'FEMALE', 'OTHER') NOT NULL,
    blood_group  VARCHAR(5),
    phone        VARCHAR(20)  NOT NULL,
    email        VARCHAR(100),
    address      TEXT,
    emergency_contact VARCHAR(100),
    registered_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE SET NULL
);

-- Appointments
CREATE TABLE IF NOT EXISTS appointments (
    appointment_id INT AUTO_INCREMENT PRIMARY KEY,
    patient_id     INT NOT NULL,
    doctor_id      INT NOT NULL,
    appointment_date DATE NOT NULL,
    appointment_time TIME NOT NULL,
    status         ENUM('SCHEDULED', 'COMPLETED', 'CANCELLED', 'NO_SHOW') DEFAULT 'SCHEDULED',
    reason         TEXT,
    notes          TEXT,
    created_at     TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (patient_id) REFERENCES patients(patient_id) ON DELETE CASCADE,
    FOREIGN KEY (doctor_id)  REFERENCES doctors(doctor_id)  ON DELETE CASCADE,
    UNIQUE KEY unique_slot (doctor_id, appointment_date, appointment_time)
);

-- Medical records
CREATE TABLE IF NOT EXISTS medical_records (
    record_id      INT AUTO_INCREMENT PRIMARY KEY,
    patient_id     INT NOT NULL,
    doctor_id      INT NOT NULL,
    appointment_id INT,
    diagnosis      TEXT,
    symptoms       TEXT,
    prescription   TEXT,
    lab_results    TEXT,
    visit_date     DATE NOT NULL,
    created_at     TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (patient_id)     REFERENCES patients(patient_id)     ON DELETE CASCADE,
    FOREIGN KEY (doctor_id)      REFERENCES doctors(doctor_id)       ON DELETE CASCADE,
    FOREIGN KEY (appointment_id) REFERENCES appointments(appointment_id) ON DELETE SET NULL
);

-- Billing
CREATE TABLE IF NOT EXISTS bills (
    bill_id        INT AUTO_INCREMENT PRIMARY KEY,
    patient_id     INT NOT NULL,
    appointment_id INT,
    amount         DECIMAL(10, 2) NOT NULL,
    tax            DECIMAL(10, 2) DEFAULT 0.00,
    total          DECIMAL(10, 2) NOT NULL,
    status         ENUM('PENDING', 'PAID', 'CANCELLED') DEFAULT 'PENDING',
    payment_method VARCHAR(50),
    issued_at      TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    paid_at        TIMESTAMP NULL,
    FOREIGN KEY (patient_id)     REFERENCES patients(patient_id) ON DELETE CASCADE,
    FOREIGN KEY (appointment_id) REFERENCES appointments(appointment_id) ON DELETE SET NULL
);

-- Rooms & Allocations
CREATE TABLE IF NOT EXISTS rooms (
    room_id      INT AUTO_INCREMENT PRIMARY KEY,
    room_number  VARCHAR(20) NOT NULL UNIQUE,
    room_type    ENUM('GENERAL', 'SEMI_PRIVATE', 'PRIVATE', 'ICU') NOT NULL,
    daily_rate   DECIMAL(10, 2) NOT NULL DEFAULT 0.00,
    status       ENUM('AVAILABLE', 'OCCUPIED', 'MAINTENANCE') NOT NULL DEFAULT 'AVAILABLE',
    patient_id   INT NULL,
    allocated_at DATETIME NULL,
    FOREIGN KEY (patient_id) REFERENCES patients(patient_id) ON DELETE SET NULL
);

-- Nurses & Patient Assignments
CREATE TABLE IF NOT EXISTS nurses (
    nurse_id      INT AUTO_INCREMENT PRIMARY KEY,
    full_name     VARCHAR(100) NOT NULL,
    qualification VARCHAR(100) NOT NULL,
    department    VARCHAR(100),
    shift         ENUM('MORNING', 'EVENING', 'NIGHT') NOT NULL DEFAULT 'MORNING',
    phone         VARCHAR(20) NOT NULL,
    email         VARCHAR(100),
    patient_id    INT NULL,
    assigned_at   DATETIME NULL,
    FOREIGN KEY (patient_id) REFERENCES patients(patient_id) ON DELETE SET NULL
);

-- No shared administrator credentials. Create the first administrator locally with AdminSetup.
