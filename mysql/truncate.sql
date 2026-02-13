SET FOREIGN_KEY_CHECKS = 0;

-- 1. Truncate all tables
TRUNCATE TABLE `appointment`;
TRUNCATE TABLE `appointment_cancellation`;
TRUNCATE TABLE `appointment_meeting`;
TRUNCATE TABLE `appointment_meeting_participant`;
TRUNCATE TABLE `appointment_notifications`;
TRUNCATE TABLE `appointment_payment`;
TRUNCATE TABLE `appointment_refund`;
TRUNCATE TABLE `appointment_reschedule`;
TRUNCATE TABLE `appointment_visit`;
TRUNCATE TABLE `audit_log`;
TRUNCATE TABLE `account_setup`;
TRUNCATE TABLE `login_session`;
TRUNCATE TABLE `medical_history`;
TRUNCATE TABLE `medical_history_data`;
TRUNCATE TABLE `obstetric_history`;
TRUNCATE TABLE `obstetric_summary`;
TRUNCATE TABLE `patient`;
TRUNCATE TABLE `patient_uploaded_report`;
TRUNCATE TABLE `pregnancy_episode`;
TRUNCATE TABLE `prescription_details`;
TRUNCATE TABLE `transcription_log`;
TRUNCATE TABLE `user_token`;
TRUNCATE TABLE `verification`;
TRUNCATE TABLE `verification_code`;
TRUNCATE TABLE `verification_otp`;
TRUNCATE TABLE `visit_diagnosis`;
TRUNCATE TABLE `visit_diagnosis_followup`;
TRUNCATE TABLE `visit_examination`;
TRUNCATE TABLE `visit_gynaecology`;
TRUNCATE TABLE `visit_header`;
TRUNCATE TABLE `visit_history`;
TRUNCATE TABLE `visit_management`;
TRUNCATE TABLE `legal_document_acceptance`;
TRUNCATE TABLE `named_lock`;
TRUNCATE TABLE `facility_staff`;
TRUNCATE TABLE `user_password`;
TRUNCATE TABLE `doctor_details`;
TRUNCATE TABLE `doctor_availability`;
TRUNCATE TABLE `doctor_consultation_fee`;
TRUNCATE TABLE `doctor_nonworking_days`;
TRUNCATE TABLE `doctor_timeslots`;
TRUNCATE TABLE `staff_role`;
TRUNCATE TABLE `staff_role_permission`;
TRUNCATE TABLE `facility`;
TRUNCATE TABLE `facility_branch`;
TRUNCATE TABLE `facility_holiday`;
TRUNCATE TABLE `investigation_header`;

-- 2. Set Auto Increment to 10000 (5 digits) for requested tables
ALTER TABLE `facility` AUTO_INCREMENT = 10000;
ALTER TABLE `facility_branch` AUTO_INCREMENT = 10000;
ALTER TABLE `facility_staff` AUTO_INCREMENT = 10000;

SET FOREIGN_KEY_CHECKS = 1;