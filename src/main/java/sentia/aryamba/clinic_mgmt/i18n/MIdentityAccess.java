package sentia.aryamba.clinic_mgmt.i18n;

import lombok.Getter;

public enum MIdentityAccess implements Msg {

    //#region Common Errors
    user_inactive_detail("This account is currently inactive."),
    //#endregion


    //#region Forbidden
    //Code Review: COMPLETED
    forbidden_title("Permission Denied"),
    forbidden_detail("You are not authorized to perform this operation."),
    //#endregion

    //#region Auth & Session
    // Titles
    login_failed_title("Unable to Log In"),
    access_denied_title("Access Not Allowed"),
    session_expired_title("Please Log In Again"),
    session_invalid_title("Please Log In Again"),
    resource_not_found_title("Page Not Found"),




    // Details - Credentials & User Status
    invalid_credentials_detail("The {0} or password you entered is incorrect. Please check your information and try again."),
    user_not_found_detail("We couldn't find an account matching the information you provided. Please check your details and try again."),
    user_not_found_title("User Not Found"),
    staff_not_found_detail("We couldn't find your staff account. Please contact your administrator for assistance."),
    staff_inactive_detail("Your staff account is currently inactive. Please contact your administrator for help."),
    patient_not_found_detail("We couldn't find your account. Please contact support for assistance."),
    patient_inactive_detail("Your account is currently inactive. Please contact support for help."),
    role_inactive_detail("Your account access has been temporarily disabled. If you think this is a mistake, please contact support."),

    // Details - Authorization & Token
    auth_required_detail("Please log in to access this page."),
    token_invalid_detail("Your login is no longer valid. Please log in again to continue."),
    staff_auth_required_detail("This page is only available to staff members. Please log in with a staff account."),
    patient_auth_required_detail("This page is only available to registered users. Please log in with your account."),
    facility_mismatch_detail("You don't have permission to access information from this location."),

    // Details - Session
    session_not_found_detail("Your session could not be found. It may have been removed or you may have logged in from another device. Please log in again."),
    session_inactive_detail("You've been logged out from this device. This may happen if you logged in from another browser or device, or if your session was ended by an administrator. Please log in again to continue."),
    session_expired_detail("Your session has expired due to inactivity. For your security, please log in again to continue."),
    session_logged_out_elsewhere_detail("You've been logged out because your account was accessed from another device or browser. If this wasn't you, please secure your account and log in again."),
    session_mismatch_detail("Your session credentials don't match our records. This may indicate your session was invalidated. Please log in again for your security."),
    session_type_invalid_detail("You're logged in with the wrong type of account for this page. Please log in with the correct account."),
    session_type_expected_staff_detail("This page requires a staff account. Please log in with your staff credentials."),
    session_type_expected_patient_detail("This page requires a user account. Please log in with your account."),
    //#endregion


    //#region Onboarding Status
    get_onboarding_status_failed_title("Unable to Retrieve Onboarding Status"),
    //#endregion


    //#region Password Reset
    password_reset_initiate_failed_title("Unable to Send OTP"),
    password_reset_resend_failed_title("Unable to Resend OTP"),
    password_reset_verify_failed_title("OTP Verification Failed"),
    password_reset_change_failed_title("Unable to Update Password"),

    password_reset_invalid_identifier_detail("The mobile number or email address you entered is not in the correct format. Please double-check and try again."),
    password_reset_user_not_found_detail("An account with these details could not be found. Please check if the mobile number or email entered is correct."),
    password_reset_channel_disabled_detail("OTP delivery via {0} is temporarily unavailable. Please try using a different method."),
    password_reset_session_not_found_detail("This session has timed out for security reasons. Please start the process again."),
    password_reset_already_verified_detail("This OTP has already been used. If the process was not completed, please request a new code."),
    password_reset_max_attempts_detail("The maximum number of attempts has been exceeded. For security, this session is now closed. Please start over to get a new code."),
    password_reset_otp_expired_detail("The OTP has expired. Please request a new code to continue."),
    password_reset_invalid_code_detail("The OTP you entered is incorrect. Please double-check the code sent to you and try again."),
    password_reset_not_verified_detail("The OTP must be verified before the password can be updated. Please enter the code sent to your mobile or email first."),
    password_reset_update_failed_detail("There was a technical problem while saving your new password. The old password has not been changed. Please try again in a few minutes."),
    password_reset_rate_limit_ip_detail("Too many password reset attempts from your device. Please wait {0} minutes before trying again."),
    password_reset_rate_limit_identifier_detail("Too many password reset attempts for this account. Please wait {0} minutes before trying again."),
    //#endregion


    //#region Change Password
    change_password_failed_title("Unable to Change Password"),
    change_password_incorrect_current_detail("The current password you entered is incorrect. Please try again."),
    change_password_same_as_current_detail("Your new password cannot be the same as your current password."),
    change_password_update_failed_detail("Unable to update your password. Please try again later."),
    change_password_success_detail("Your password has been changed successfully."),
    //#endregion


    //#region Email Verification
    email_verification_init_failed_title("Unable to initiate the email verification process"),
    email_verification_request_not_found_detail("The email verification request could not be found. It may have expired or been completed already."),
    email_verification_rate_limit_exceeded_detail("You have reached the maximum number of verification requests. Please try again in {0} minutes."),
    email_verification_not_yours_detail("This verification request does not belong to your account."),

    email_otp_verification_failed_title("Email OTP verification failed"),
    email_otp_status_not_pending_detail("The email verification request is no longer pending. Please initiate a new verification request if needed."),
    email_otp_expired_detail("The email verification code has expired. Please request a new code to continue."),
    email_otp_incorrect_code_detail("The verification code you entered is incorrect. Please check and try again."),
    email_otp_incorrect_remaining_detail("The code you entered is incorrect. You have {0} attempts remaining."),
    email_otp_max_attempts_exceeded_detail("Too many incorrect attempts. Please request a new verification code."),
    email_otp_verified_message("Your email has been verified successfully."),

    email_verification_email_must_be_not_same_as_current_detail("The new email address cannot be the same as the current one."),
    email_must_match_be_same_as_current_email_detail("The email address must match the current one on record."),
    email_verification_account_must_have_email_detail("Your account does not have an email address associated with it. Please contact support for assistance."),
    email_verification_already_verified_detail("This email address has already been verified."),
    email_verification_email_already_exists_detail("This email address is already associated with another account. Please use a different email address."),
    //#endregion


    //#region Resend Email OTP
    email_otp_resend_failed_title("Unable to resend email verification code"),
    email_otp_resend_success_message("A new verification code has been sent to your email."),
    email_otp_resend_must_wait_detail("Please wait {0} before requesting a new code."),
    email_otp_resend_max_attempts_detail("You have reached the maximum number of resend attempts ({0}). Please start a new verification."),
    email_otp_request_expired_detail("The email verification request has expired. Please initiate a new verification process."),
    email_otp_request_status_not_pending_detail("The email verification request is no longer pending. Please initiate a new verification request if needed."),
    email_otp_delivery_unknown_error_detail("An unexpected error occurred while sending the verification code. Please try again."),
    email_otp_delivery_facility_not_found_detail("System configuration error. Please contact support."),
    //#endregion


    //#region Phone Verification
    phone_verification_init_failed_title("Unable to initiate the phone verification process"),
    phone_verification_request_not_found_detail("The phone verification request could not be found. It may have expired or been completed already."),
    phone_verification_rate_limit_exceeded_detail("You have reached the maximum number of verification requests. Please try again in {0} minutes."),
    phone_verification_not_yours_detail("This verification request does not belong to your account."),
    phone_verification_account_must_have_phone_detail("Your account does not have a phone number associated with it. Please contact support for assistance."),
    phone_must_match_current_phone_detail("The phone number must match the current one on record."),
    phone_verification_phone_must_not_be_same_as_current_detail("The new phone number cannot be the same as the current one."),
    phone_verification_already_verified_detail("This phone number has already been verified."),

    phone_otp_verification_failed_title("Phone OTP verification failed"),
    phone_otp_status_not_pending_detail("The phone verification request is no longer pending. Please initiate a new verification request if needed."),
    phone_otp_expired_detail("The phone verification code has expired. Please request a new code to continue."),
    phone_otp_incorrect_code_detail("The verification code you entered is incorrect. Please check and try again."),
    phone_otp_incorrect_remaining_detail("The code you entered is incorrect. You have {0} attempts remaining."),
    phone_otp_max_attempts_exceeded_detail("Too many incorrect attempts. Please request a new verification code."),
    phone_otp_verified_message("Your phone number has been verified successfully."),
    phone_otp_request_expired_detail("The phone verification request has expired. Please initiate a new verification process."),
    phone_otp_request_status_not_pending_detail("The phone verification request is no longer pending. Please initiate a new verification request if needed."),

    phone_otp_resend_failed_title("Unable to resend phone verification code"),
    phone_otp_resend_success_message("A new verification code has been sent to your phone."),
    phone_otp_resend_must_wait_detail("Please wait {0} before requesting a new code."),
    phone_otp_resend_max_attempts_detail("You have reached the maximum number of resend attempts ({0}). Please start a new verification."),
    //#endregion


    //#region Verification (Generic - Legacy)
    verification_initiate_failed_title("Unable to Send Verification Code"),
    verification_resend_failed_title("Unable to Resend Verification Code"),
    verification_verify_failed_title("Verification Failed"),

    verification_invalid_email_detail("The phone number format is invalid."),
    verification_invalid_phone_detail("The email address format is invalid."),
    verification_channel_disabled_detail("Verification via {0} is temporarily unavailable."),
    verification_session_not_found_detail("This verification session has expired. Please start again."),
    verification_already_verified_detail("This email or phone is already verified."),
    verification_max_attempts_detail("Too many incorrect attempts. Please request a new code."),
    verification_otp_expired_detail("The verification code has expired. Please request a new one."),
    verification_invalid_code_detail("The code you entered is incorrect. Please try again."),
    verification_update_failed_detail("Could not update verification status. Please try again."),
    verification_rate_limit_ip_detail("Too many verification attempts. Please wait {0} minutes."),
    verification_rate_limit_identifier_detail("Too many verification attempts for this account. Please wait {0} minutes."),
    //#endregion


    //#region Skip Setup Steps
    skip_doctor_profile_setup_failed_title("Profile Details Required"),
    skip_doctor_profile_setup_not_allowed_detail("Skipping profile setup is not allowed. Please complete your profile details."),
    skip_phone_verification_failed_title("Phone Verification Required"),
    skip_phone_verification_not_allowed_detail("Skipping phone verification is not allowed. Please verify your phone number."),
    skip_email_verification_failed_title("Email Verification Required"),
    skip_email_verification_not_allowed_detail("Skipping email verification is not allowed. Please verify your email address."),
    //#endregion


    //#region Accept Consent
    accept_consent_failed_title("Unable to save your consent"),
    accept_consent_document_not_found_detail("Consent document not found. Please contact support if this issue persists."),
    //#endregion


    //#region Token Based Login
    invalid_or_expired_token_detail("The login token is invalid or has expired. Please request a new login link."),
    //#endregion


    ;

    public static final String PREFIX = "auth.";

    @Getter
    private final String value;

    MIdentityAccess(String value) {
        this.value = value;
    }

    @Override
    public String getKey() {
        return PREFIX + this.name();
    }
}