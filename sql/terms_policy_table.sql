-- Terms and privacy policy (story 25)
CREATE DATABASE IF NOT EXISTS hospitalmanagementsystem;
USE hospitalmanagementsystem;

-- Every change is a new row, so old versions are kept
CREATE TABLE IF NOT EXISTS terms_policy (
    policy_id    INT AUTO_INCREMENT PRIMARY KEY,
    version      VARCHAR(10) NOT NULL UNIQUE,
    terms_text   TEXT        NOT NULL,
    privacy_text TEXT        NOT NULL,
    version_date DATE        NOT NULL
);

INSERT IGNORE INTO terms_policy (version, terms_text, privacy_text, version_date) VALUES
('v1.0', 'Terms of service will be added here.', 'Privacy policy will be added here.', '2026-11-01');

SELECT * FROM terms_policy;
