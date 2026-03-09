package sentia.aryamba.clinic_mgmt.modules.session.models.forget_password.exceptions;

public class OTPDetailsNotFoundException extends ForgetPasswordException {

    public OTPDetailsNotFoundException() {
        super("OTP_DETAILS_NOT_FOUND", "OTP details is Not found");
    }

}

