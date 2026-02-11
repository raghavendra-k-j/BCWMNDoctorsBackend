-- Messaging Channel Master Table
-- Stores configuration for SMS, WhatsApp, and Email notification channels

CREATE TABLE `messaging_channel_master` (
  -- Primary Key
  `messaging_channel_id` BIGINT NOT NULL AUTO_INCREMENT,

  -- Identification
  `channel_code` VARCHAR(50) NOT NULL COMMENT 'Unique code like REG_PATIENT',
  `channel_name` VARCHAR(100) NOT NULL COMMENT 'Display name like PatientRegistrationSuccess',
  `description` TEXT COMMENT 'Description of when this channel is used',

  -- SMS Configuration
  `sms_enabled` TINYINT(1) NOT NULL DEFAULT 0,
  `sms_template_id` VARCHAR(100) COMMENT 'SMS provider template ID',

  -- WhatsApp Configuration
  `whatsapp_enabled` TINYINT(1) NOT NULL DEFAULT 0,
  `whatsapp_template_name` VARCHAR(100) COMMENT 'WhatsApp Business API template name',

  -- Email Configuration
  `email_enabled` TINYINT(1) NOT NULL DEFAULT 0,
  `email_template_path` VARCHAR(200) COMMENT 'Folder path containing subject.txt and content.html',

  -- Template Parameters
  `template_params_path` VARCHAR(200) COMMENT 'JSON file path for template parameters',

  PRIMARY KEY (`messaging_channel_id`),
  UNIQUE KEY `uk_channel_code` (`channel_code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- Master Data for Messaging Channels

INSERT INTO `messaging_channel_master`
(`channel_code`, `channel_name`, `description`, `sms_enabled`, `sms_template_id`, `whatsapp_enabled`, `whatsapp_template_name`, `email_enabled`, `email_template_path`, `template_params_path`)
VALUES
-- Registration
('REG_PATIENT', 'PatientRegistrationSuccess', 'Confirmation of successful patient registration.', 0, '1107176459829736961', 1, 'patient_registration_confirmation', 1, 'patient-registration-success', 'patient-registration'),
('REG_DOCTOR_STAFF', 'DoctorStaffRegistrationSuccess', 'Confirmation of successful doctor or staff registration.', 0, '1107176966311304269', 1, 'registration_confirmation_doctor_staff', 1, 'doctor-staff-registration-success', 'staff-doctor-reg'),

-- OTP Authentication
('OTP_FIRST_TIME', 'FirstTimeOTPAuthentication', 'One-time password for first-time user authentication.', 0, '1107176970277912329', 1, 'firsttime_otp_auth_sysbased', 1, 'first-time-otp-auth', 'otp-first-time'),
('OTP_LOGIN', 'OTPLoginVerification', 'One-time password for secure login verification.', 0, '1107176970293126891', 1, 'login_otp_verification_sysbased', 1, 'login-otp-verification', 'otp-login'),

-- Appointments
('APPT_BOOK_CONFIRM_PATIENT', 'AppointmentBookingConfirmationPatient', 'Confirmation of online appointment booking with meeting details.', 1, '1107176970316049442', 1, 'aptmt_booking_confirm_patient', 1, 'appointment-booking-patient', 'appointment-booking-patient'),
('APPT_REMINDER_PATIENT', 'AppointmentReminderPatient', 'Reminder for upcoming patient appointment with meeting details.', 0, '1107176970366780672', 1, 'aptmt_reminder_patient', 1, 'appointment-reminder-patient', 'appointment-reminder-patient'),
('APPT_REMINDER_DOCTOR', 'AppointmentReminderDoctor', 'Reminder for upcoming doctor appointment with meeting details.', 0, '1107176970354575669', 1, 'aptmt_reminder_doctor', 1, 'appointment-reminder-doctor', 'appointment-reminder-doctor'),
('APPT_RESCHEDULE', 'AppointmentReschedule', 'Information about changes to an existing appointment.', 1, '1107176970482899128', 1, 'aptmt_reschedule', 1, 'appointment-reschedule', 'appointment-reschedule'),
('APPT_CANCEL_PATIENT', 'AppointmentCancelledPatient', 'Information about appointment cancellation for patient.', 0, '1107177029849504331', 0, NULL, 1, 'appointment-cancel-patient', 'appointment-cancel-patient'),
('APPT_CANCEL_DOCTOR', 'AppointmentCancelledDoctor', 'Information about appointment cancellation by doctor to Patient.', 1, '1107176970342716101', 0, 'aptmt_cancel_hosp', 1, 'appointment-cancel-doctor', 'appointment-cancel-doctor'),
('APPT_MISSED_PATIENT', 'MissedAppointmentAlertPatient', 'Alert indicating that the appointment was missed.', 0, '1107176970332249366', 1, 'aptmt_missed_patient', 1, 'missed-appointment-patient', 'missed-appointment-patient'),

-- Follow-up
('FOLLOWUP_DUE', 'FollowupDueReminder', 'Reminder indicating a follow-up consultation is due.', 0, '1107176970324645765', 1, 'followup_reminder', 1, 'followup-due-reminder', 'followup-due-reminder'),

-- Payment
('PAYMENT_INITIATE_ONLINE', 'PaymentInitiate', 'Request to complete payment for online consultation.', 0, '1107176970472062257', 1, 'make_payment_online', 1, 'payment-initiate', 'make-payment'),
('PAYMENT_SUCCESS', 'PaymentSuccess', 'Confirmation of successful payment.', 0, '1107176970461971533', 1, 'payment_success', 1, 'payment-success', 'payment-success'),
('PAYMENT_PENDING', 'PaymentPending', 'Notification indicating payment is pending.', 0, '1107176970451704459', 1, 'payment_pending', 1, 'payment-pending', 'payment-pending'),
('PAYMENT_FAILURE', 'PaymentFailure', 'Information about a failed payment.', 0, '1107176970441044071', 1, 'payment_failure', 1, 'payment-failure', 'payment-failure'),

-- Password
('PASSWORD_FORGOT', 'ForgotPassword', 'Instructions to recover account access.', 0, '1107176970425204667', 0, NULL, 1, 'forgot-password', 'forgot-password'),
('PASSWORD_RESET', 'ResetPassword', 'Instructions to reset account password.', 0, '1107176970406857235', 1, 'reset_password', 1, 'reset-password', 'reset-password'),
('PASSWORD_CHANGE', 'ChangePassword', 'Confirmation of password update.', 0, '1107176970395364168', 1, 'change_password', 1, 'change-password', 'change-password'),
('PASSWORD_EXPIRY', 'PasswordExpiry', 'Alert indicating password expiry.', 0, '1107176970388361722', 1, 'password_expiry', 1, 'password-expiry', 'password-expiry'),

-- Verification
('EMAIL_VERIFY', 'EmailVerification', 'Verification of registered email address.', 0, NULL, 0, NULL, 1, 'email-verification', 'email-verification'),
('MOBILE_VERIFY', 'MobileNumberVerification', 'Verification of registered mobile number.', 0, '1107176970379747371', 1, 'mob_verification_otp', 1, 'mobile-verification', 'mobile-verification');
