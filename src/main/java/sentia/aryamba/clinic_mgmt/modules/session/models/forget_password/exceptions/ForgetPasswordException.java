package sentia.aryamba.clinic_mgmt.modules.session.models.forget_password.exceptions;

import lombok.Getter;

@Getter
public abstract class ForgetPasswordException extends RuntimeException {

    private final String error;

    public ForgetPasswordException(String error, String message) {
        super(message);
        this.error = error;
    }

}

