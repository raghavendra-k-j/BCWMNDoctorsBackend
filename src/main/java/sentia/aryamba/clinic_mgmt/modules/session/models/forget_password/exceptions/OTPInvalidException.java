package sentia.aryamba.clinic_mgmt.modules.session.models.forget_password.exceptions;

public class OTPInvalidException extends ForgetPasswordException {

    public OTPInvalidException() {
        super("OTP_INVALID", "OTP is invalid");
    }

}

