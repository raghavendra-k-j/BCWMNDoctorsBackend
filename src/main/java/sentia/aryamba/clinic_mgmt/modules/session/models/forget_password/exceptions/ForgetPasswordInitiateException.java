package sentia.aryamba.clinic_mgmt.modules.session.models.forget_password.exceptions;

public class ForgetPasswordInitiateException extends ForgetPasswordException {

    public ForgetPasswordInitiateException() {
        super("FORGOT_PASSWORD_FAILED", "Failed to initiate Forget password");
    }

}


