-- Patient documents with versions (story 8)
CREATE DATABASE IF NOT EXISTS hospitalmanagementsystem;
USE hospitalmanagementsystem;

-- One row per version. The file itself is saved in file_data.
CREATE TABLE IF NOT EXISTS medical_document (
    document_id   INT AUTO_INCREMENT PRIMARY KEY,
    user_id       INT          NOT NULL,
    document_name VARCHAR(100) NOT NULL,
    version       INT          NOT NULL,
    file_name     VARCHAR(255) NOT NULL,
    file_data     LONGBLOB     NOT NULL,
    uploaded_at   TIMESTAMP    DEFAULT CURRENT_TIMESTAMP,
    UNIQUE (user_id, document_name, version),
    FOREIGN KEY (user_id) REFERENCES users(user_id)
);

SELECT * FROM medical_document;
