-- Digital Complaint Management System Database Schema
-- MySQL Database for Complaint Management

-- Create Database
DROP DATABASE IF EXISTS complaint_management;
CREATE DATABASE complaint_management;
USE complaint_management;

-- Set Character Set
SET NAMES utf8mb4;
SET CHARACTER SET utf8mb4;

-- ============================================
-- Users Table
-- ============================================
CREATE TABLE IF NOT EXISTS users (
    user_id INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) UNIQUE NOT NULL,
    email VARCHAR(100) UNIQUE NOT NULL,
    password VARCHAR(255) NOT NULL,
    first_name VARCHAR(50) NOT NULL,
    last_name VARCHAR(50) NOT NULL,
    phone_number VARCHAR(15),
    role ENUM('USER', 'ADMIN', 'STAFF') DEFAULT 'USER',
    department_id INT,
    registration_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    last_login TIMESTAMP,
    is_active BOOLEAN DEFAULT TRUE,
    address TEXT,
    city VARCHAR(50),
    state VARCHAR(50),
    zip_code VARCHAR(10),
    INDEX idx_username (username),
    INDEX idx_email (email),
    INDEX idx_role (role)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================
-- Departments Table
-- ============================================
CREATE TABLE IF NOT EXISTS departments (
    department_id INT AUTO_INCREMENT PRIMARY KEY,
    department_name VARCHAR(100) NOT NULL,
    description TEXT,
    contact_email VARCHAR(100),
    contact_phone VARCHAR(15),
    created_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    is_active BOOLEAN DEFAULT TRUE,
    INDEX idx_department_name (department_name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Add Foreign Key to users
ALTER TABLE users 
ADD CONSTRAINT fk_user_department 
FOREIGN KEY (department_id) REFERENCES departments(department_id);

-- ============================================
-- Complaints Table
-- ============================================
CREATE TABLE IF NOT EXISTS complaints (
    complaint_id INT AUTO_INCREMENT PRIMARY KEY,
    complaint_number VARCHAR(20) UNIQUE NOT NULL,
    user_id INT NOT NULL,
    category VARCHAR(100) NOT NULL,
    title VARCHAR(200) NOT NULL,
    description TEXT NOT NULL,
    priority ENUM('LOW', 'MEDIUM', 'HIGH') DEFAULT 'MEDIUM',
    status ENUM('SUBMITTED', 'PENDING', 'ASSIGNED', 'IN_PROGRESS', 'RESOLVED', 'CLOSED', 'REJECTED') DEFAULT 'SUBMITTED',
    assigned_to_department INT,
    assigned_to_staff INT,
    submitted_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    last_updated TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    resolved_date TIMESTAMP NULL,
    attachment_path VARCHAR(255),
    is_fake BOOLEAN DEFAULT FALSE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE,
    FOREIGN KEY (assigned_to_department) REFERENCES departments(department_id),
    FOREIGN KEY (assigned_to_staff) REFERENCES users(user_id),
    INDEX idx_user_id (user_id),
    INDEX idx_status (status),
    INDEX idx_category (category),
    INDEX idx_priority (priority),
    INDEX idx_complaint_number (complaint_number),
    INDEX idx_submitted_date (submitted_date)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================
-- Complaint Status History Table
-- ============================================
CREATE TABLE IF NOT EXISTS complaint_status_history (
    history_id INT AUTO_INCREMENT PRIMARY KEY,
    complaint_id INT NOT NULL,
    old_status VARCHAR(50),
    new_status VARCHAR(50) NOT NULL,
    changed_by INT NOT NULL,
    change_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    notes TEXT,
    FOREIGN KEY (complaint_id) REFERENCES complaints(complaint_id) ON DELETE CASCADE,
    FOREIGN KEY (changed_by) REFERENCES users(user_id),
    INDEX idx_complaint_id (complaint_id),
    INDEX idx_change_date (change_date)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================
-- Resolution Notes Table
-- ============================================
CREATE TABLE IF NOT EXISTS resolution_notes (
    note_id INT AUTO_INCREMENT PRIMARY KEY,
    complaint_id INT NOT NULL,
    added_by INT NOT NULL,
    note_text TEXT NOT NULL,
    added_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (complaint_id) REFERENCES complaints(complaint_id) ON DELETE CASCADE,
    FOREIGN KEY (added_by) REFERENCES users(user_id),
    INDEX idx_complaint_id (complaint_id),
    INDEX idx_added_date (added_date)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================
-- Feedback Table
-- ============================================
CREATE TABLE IF NOT EXISTS feedback (
    feedback_id INT AUTO_INCREMENT PRIMARY KEY,
    complaint_id INT NOT NULL,
    user_id INT NOT NULL,
    rating INT CHECK (rating >= 1 AND rating <= 5),
    comments TEXT,
    submitted_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (complaint_id) REFERENCES complaints(complaint_id) ON DELETE CASCADE,
    FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE,
    INDEX idx_complaint_id (complaint_id),
    INDEX idx_user_id (user_id),
    INDEX idx_submitted_date (submitted_date)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================
-- Notifications Table
-- ============================================
CREATE TABLE IF NOT EXISTS notifications (
    notification_id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT NOT NULL,
    complaint_id INT,
    notification_type VARCHAR(50) NOT NULL,
    message TEXT NOT NULL,
    is_read BOOLEAN DEFAULT FALSE,
    created_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE,
    FOREIGN KEY (complaint_id) REFERENCES complaints(complaint_id) ON DELETE CASCADE,
    INDEX idx_user_id (user_id),
    INDEX idx_is_read (is_read),
    INDEX idx_created_date (created_date)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================
-- Attachments Table
-- ============================================
CREATE TABLE IF NOT EXISTS attachments (
    attachment_id INT AUTO_INCREMENT PRIMARY KEY,
    complaint_id INT NOT NULL,
    file_name VARCHAR(255) NOT NULL,
    file_path VARCHAR(255) NOT NULL,
    file_size INT,
    file_type VARCHAR(50),
    uploaded_by INT NOT NULL,
    uploaded_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (complaint_id) REFERENCES complaints(complaint_id) ON DELETE CASCADE,
    FOREIGN KEY (uploaded_by) REFERENCES users(user_id),
    INDEX idx_complaint_id (complaint_id),
    INDEX idx_uploaded_date (uploaded_date)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================
-- Activity Logs Table
-- ============================================
CREATE TABLE IF NOT EXISTS activity_logs (
    log_id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT,
    action VARCHAR(100) NOT NULL,
    entity_type VARCHAR(50),
    entity_id INT,
    description TEXT,
    ip_address VARCHAR(45),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE SET NULL,
    INDEX idx_user_id (user_id),
    INDEX idx_created_at (created_at),
    INDEX idx_action (action)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================
-- Insert Sample Data
-- ============================================

-- Insert Departments
INSERT INTO departments (department_name, description, contact_email, contact_phone) VALUES
('Technical Support', 'Handles technical issues and IT complaints', 'tech@support.com', '1234567890'),
('Hostel Management', 'Manages hostel-related issues', 'hostel@support.com', '1234567891'),
('Water & Utilities', 'Handles water and utility problems', 'water@support.com', '1234567892'),
('Electrical Department', 'Manages electrical issues', 'electrical@support.com', '1234567893'),
('Transport Services', 'Handles transport-related complaints', 'transport@support.com', '1234567894'),
('Infrastructure', 'Manages maintenance and infrastructure', 'infra@support.com', '1234567895');

-- Insert Admin User
INSERT INTO users (username, email, password, first_name, last_name, phone_number, role, is_active) VALUES
('admin', 'admin@complaint.com', '$2a$10$xQfBqKqw6d5Y4l5K5K5K5K5K5K5K5K5K5K5K5K5K', 'System', 'Administrator', '9999999999', 'ADMIN', TRUE);

-- Insert Staff Users
INSERT INTO users (username, email, password, first_name, last_name, phone_number, role, department_id, is_active) VALUES
('tech_staff', 'tech.staff@complaint.com', '$2a$10$xQfBqKqw6d5Y4l5K5K5K5K5K5K5K5K5K5K5K5K', 'Tech', 'Staff', '9999999991', 'STAFF', 1, TRUE),
('hostel_staff', 'hostel.staff@complaint.com', '$2a$10$xQfBqKqw6d5Y4l5K5K5K5K5K5K5K5K5K5K5K5K', 'Hostel', 'Staff', '9999999992', 'STAFF', 2, TRUE);

-- Insert Sample User
INSERT INTO users (username, email, password, first_name, last_name, phone_number, role, is_active, address, city, state, zip_code) VALUES
('user1', 'user1@complaint.com', '$2a$10$xQfBqKqw6d5Y4l5K5K5K5K5K5K5K5K5K5K5K5K', 'John', 'Doe', '9876543210', 'USER', TRUE, '123 Main St', 'New York', 'NY', '10001'),
('user2', 'user2@complaint.com', '$2a$10$xQfBqKqw6d5Y4l5K5K5K5K5K5K5K5K5K5K5K5K', 'Jane', 'Smith', '9876543211', 'USER', TRUE, '456 Oak Ave', 'Boston', 'MA', '02101');

-- Insert Sample Complaints
INSERT INTO complaints (complaint_number, user_id, category, title, description, priority, status, submitted_date) VALUES
('CMP-2026-001', 3, 'Technical Issues', 'Internet Connection Problem', 'WiFi is very slow in hostel', 'HIGH', 'SUBMITTED', NOW()),
('CMP-2026-002', 4, 'Hostel Issues', 'Room Maintenance', 'Ceiling has water leakage', 'MEDIUM', 'PENDING', DATE_SUB(NOW(), INTERVAL 2 DAY)),
('CMP-2026-003', 3, 'Water Problems', 'No Water Supply', 'No water in hostel block A', 'HIGH', 'ASSIGNED', DATE_SUB(NOW(), INTERVAL 5 DAY));

-- Create Views for Analytics
CREATE VIEW complaint_stats AS
SELECT 
    COUNT(*) as total_complaints,
    SUM(CASE WHEN status = 'RESOLVED' THEN 1 ELSE 0 END) as resolved_count,
    SUM(CASE WHEN status = 'PENDING' THEN 1 ELSE 0 END) as pending_count,
    SUM(CASE WHEN priority = 'HIGH' THEN 1 ELSE 0 END) as high_priority_count
FROM complaints
WHERE is_fake = FALSE;

CREATE VIEW category_wise_complaints AS
SELECT 
    category,
    COUNT(*) as count,
    SUM(CASE WHEN status = 'RESOLVED' THEN 1 ELSE 0 END) as resolved
FROM complaints
WHERE is_fake = FALSE
GROUP BY category;

-- Create Stored Procedure for Complaint Assignment
DELIMITER //
CREATE PROCEDURE AssignComplaintToDepartment(
    IN p_complaint_id INT,
    IN p_department_id INT,
    IN p_staff_id INT,
    IN p_changed_by INT
)
BEGIN
    UPDATE complaints 
    SET assigned_to_department = p_department_id, 
        assigned_to_staff = p_staff_id,
        status = 'ASSIGNED',
        last_updated = NOW()
    WHERE complaint_id = p_complaint_id;
    
    INSERT INTO complaint_status_history (complaint_id, old_status, new_status, changed_by, notes)
    VALUES (p_complaint_id, 'PENDING', 'ASSIGNED', p_changed_by, 'Assigned to department');
END //
DELIMITER ;

-- Create Indexes for Performance
CREATE INDEX idx_complaints_user_status ON complaints(user_id, status);
CREATE INDEX idx_complaints_department_status ON complaints(assigned_to_department, status);
CREATE INDEX idx_complaints_created ON complaints(submitted_date DESC);

-- Create Triggers for Audit Trail
DELIMITER //
CREATE TRIGGER complaint_audit_insert
AFTER INSERT ON complaints
FOR EACH ROW
BEGIN
    INSERT INTO activity_logs (user_id, action, entity_type, entity_id, description)
    VALUES (NEW.user_id, 'CREATE', 'COMPLAINT', NEW.complaint_id, CONCAT('Created complaint: ', NEW.complaint_number));
END //
DELIMITER ;

DELIMITER //
CREATE TRIGGER complaint_status_update
AFTER UPDATE ON complaints
FOR EACH ROW
BEGIN
    IF OLD.status <> NEW.status THEN
        INSERT INTO notifications (user_id, complaint_id, notification_type, message)
        VALUES (NEW.user_id, NEW.complaint_id, 'STATUS_UPDATE', 
                CONCAT('Your complaint status has been updated to: ', NEW.status));
    END IF;
END //
DELIMITER ;

-- Commit Changes
COMMIT;

-- Display Message
SELECT 'Database initialization completed successfully!' as status;
