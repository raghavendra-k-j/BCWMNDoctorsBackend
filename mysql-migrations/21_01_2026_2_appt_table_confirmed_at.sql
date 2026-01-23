-- Add confirmed_at column to appointment table
ALTER TABLE `appointment`
ADD COLUMN `apts_confirmed_at` DATETIME DEFAULT NULL AFTER `apts_hold_expires_at`;
