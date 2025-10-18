package sentia.aryamba.clinic_mgmt.exceptions.custom_exceptions;

public class TokenNotFoundException extends AppException {
    @Override
    public String getMessage() {
        return "Token is mandatory in the Request";
    }
}
