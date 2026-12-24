-- Emergency contact directory (story 22)
CREATE DATABASE IF NOT EXISTS hospitalmanagementsystem;
USE hospitalmanagementsystem;

-- category is Ambulance, Blood bank, Fire or Police
CREATE TABLE IF NOT EXISTS emergency_contact (
    contact_id INT AUTO_INCREMENT PRIMARY KEY,
    category   VARCHAR(20)  NOT NULL,
    name       VARCHAR(100) NOT NULL,
    department VARCHAR(100) NOT NULL,
    phone      VARCHAR(15)  NOT NULL
);

SELECT * FROM emergency_contact;
