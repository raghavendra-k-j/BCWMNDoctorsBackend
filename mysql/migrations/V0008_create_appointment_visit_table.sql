
CREATE TABLE appointment_visit (
    appointment_visit_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    appointment_id BIGINT NOT NULL,
    visit_internal_category VARCHAR(20) NOT NULL,
    visit_id INT NOT NULL,
    created_at DATETIME,
    INDEX idx_appointment_id (appointment_id),
    INDEX idx_visit_internal_category_and_id (visit_internal_category, visit_id)
);