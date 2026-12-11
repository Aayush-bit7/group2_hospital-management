-- Emergency / walk-in registration (story 18)
CREATE DATABASE IF NOT EXISTS hospitalmanagementsystem;
USE hospitalmanagementsystem;

CREATE TABLE IF NOT EXISTS walkin_patient (
    walkin_id     INT AUTO_INCREMENT PRIMARY KEY,
    full_name     VARCHAR(100) NOT NULL,
    phone         VARCHAR(10),
    priority      VARCHAR(10)  NOT NULL DEFAULT 'Normal',
    doctor_id     INT,
    slot_time     TIME,
    registered_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

SELECT * FROM walkin_patient;
