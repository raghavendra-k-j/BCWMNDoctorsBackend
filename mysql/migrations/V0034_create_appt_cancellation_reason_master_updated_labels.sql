UPDATE `appoinment_cancellation_reason_master`
SET `acrm_label` = 'Doctor not available' WHERE (`appt_cancellation_reason_code` = 'DOCTOR_NOT_AVAILABLE');
