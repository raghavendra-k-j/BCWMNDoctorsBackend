SET FOREIGN_KEY_CHECKS = 0;

-- 1. Insert into appointment_type_master
-- Manual IDs are required here (1, 2, 3) because AUTO_INCREMENT is missing in schema
INSERT INTO `wmn_dev`.`appointment_type_master`
(`appointment_type_master_id`, `aptm_apt_type_name`, `is_active`, `created_at`)
VALUES
(1, 'First-time', 1, NOW()),
(2, 'Follow-up', 1, NOW()),
(3, 'Reports review', 1, NOW());

-- 2. Insert into clinical_category_master
-- IDs will be generated automatically due to AUTO_INCREMENT
INSERT INTO `wmn_dev`.`clinical_category_master`
(`cctm_name`)
VALUES
('Gynae'),
('Antenatal'),
('Post-natal'),
('General');

SET FOREIGN_KEY_CHECKS = 1;
