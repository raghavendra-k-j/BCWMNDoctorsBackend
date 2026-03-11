package sentia.aryamba.clinic_mgmt.modules.session.models.forget_password.exceptions;

public class OTPNotVerifiedException extends ForgetPasswordException {

    public OTPNotVerifiedException() {
        super("OTP_NOT_VERIFIED", "OTP is not verified yet");
    }

}



