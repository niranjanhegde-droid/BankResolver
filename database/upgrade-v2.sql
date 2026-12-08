-- Run ONCE on a database created from the earlier schema.sql (not needed for a fresh install).
USE bankresolve_db;
ALTER TABLE notifications ADD COLUMN emailed BOOLEAN NOT NULL DEFAULT FALSE;
UPDATE notifications SET emailed=TRUE;  -- do not email old notifications
ALTER TABLE sla_records ADD COLUMN warned BOOLEAN NOT NULL DEFAULT FALSE, ADD COLUMN escalation_level TINYINT NOT NULL DEFAULT 0;
CREATE TABLE IF NOT EXISTS password_resets(reset_id INT AUTO_INCREMENT PRIMARY KEY, user_id INT NOT NULL, token_hash CHAR(64) NOT NULL UNIQUE, expires_at DATETIME NOT NULL, used BOOLEAN NOT NULL DEFAULT FALSE, created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP, FOREIGN KEY(user_id) REFERENCES users(user_id) ON DELETE CASCADE) ENGINE=InnoDB;
