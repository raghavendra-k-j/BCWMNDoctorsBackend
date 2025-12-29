package sentia.aryamba.clinic_mgmt.i18n;

import lombok.Getter;

public enum MAccountSetup implements Msg {


    //#region Get Account Setup Status
    get_account_setup_status_failed_title("We couldn't retrieve your account setup status"),
    //#endregion

    //#region Accept Consent
    accept_consent_failed_title("We couldn't process your consent"),
    accept_consent_document_not_found_detail("The consent document could not be found. Please contact support for assistance."),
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
