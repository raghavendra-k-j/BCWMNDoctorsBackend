package sentia.aryamba.clinic_mgmt.i18n;

import lombok.Getter;

public enum MAccountSetup implements Msg {


    //#region Common Messages
    common_account_setup_unknow_error_title("We couldn't complete account setup"),
    common_account_setup_unknow_error_detail("Please try again. If the problem continues, contact your clinic."),

    common_account_setup_user_not_found_title("We couldn't find your account"),
    common_account_setup_user_not_found_detail("Check the email address or mobile number you entered and try again. If you still cannot continue, contact your clinic."),

    common_account_setup_already_completed_title("Your account is already ready"),
    common_account_setup_already_completed_detail("Your account setup is already complete. Please log in to continue."),

    common_account_setup_account_not_found_title("We couldn't continue from this page"),
    common_account_setup_account_not_found_detail("This page is no longer active. This can happen if you were " +
            "inactive for too long or if a newer account setup was started. Go to Login page and restart account setup."),

    common_account_setup_token_expired_title("This account setup page has expired"),
    common_account_setup_token_expired_detail("For your security, this page can no longer be used. Go to Login and restart account setup using the latest message or email you received."),
    
    common_account_setup_otp_session_expired_title("This verification code is no longer active"),
    common_account_setup_otp_session_expired_detail("Request a new verification code to continue."),

    common_account_setup_otp_already_verified_title("This contact detail is already verified"),
    common_account_setup_otp_already_verified_detail("You can continue to the next part of account setup."),

    common_account_setup_resend_cooldown_title("Please wait before requesting another code"),
    common_account_setup_resend_cooldown_detail("A verification code was sent recently. Please wait before requesting another one."),

    common_account_setup_rate_limited_title("Too many verification code requests"),
    common_account_setup_rate_limited_detail("To protect your account, we have paused new verification code requests for now. Please try again after the waiting period."),

    common_account_setup_step_mismatch_title("This page is out of date"),
    common_account_setup_step_mismatch_detail("Refresh the page to continue from the current part of account setup."),

    common_account_setup_identifier_edit_not_allowed_title("Use the {0} already shown"),
    common_account_setup_identifier_edit_not_allowed_detail("This clinic does not allow changing the {0} during account setup. Continue with the {0} already shown, or contact the clinic if it needs to be corrected."),

    common_account_setup_identifier_already_in_use_title("This {0} is already in use"),
    common_account_setup_identifier_already_in_use_detail("Enter a different {0}. If you believe this {0} should be available, contact your clinic."),

    common_account_setup_invalid_verification_identifier_title("Enter a valid {0}"),
    common_account_setup_invalid_verification_identifier_detail("Check the {0} and try again."),

    common_account_setup_incorrect_otp_title("That code is not correct"),
    common_account_setup_incorrect_otp_detail("Check the code and try again. {{remainingAttempts}} attempts remaining."),
    common_account_setup_incorrect_otp_detail_singular("Check the code and try again. 1 attempt remaining."),

    common_account_setup_otp_code_expired_title("This code has expired"),
    common_account_setup_otp_code_expired_detail("Request a new verification code and try again."),

    common_account_setup_retry_limit_exceeded_title("Too many incorrect codes"),
    common_account_setup_retry_limit_exceeded_detail("For your security, this code can no longer be used. Request a new code to continue."),

    common_account_setup_skip_not_allowed_title("Verification is required"),
    common_account_setup_skip_not_allowed_detail("You need to complete this verification before you can continue."),

    common_account_setup_verification_already_completed_title("Verification already completed"),
    common_account_setup_verification_already_completed_detail("This verification is already complete. Continue to the next part of account setup."),

    common_account_setup_verification_already_skipped_title("Verification already skipped"),
    common_account_setup_verification_already_skipped_detail("You have already chosen to skip this verification. Continue to the next part of account setup."),
    //#endregion

    //#region Doctor Profile
    common_account_setup_doctor_profile_error_title("We couldn't save your professional details"),
    common_account_setup_file_validation_error_title("Unsupported file"),
    //#endregion


    //#region Get Account Setup Data
    get_account_setup_data_failed_title("We couldn't load account setup details"),
    //#endregion

    

    //#region Common Errors
    account_setup_token_access_forbidden_title("We couldn't continue from this page"),
    account_setup_token_access_forbidden_detail("This page is no longer available. Go to Login and restart account setup using the latest message or email you received."),

    account_setup_token_required_title("Account setup page required"),
    account_setup_token_required_detail("Open the latest account setup page from your message or email to continue."),
    //#endregion

    // Token not found
    account_setup_token_not_found_title("We couldn't continue from this page"),
    account_setup_token_not_found_detail("This page is no longer active. Go to Login and restart account setup using the latest message or email you received."),

    // Account not found
    account_not_found_title("We couldn't find your account"),
    account_not_found_detail("Check the account details and try again. If you still cannot continue, contact your clinic."),

    // Account Inactive
    account_inactive_title("Your account is not active"),
    account_inactive_detail("Please contact your clinic for help before continuing."),

    // Token expired
    token_expired_title("This account setup page has expired"),
    token_expired_detail("For your security, this page can no longer be used. Go to Login and restart account setup using the latest message or email you received."),

    
    ;

    // Error Codes
    public static final String ERR_CODE_ACCOUNT_SETUP_ALREADY_COMPLETED = "ACCOUNT_SETUP_ALREADY_COMPLETED";
    public static final String ERR_CODE_ACCOUNT_SETUP_TOKEN_EXPIRED = "ACCOUNT_SETUP_TOKEN_EXPIRED";
    public static final String ERR_CODE_ACCOUNT_SETUP_PAGE_INACTIVE = "ACCOUNT_SETUP_PAGE_INACTIVE";
    public static final String ERR_CODE_ACCOUNT_SETUP_OUTDATED = "ACCOUNT_SETUP_OUTDATED";
    public static final String ERR_CODE_ACCOUNT_SETUP_RATE_LIMITED = "ACCOUNT_SETUP_RATE_LIMITED";
    public static final String ERR_CODE_ACCOUNT_SETUP_RESEND_COOLDOWN = "ACCOUNT_SETUP_RESEND_COOLDOWN";
    public static final String ERR_CODE_ACCOUNT_SETUP_OTP_SESSION_EXPIRED = "ACCOUNT_SETUP_OTP_SESSION_EXPIRED";
    public static final String ERR_CODE_ACCOUNT_SETUP_IDENTIFIER_EDIT_NOT_ALLOWED = "ACCOUNT_SETUP_IDENTIFIER_EDIT_NOT_ALLOWED";
    public static final String ERR_CODE_ACCOUNT_SETUP_IDENTIFIER_ALREADY_IN_USE = "ACCOUNT_SETUP_IDENTIFIER_ALREADY_IN_USE";
    public static final String ERR_CODE_ACCOUNT_SETUP_INVALID_VERIFICATION_IDENTIFIER = "ACCOUNT_SETUP_INVALID_VERIFICATION_IDENTIFIER";

    public static final String PREFIX = "onboarding.";

    @Getter
    private final String value;

    MAccountSetup(String value) {
        this.value = value;
    }

    @Override
    public String getKey() {
        return PREFIX + this.name();
    }
}
