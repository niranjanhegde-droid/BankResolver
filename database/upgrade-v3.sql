-- Run ONCE on a database already upgraded to v2 (not needed for a fresh install).
USE bankresolve_db;
ALTER TABLE users ADD COLUMN department_id INT NULL, ADD COLUMN is_senior BOOLEAN NOT NULL DEFAULT FALSE;
ALTER TABLE users ADD CONSTRAINT fk_users_dept FOREIGN KEY(department_id) REFERENCES departments(department_id) ON DELETE SET NULL;
CREATE TABLE IF NOT EXISTS sla_settings(priority ENUM('LOW','MEDIUM','HIGH','CRITICAL') PRIMARY KEY, hours INT NOT NULL CHECK(hours BETWEEN 1 AND 720)) ENGINE=InnoDB;
INSERT IGNORE INTO sla_settings(priority,hours) VALUES('CRITICAL',2),('HIGH',8),('MEDIUM',24),('LOW',48);
UPDATE users SET department_id=(SELECT department_id FROM departments WHERE name='Digital Payments') WHERE email='officer@bankresolve.demo';
