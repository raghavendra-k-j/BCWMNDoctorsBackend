CREATE TABLE legal_document (
    document_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    facility_id BIGINT NOT NULL,
    document_key VARCHAR(60) NOT NULL,
    title VARCHAR(255) NOT NULL,
    revision_no INT NOT NULL,
    content LONGTEXT NOT NULL,
    applies_to VARCHAR(20) NOT NULL,
    is_active TINYINT(1) NOT NULL,
    effective_from DATETIME NULL,
    created_by BIGINT NULL,
    created_at DATETIME NULL,
    updated_by BIGINT NULL,
    updated_at DATETIME NULL,
    UNIQUE KEY uk_legal_doc_key_rev (facility_id, document_key, revision_no)
);

CREATE TABLE legal_document_acceptance (
    acceptance_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    document_id BIGINT NOT NULL,
    staff_id BIGINT NULL,
    patient_id BIGINT NULL,
    accepted_at DATETIME NOT NULL
);
