package sentia.aryamba.clinic_mgmt.i18n;

import lombok.Getter;

public enum MIdentityAccess implements Msg {

    // Titles
    login_failed_title("Unable to Log In"),
    access_denied_title("Access Not Allowed"),
    session_expired_title("Please Log In Again"),
    session_invalid_title("Please Log In Again"),
    resource_not_found_title("Page Not Found"),

    // Details - Credentials & User Status
    invalid_credentials_detail("The {0} or password you entered is incorrect. Please check your information and try again."),
    user_inactive_detail("Your account is currently inactive. Please contact support for help reactivating it."),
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

    //#region Onboarding
    get_onboarding_status_failed_title("Unable to Retrieve Onboarding Status"),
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