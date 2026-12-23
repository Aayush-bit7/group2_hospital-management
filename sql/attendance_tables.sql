-- Staff attendance and shifts (story 20)
CREATE DATABASE IF NOT EXISTS hospitalmanagementsystem;
USE hospitalmanagementsystem;

-- Nurses and other staff. Doctors are already in the doctor table.
CREATE TABLE IF NOT EXISTS staff (
    staff_id   INT AUTO_INCREMENT PRIMARY KEY,
    full_name  VARCHAR(100) NOT NULL,
    department VARCHAR(20)  NOT NULL
);

-- One row per person per day. A row has a doctor_id or a staff_id, not both.
CREATE TABLE IF NOT EXISTS attendance (
    attendance_id INT AUTO_INCREMENT PRIMARY KEY,
    doctor_id     INT,
    staff_id      INT,
    work_date     DATE        NOT NULL,
    shift         VARCHAR(10) NOT NULL,
    status        VARCHAR(10) NOT NULL,
    UNIQUE (doctor_id, work_date),
    UNIQUE (staff_id, work_date),
    FOREIGN KEY (doctor_id) REFERENCES doctor(doctor_id),
    FOREIGN KEY (staff_id) REFERENCES staff(staff_id)
);

-- Sample staff
INSERT IGNORE INTO staff (staff_id, full_name, department) VALUES
(1, 'Nurse Anita', 'Nurse'),
(2, 'Nurse Binod', 'Nurse'),
(3, 'Ramesh Thapa', 'Staff'),
(4, 'Sunita Gurung', 'Staff');

SELECT * FROM staff;
SELECT * FROM attendance;
