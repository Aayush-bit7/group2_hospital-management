-- Patient notifications and settings (story 12)
CREATE DATABASE IF NOT EXISTS hospitalmanagementsystem;
USE hospitalmanagementsystem;

-- One row per notification. type and source_id say what it is about, like Bill and bill_id.
CREATE TABLE IF NOT EXISTS notification (
    notification_id INT AUTO_INCREMENT PRIMARY KEY,
    user_id         INT          NOT NULL,
    type            VARCHAR(20)  NOT NULL,
    source_id       INT          NOT NULL,
    message         VARCHAR(255) NOT NULL,
    is_read         TINYINT(1)   NOT NULL DEFAULT 0,
    created_at      TIMESTAMP    DEFAULT CURRENT_TIMESTAMP,
    UNIQUE (user_id, type, source_id),
    FOREIGN KEY (user_id) REFERENCES users(user_id)
);

-- What each patient wants to get. 1 is on, 0 is off.
CREATE TABLE IF NOT EXISTS notification_setting (
    user_id       INT        PRIMARY KEY,
    bills         TINYINT(1) NOT NULL DEFAULT 1,
    prescriptions TINYINT(1) NOT NULL DEFAULT 1,
    feedback      TINYINT(1) NOT NULL DEFAULT 1,
    appointments  TINYINT(1) NOT NULL DEFAULT 1,
    FOREIGN KEY (user_id) REFERENCES users(user_id)
);

SELECT * FROM notification;
SELECT * FROM notification_setting;
