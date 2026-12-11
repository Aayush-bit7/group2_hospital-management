-- Doctor availability and schedule (story 17)
CREATE DATABASE IF NOT EXISTS hospitalmanagementsystem;
USE hospitalmanagementsystem;

-- One row per doctor: working days and shift times
CREATE TABLE IF NOT EXISTS doctor_schedule (
    schedule_id  INT AUTO_INCREMENT PRIMARY KEY,
    doctor_id    INT         NOT NULL UNIQUE,
    working_days VARCHAR(30) NOT NULL,
    shift_start  TIME        NOT NULL,
    shift_end    TIME        NOT NULL
);

-- Dates when a doctor is on leave
CREATE TABLE IF NOT EXISTS doctor_leave (
    leave_id   INT AUTO_INCREMENT PRIMARY KEY,
    doctor_id  INT  NOT NULL,
    leave_date DATE NOT NULL,
    UNIQUE (doctor_id, leave_date)
);

-- Sample schedule for Dr. Sita Sharma (doctor_id 1)
INSERT IGNORE INTO doctor_schedule (doctor_id, working_days, shift_start, shift_end)
VALUES (1, 'Mon,Tue,Wed,Thu,Fri', '09:00', '16:00');

SELECT * FROM doctor_schedule;
