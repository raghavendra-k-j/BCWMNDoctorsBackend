package sentia.aryamba.clinic_mgmt.modules.session.models.forget_password.exceptions;

public class UserTypeInvalidException extends ForgetPasswordException {

    public UserTypeInvalidException() {
        super("INVALID_USER_TYPE", "UserType is invalid");
    }

}

