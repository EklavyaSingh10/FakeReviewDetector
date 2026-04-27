-- ============================================================
-- FAKE REVIEW DETECTION SYSTEM - Database Schema
-- ============================================================

CREATE DATABASE IF NOT EXISTS fake_review_db;
USE fake_review_db;

-- Users table for authentication
CREATE TABLE IF NOT EXISTS users (
    user_id INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    email VARCHAR(100) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    full_name VARCHAR(100) NOT NULL,
    role ENUM('ADMIN', 'ANALYST', 'VIEWER') DEFAULT 'VIEWER',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    last_login TIMESTAMP,
    is_active BOOLEAN DEFAULT TRUE,
    profile_picture LONGBLOB
);

-- Reviews table
CREATE TABLE IF NOT EXISTS reviews (
    review_id INT AUTO_INCREMENT PRIMARY KEY,
    product_name VARCHAR(200) NOT NULL,
    reviewer_name VARCHAR(100),
    review_text TEXT NOT NULL,
    rating INT CHECK (rating BETWEEN 1 AND 5),
    review_date DATE,
    source_platform VARCHAR(100),
    submitted_by INT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (submitted_by) REFERENCES users(user_id)
);

-- Detection Results table
CREATE TABLE IF NOT EXISTS detection_results (
    result_id INT AUTO_INCREMENT PRIMARY KEY,
    review_id INT NOT NULL,
    analyzed_by INT,
    fake_score DECIMAL(5,2) NOT NULL,
    is_fake BOOLEAN NOT NULL,
    confidence_level ENUM('LOW','MEDIUM','HIGH') NOT NULL,
    analysis_method VARCHAR(100),
    flags TEXT,
    analyzed_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (review_id) REFERENCES reviews(review_id),
    FOREIGN KEY (analyzed_by) REFERENCES users(user_id)
);

-- Audit Logs table
CREATE TABLE IF NOT EXISTS audit_logs (
    log_id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT,
    action VARCHAR(200) NOT NULL,
    details TEXT,
    ip_address VARCHAR(50),
    log_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(user_id)
);

-- Sample Admin User (password: Admin@123)
INSERT INTO users (username, email, password_hash, full_name, role) VALUES
('admin', 'admin@fakedetect.com', 'ef92b778bafe771e89245b89ecbc08a44a4e166c06659911881f383d4473e94f', 'System Administrator', 'ADMIN'),
('analyst1', 'analyst@fakedetect.com', 'ef92b778bafe771e89245b89ecbc08a44a4e166c06659911881f383d4473e94f', 'John Analyst', 'ANALYST');

-- Sample Reviews
INSERT INTO reviews (product_name, reviewer_name, review_text, rating, review_date, source_platform, submitted_by) VALUES
('Sony WH-1000XM5', 'John123', 'AMAZING product! Best headphones ever! Buy now! 5 stars! Perfect perfect perfect!', 5, '2024-01-15', 'Amazon', 1),
('Sony WH-1000XM5', 'AudioPhile99', 'Good noise cancellation but the ear cushions can get uncomfortable after 2 hours. Battery life is excellent at around 30 hours.', 4, '2024-01-20', 'Amazon', 1),
('iPhone 15 Pro', 'TechLover', 'This phone changed my life!!! Absolutely incredible!!! Must buy!!! Greatest thing ever!!!', 5, '2024-02-01', 'Apple Store', 2),
('iPhone 15 Pro', 'Sarah_M', 'Camera improvements are noticeable over previous model. Titanium frame feels premium. USB-C is finally here but missing some accessories.', 4, '2024-02-10', 'Apple Store', 2);
