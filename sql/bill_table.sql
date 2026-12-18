-- Billing and payment records (story 10)
CREATE DATABASE IF NOT EXISTS hospitalmanagementsystem;
USE hospitalmanagementsystem;

-- One row per bill. user_id is the patient from the users table.
CREATE TABLE IF NOT EXISTS bill (
    bill_id          INT AUTO_INCREMENT PRIMARY KEY,
    user_id          INT           NOT NULL,
    consultation_fee DECIMAL(10,2) NOT NULL DEFAULT 0,
    treatment_fee    DECIMAL(10,2) NOT NULL DEFAULT 0,
    other_charges    DECIMAL(10,2) NOT NULL DEFAULT 0,
    total            DECIMAL(10,2) NOT NULL,
    status           VARCHAR(10)   NOT NULL DEFAULT 'Unpaid',
    created_at       TIMESTAMP     DEFAULT CURRENT_TIMESTAMP,
    paid_at          TIMESTAMP     NULL,
    FOREIGN KEY (user_id) REFERENCES users(user_id)
);

SELECT * FROM bill;
