CREATE DATABASE IF NOT EXISTS hospitalmanagementsystem;
USE hospitalmanagementsystem;

CREATE TABLE IF NOT EXISTS doctor (
    doctor_id      INT AUTO_INCREMENT PRIMARY KEY,
    full_name      VARCHAR(100) NOT NULL,
    specialization VARCHAR(50)  NOT NULL,
    phone          VARCHAR(10)  NOT NULL UNIQUE,
    email          VARCHAR(100) NOT NULL UNIQUE
);

INSERT IGNORE INTO doctor (full_name, specialization, phone, email) VALUES
('Dr. Sita Sharma', 'Cardiology', '9800000001', 'sita@medicahub.com'),
('Dr. Hari Karki',  'General Medicine', '9800000002', 'hari@medicahub.com'),
('Dr. Mina Rai',    'Pediatrics', '9800000003', 'mina@medicahub.com');
SELECT * FROM hospitalmanagementsystem.doctor;
