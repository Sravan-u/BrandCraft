-- BrandCraft Database Schema
CREATE DATABASE IF NOT EXISTS brandcraft;
USE brandcraft;

CREATE TABLE users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    email VARCHAR(150) UNIQUE NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

CREATE TABLE brand_projects (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    business_name VARCHAR(200) NOT NULL,
    industry VARCHAR(100),
    tone VARCHAR(100),
    keywords TEXT,
    target_audience VARCHAR(200),
    status ENUM('PENDING','GENERATING','COMPLETE','FAILED') DEFAULT 'PENDING',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

CREATE TABLE brand_assets (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    project_id BIGINT NOT NULL,
    asset_type ENUM('LOGO','COLOR_PALETTE','TAGLINE','TYPOGRAPHY','BRAND_KIT') NOT NULL,
    asset_data LONGTEXT NOT NULL COMMENT 'JSON blob of asset content',
    version INT DEFAULT 1,
    is_active BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (project_id) REFERENCES brand_projects(id) ON DELETE CASCADE
);

CREATE TABLE taglines (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    project_id BIGINT NOT NULL,
    tagline_text VARCHAR(500) NOT NULL,
    score DECIMAL(4,2),
    is_selected BOOLEAN DEFAULT FALSE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (project_id) REFERENCES brand_projects(id) ON DELETE CASCADE
);

CREATE TABLE generation_logs (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    project_id BIGINT NOT NULL,
    module VARCHAR(50) NOT NULL,
    prompt_used TEXT,
    duration_ms INT,
    status ENUM('SUCCESS','FAILED') NOT NULL,
    error_message TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (project_id) REFERENCES brand_projects(id)
);

-- Sample data
INSERT INTO users (name, email, password_hash) VALUES
('Demo User', 'demo@brandcraft.ai', '$2a$10$examplehashedpassword');
