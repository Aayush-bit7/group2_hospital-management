-- Hospital info page (story 23)
CREATE DATABASE IF NOT EXISTS hospitalmanagementsystem;
USE hospitalmanagementsystem;

-- Only one row, with info_id = 1
CREATE TABLE IF NOT EXISTS hospital_info (
    info_id       INT PRIMARY KEY,
    address       VARCHAR(255) NOT NULL,
    phone         VARCHAR(15)  NOT NULL,
    email         VARCHAR(100) NOT NULL,
    working_hours VARCHAR(100) NOT NULL,
    departments   TEXT         NOT NULL,
    services      TEXT         NOT NULL
);

SELECT * FROM hospital_info;
