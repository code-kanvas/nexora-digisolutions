CREATE TABLE IF NOT EXISTS admins (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(255) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    enabled BOOLEAN NOT NULL DEFAULT TRUE
);

CREATE TABLE IF NOT EXISTS customer_enquiries (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    customer_name VARCHAR(120) NOT NULL,
    phone_number VARCHAR(20) NOT NULL,
    email VARCHAR(180),
    service_required VARCHAR(120),
    message VARCHAR(4000) NOT NULL,
    enquiry_source VARCHAR(30) NOT NULL,
    lead_status VARCHAR(30) NOT NULL,
    created_at TIMESTAMP,
    updated_at TIMESTAMP,
    excel_sync_status VARCHAR(30),
    google_sheets_sync_status VARCHAR(30),
    INDEX idx_enquiry_phone (phone_number),
    INDEX idx_enquiry_status (lead_status),
    INDEX idx_enquiry_created (created_at)
);

CREATE TABLE IF NOT EXISTS whatsapp_messages (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    phone_number VARCHAR(30),
    message VARCHAR(4000),
    whatsapp_message_id VARCHAR(255),
    received_at TIMESTAMP
);

CREATE TABLE IF NOT EXISTS sync_logs (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    enquiry_id BIGINT,
    sync_type VARCHAR(30),
    status VARCHAR(30),
    details VARCHAR(4000),
    attempted_at TIMESTAMP
);
