-- Announcement board (story 24)
CREATE DATABASE IF NOT EXISTS hospitalmanagementsystem;
USE hospitalmanagementsystem;

CREATE TABLE IF NOT EXISTS announcement (
    announcement_id INT AUTO_INCREMENT PRIMARY KEY,
    title           VARCHAR(100) NOT NULL,
    message         TEXT         NOT NULL,
    date_posted     DATE         NOT NULL
);

SELECT * FROM announcement;
