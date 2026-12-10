CREATE DATABASE IF NOT EXISTS hospitalmanagementsystem;
USE hospitalmanagementsystem;

CREATE TABLE IF NOT EXISTS doctor (
    doctor_id      INT AUTO_INCREMENT PRIMARY KEY,
    full_name      VARCHAR(100) NOT NULL,
    specialization VARCHAR(50)  NOT NULL,
    phone          VARCHAR(10)  NOT NULL UNIQUE,
    email          VARCHAR(100) NOT NULL UNIQUE,
    working_days   VARCHAR(50)  NOT NULL,
    shift_time     VARCHAR(50)  NOT NULL
);

INSERT IGNORE INTO doctor (full_name, specialization, phone, email, working_days, shift_time) VALUES
('Dr. Sita Sharma', 'Cardiology', '9800000001', 'sita@medicahub.com', 'Sun-Fri', '9:00 AM-5:00 PM'),
('Dr. Hari Karki',  'General Medicine', '9800000002', 'hari@medicahub.com', 'Sun-Thu', '10:00 AM-4:00 PM'),
('Dr. Mina Rai',    'Pediatrics', '9800000003', 'mina@medicahub.com', 'Sun-Wed', '6:00 AM-2:00 PM');
SELECT * FROM hospitalmanagementsystem.doctor;