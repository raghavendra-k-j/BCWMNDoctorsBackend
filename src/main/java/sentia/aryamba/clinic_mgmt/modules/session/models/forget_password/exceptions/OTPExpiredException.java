package sentia.aryamba.clinic_mgmt.modules.session.models.forget_password.exceptions;

public class OTPExpiredException extends ForgetPasswordException {

    public OTPExpiredException() {
        super("OTP_EXPIRED", "OTP is expired");
    }

}



