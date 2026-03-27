package sentia.aryamba.clinic_mgmt.i18n;

import lombok.Getter;

public enum MAccountSetup implements Msg {


    //#region Common Messages
    common_account_setup_unknow_error_title("Something went wrong"),
    common_account_setup_unknow_error_detail("We couldn't complete your account setup. Please try again later."),

    common_account_setup_user_not_found_title("Account not found"),
    common_account_setup_user_not_found_detail("No account found for the email or phone you entered. Please check and try again."),

    common_account_setup_already_completed_title("Setup already complete"),
    common_account_setup_already_completed_detail("Your account setup is already complete. Please log in to continue."),

    common_account_setup_account_not_found_title("Account not found"),
    common_account_setup_account_not_found_detail("No account associated with the provided token was found. Please verify your token or contact support."),

    common_account_setup_token_expired_title("Token expired"),
    common_account_setup_token_expired_detail("The account setup token has expired. Please request a new token to proceed with account setup."),
    
    common_account_setup_otp_session_expired_title("Session Expired"),
    common_account_setup_otp_session_expired_detail("Your verification session has expired. Please restart the verification process."),

    common_account_setup_otp_already_verified_title("Already Verified"),
    common_account_setup_otp_already_verified_detail("This contact method has already been verified."),

    common_account_setup_resend_cooldown_title("Please Wait"),
    common_account_setup_resend_cooldown_detail("Please wait a moment before requesting another code."),

    common_account_setup_step_mismatch_title("Invalid Step"),
    common_account_setup_step_mismatch_detail("The requested verification step does not match your current progress."),

    common_account_setup_incorrect_otp_title("Incorrect Code"),
    common_account_setup_incorrect_otp_detail("The code you entered is incorrect. %s"),

    common_account_setup_otp_code_expired_title("Code Expired"),
    common_account_setup_otp_code_expired_detail("Your verification code has expired. Please request a new code."),

    common_account_setup_retry_limit_exceeded_title("Too Many Attempts"),
    common_account_setup_retry_limit_exceeded_detail("You've exceeded the maximum number of attempts. Please start a new verification session."),

    common_account_setup_skip_not_allowed_title("Cannot Skip Verification"),
    common_account_setup_skip_not_allowed_detail("This verification step is required and cannot be skipped."),

    common_account_setup_verification_already_completed_title("Already Verified"),
    common_account_setup_verification_already_completed_detail("This verification step has already been completed."),

    common_account_setup_verification_already_skipped_title("Already Skipped"),
    common_account_setup_verification_already_skipped_detail("This verification step has already been skipped."),
    //#endregion

    //#region Doctor Profile
    common_account_setup_doctor_profile_error_title("Profile Setup Failed"),
    common_account_setup_file_validation_error_title("Invalid File"),
    //#endregion


    //#region Get Account Setup Data
    get_account_setup_data_failed_title("We couldn't retrieve your setup details"),
    //#endregion

    

    //#region Common Errors
    account_setup_token_access_forbidden_title("Access Denied"),
    account_setup_token_access_forbidden_detail("The link you followed is invalid, expired, or you do not have permission to access it."),

    account_setup_token_required_title("Link Required"),
    account_setup_token_required_detail("A valid setup link is required to access this page and continue your account setup."),
    //#endregion

    // Token not found
    account_setup_token_not_found_title("Token not found"),
    account_setup_token_not_found_detail("The provided account setup token could not be found. Please check the token and try again."),

    // Account not found
    account_not_found_title("Account not found"),
    account_not_found_detail("No account associated with the provided token was found. Please verify your token or contact support."),

    // Account Inactive
    account_inactive_title("Account inactive"),
    account_inactive_detail("The account associated with this token is inactive. Please contact support for assistance."),

    // Token expired
    token_expired_title("Token expired"),
    token_expired_detail("The account setup token has expired. Please request a new token to proceed with account setup."),

    
    ;

    // Error Codes
    public static final String ERR_CODE_ACCOUNT_SETUP_ALREADY_COMPLETED = "ACCOUNT_SETUP_ALREADY_COMPLETED";
    public static final String ERR_CODE_ACCOUNT_SETUP_TOKEN_EXPIRED = "ACCOUNT_SETUP_TOKEN_EXPIRED";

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
