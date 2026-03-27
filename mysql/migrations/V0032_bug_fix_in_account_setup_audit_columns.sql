ALTER TABLE `otp_session` 
  RENAME COLUMN `otsn_created_at` TO `created_at`,
  RENAME COLUMN `otsn_updated_at` TO `updated_at`;

ALTER TABLE `otp_code` 
  RENAME COLUMN `otcd_created_at` TO `created_at`,
  RENAME COLUMN `otcd_updated_at` TO `updated_at`;