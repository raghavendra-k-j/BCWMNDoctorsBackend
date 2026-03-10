package sentia.aryamba.clinic_mgmt.modules.session.models.forget_password.exceptions;

public class OTPAttemptExceedException extends ForgetPasswordException {

    public OTPAttemptExceedException() {
        super("OTP_MAX_ATTEMPT", "OTP Resend have reached Max Retry");
    }

}
