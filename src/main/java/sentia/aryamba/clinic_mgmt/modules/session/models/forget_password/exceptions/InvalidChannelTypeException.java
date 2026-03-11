package sentia.aryamba.clinic_mgmt.modules.session.models.forget_password.exceptions;

public class InvalidChannelTypeException extends ForgetPasswordException {

    public InvalidChannelTypeException() {
        super("INVALID_CHANNEL_TYPE", "Channel Type is invalid, Try different channel");
    }

}
