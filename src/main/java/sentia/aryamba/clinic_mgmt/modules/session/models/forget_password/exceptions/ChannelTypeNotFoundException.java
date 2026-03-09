package sentia.aryamba.clinic_mgmt.modules.session.models.forget_password.exceptions;

public class ChannelTypeNotFoundException extends ForgetPasswordException {

    public ChannelTypeNotFoundException() {
        super("CHANNEL_TYPE_NOT_FOUND", "Channel Type is not found the otpSessionId");
    }

}
