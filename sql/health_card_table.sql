-- Digital health cards (story 21)
CREATE DATABASE IF NOT EXISTS hospitalmanagementsystem;
USE hospitalmanagementsystem;

-- One row per card. status is Active, Lost or Replaced. A replaced card stays here as history.
CREATE TABLE IF NOT EXISTS health_card (
    card_id     INT AUTO_INCREMENT PRIMARY KEY,
    user_id     INT         NOT NULL,
    card_number VARCHAR(20) NOT NULL UNIQUE,
    status      VARCHAR(15) NOT NULL DEFAULT 'Active',
    issued_at   TIMESTAMP   DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(user_id)
);

SELECT * FROM health_card;
