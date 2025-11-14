CREATE TABLE facility (
    -- Primary Key
    facility_id BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,

    -- Unique Code
    facility_code VARCHAR(32),

    -- Basic Info
    name VARCHAR(150) NOT NULL,
    type VARCHAR(50) NOT NULL,
    logo_url VARCHAR(255),

    -- Address
    address_line1 VARCHAR(200) NOT NULL,
    address_line2 VARCHAR(200),
    city VARCHAR(100) NOT NULL,
    state VARCHAR(100) NOT NULL,
    pincode VARCHAR(6) NOT NULL,
    country VARCHAR(50) NOT NULL,

    -- Contact
    phone VARCHAR(15) NOT NULL,
    email VARCHAR(60),
    website VARCHAR(120),

    -- Status
    is_active BOOLEAN,
    activated_at DATETIME,
    inactivated_at DATETIME,
    inactivated_reason VARCHAR(150),

    -- Audit
    created_at DATETIME NOT NULL,
    created_by BIGINT UNSIGNED,
    updated_at DATETIME NOT NULL,
    updated_by BIGINT UNSIGNED,

    -- Constraints
    UNIQUE KEY uk_facility_code (facility_code)
);


CREATE TABLE branch (
    -- Primary Key
    branch_id BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,

    -- Foreign Key
    facility_id BIGINT UNSIGNED NOT NULL,

    -- Unique Code (per facility)
    branch_code VARCHAR(32),

    -- Basic Info
    name VARCHAR(100) NOT NULL,
    type VARCHAR(50),
    logo_url VARCHAR(255),

    -- Address
    address_line1 VARCHAR(200) NOT NULL,
    address_line2 VARCHAR(200),
    city VARCHAR(100) NOT NULL,
    state VARCHAR(100) NOT NULL,
    pincode VARCHAR(6) NOT NULL,
    country VARCHAR(50) NOT NULL,

    -- Contact
    phone VARCHAR(15),
    email VARCHAR(60),
    website VARCHAR(120),

    -- Status
    is_active BOOLEAN,
    activated_at DATETIME,
    inactivated_at DATETIME,
    inactivated_reason VARCHAR(150),

    -- Audit
    created_at DATETIME NOT NULL,
    created_by BIGINT UNSIGNED,
    updated_at DATETIME NOT NULL,
    updated_by BIGINT UNSIGNED,

    -- Foreign Key Constraint
    CONSTRAINT fk_branch_facility
        FOREIGN KEY (facility_id) REFERENCES facility(facility_id)
);


CREATE TABLE staff_role (
    -- Primary Key
    role_id BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,

    -- Foreign Keys
    facility_id BIGINT UNSIGNED NOT NULL,
    branch_id BIGINT UNSIGNED NOT NULL,

    -- Basic Info
    name VARCHAR(100) NOT NULL,
    description VARCHAR(255),

    -- Audit
    created_at DATETIME NOT NULL,
    created_by BIGINT UNSIGNED,
    updated_at DATETIME NOT NULL,
    updated_by BIGINT UNSIGNED,

    -- Constraints
    UNIQUE KEY uk_staff_role_facility_branch_name (facility_id, branch_id, name),
    KEY idx_staff_role_facility_id (facility_id),
    KEY idx_staff_role_branch_id (branch_id),
    CONSTRAINT fk_staff_role_facility
        FOREIGN KEY (facility_id) REFERENCES facility (facility_id),
    CONSTRAINT fk_staff_role_branch
        FOREIGN KEY (branch_id) REFERENCES branch (branch_id)
);


CREATE TABLE staff (
    -- Primary Key
    staff_id BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,

    -- Foreign Keys
    facility_id BIGINT UNSIGNED NOT NULL,
    branch_id BIGINT UNSIGNED NOT NULL,
    role_id BIGINT UNSIGNED NOT NULL,

    -- Staff Code
    staff_code VARCHAR(32),

    -- Basic Info
    username VARCHAR(40) NOT NULL,
    first_name VARCHAR(100) NOT NULL,
    last_name VARCHAR(100),
    gender ENUM('Male','Female','Other') NOT NULL,

    -- Contact
    email VARCHAR(60) NOT NULL,
    phone VARCHAR(15),

    -- Authentication
    password_hash VARCHAR(255),
    is_init_password_changed BOOLEAN,

    -- Profile
    profile_picture_url VARCHAR(255),
    show_profile_picture BOOLEAN,

    -- Verification
    is_email_verified BOOLEAN,
    email_verified_at DATETIME,
    is_phone_verified BOOLEAN,
    phone_verified_at DATETIME,

    -- Terms Acceptance
    tac_accepted BOOLEAN,
    tac_accepted_at DATETIME,

    -- Audit
    created_at DATETIME NOT NULL,
    created_by BIGINT UNSIGNED,
    updated_at DATETIME NOT NULL,
    updated_by BIGINT UNSIGNED,

    -- Constraints
    UNIQUE KEY uk_staff_facility_branch_code (facility_id, branch_id, staff_code),
    UNIQUE KEY uk_staff_facility_branch_username (facility_id, branch_id, username),
    UNIQUE KEY uk_staff_facility_branch_email (facility_id, branch_id, email),
    KEY idx_staff_facility_id (facility_id),
    KEY idx_staff_branch_id (branch_id),
    KEY idx_staff_role_id (role_id),
    CONSTRAINT fk_staff_facility
        FOREIGN KEY (facility_id) REFERENCES facility (facility_id),
    CONSTRAINT fk_staff_branch
        FOREIGN KEY (branch_id) REFERENCES branch (branch_id),
    CONSTRAINT fk_staff_role
        FOREIGN KEY (role_id) REFERENCES staff_role (role_id)
);



