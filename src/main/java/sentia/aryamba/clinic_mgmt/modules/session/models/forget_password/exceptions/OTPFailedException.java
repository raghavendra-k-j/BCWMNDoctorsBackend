package sentia.aryamba.clinic_mgmt.modules.session.models.forget_password.exceptions;

public class OTPFailedException extends ForgetPasswordException {

    public OTPFailedException() {
        super("OTP_FAILED", "OTP failed to send");
    }

}
