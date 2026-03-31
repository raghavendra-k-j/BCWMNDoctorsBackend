ALTER TABLE `appointment_cancellation`
    ADD COLUMN IF NOT EXISTS `apcl_pg_fee_absorbed` BOOLEAN NULL COMMENT 'Whether the PG fee was absorbed by the clinic (FIXED_PERCENTAGE policy only). NULL = not applicable, TRUE = clinic absorbed, FALSE = user absorbed.';
