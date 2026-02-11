-- Disable safe update mode for this session to allow bulk updates
SET SQL_SAFE_UPDATES = 0;

-- 1. Add column as nullable first to allow backfilling
ALTER TABLE `appointment_payment`
ADD COLUMN `appy_is_payment_received` tinyint(1) DEFAULT NULL AFTER `appy_net_amount`;

-- 2. Backfill existing data based on payment status
UPDATE `appointment_payment`
SET `appy_is_payment_received` = CASE
    WHEN `appy_payment_status` = 'SUCCESS' THEN 1
    ELSE 0
END
WHERE `appy_is_payment_received` IS NULL;

-- 3. Apply NOT NULL constraint now that data is populated
ALTER TABLE `appointment_payment`
MODIFY COLUMN `appy_is_payment_received` tinyint(1) NOT NULL DEFAULT 0;

-- Re-enable safe update mode
SET SQL_SAFE_UPDATES = 1;