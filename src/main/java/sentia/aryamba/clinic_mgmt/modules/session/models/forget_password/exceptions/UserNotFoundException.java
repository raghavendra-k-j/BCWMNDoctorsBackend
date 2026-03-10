package sentia.aryamba.clinic_mgmt.modules.session.models.forget_password.exceptions;

public class UserNotFoundException extends ForgetPasswordException {

    public UserNotFoundException() {
        super("USER_NOT_FOUND", "User not found");
    }

}