-- Patient records and prescriptions (stories 7 and 9)
CREATE DATABASE IF NOT EXISTS hospitalmanagementsystem;
USE hospitalmanagementsystem;

-- One row per visit. user_id is the patient from the users table.
CREATE TABLE IF NOT EXISTS medical_record (
    record_id  INT AUTO_INCREMENT PRIMARY KEY,
    user_id    INT          NOT NULL,
    doctor_id  INT          NOT NULL,
    diagnosis  VARCHAR(255) NOT NULL,
    history    TEXT,
    created_at TIMESTAMP    DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP    DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(user_id),
    FOREIGN KEY (doctor_id) REFERENCES doctor(doctor_id)
);

-- One row per medicine. A record can have many medicines.
CREATE TABLE IF NOT EXISTS prescription (
    prescription_id INT AUTO_INCREMENT PRIMARY KEY,
    record_id       INT          NOT NULL,
    medicine        VARCHAR(100) NOT NULL,
    dose            VARCHAR(50)  NOT NULL,
    notes           VARCHAR(255),
    FOREIGN KEY (record_id) REFERENCES medical_record(record_id)
);

SELECT * FROM medical_record;
SELECT * FROM prescription;
