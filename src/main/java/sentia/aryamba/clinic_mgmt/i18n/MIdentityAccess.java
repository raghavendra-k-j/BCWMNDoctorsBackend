package sentia.aryamba.clinic_mgmt.i18n;

import lombok.Getter;

public enum MIdentityAccess implements Msg {

    //#region Common Errors
    user_inactive_detail("This account is currently inactive."),
    //#endregion

    // Titles
    login_failed_title("Unable to Log In"),
    access_denied_title("Access Not Allowed"),
    session_expired_title("Please Log In Again"),
    session_invalid_title("Please Log In Again"),
    resource_not_found_title("Page Not Found"),

    // Details - Credentials & User Status
    invalid_credentials_detail("The {0} or password you entered is incorrect. Please check your information and try again."),
    user_not_found_detail("We couldn't find an account matching the information you provided. Please check your details and try again."),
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

    forbidden_title("Insufficient Permissions"),
    forbidden_detail("Your account lacks the required permissions for this operation"),

    // Onboarding
    get_onboarding_status_failed_title("Unable to Retrieve Onboarding Status"),
    user_not_found_title("User Not Found"),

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