package sentia.aryamba.clinic_mgmt.modules.session.models.forget_password.exceptions;

public class OTPSessionNotFoundException extends ForgetPasswordException {

    public OTPSessionNotFoundException() {
        super("OTP_SESSION_NOT_FOUND", "OTP session is Not found");
    }

}

