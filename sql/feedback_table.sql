-- Patient feedback and complaints (story 19)
CREATE DATABASE IF NOT EXISTS hospitalmanagementsystem;
USE hospitalmanagementsystem;

-- One row per complaint. user_id is the patient. reply is written by the admin.
CREATE TABLE IF NOT EXISTS feedback (
    feedback_id INT AUTO_INCREMENT PRIMARY KEY,
    user_id     INT          NOT NULL,
    category    VARCHAR(20)  NOT NULL,
    message     VARCHAR(500) NOT NULL,
    status      VARCHAR(15)  NOT NULL DEFAULT 'Open',
    reply       VARCHAR(500),
    created_at  TIMESTAMP    DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(user_id)
);

SELECT * FROM feedback;
