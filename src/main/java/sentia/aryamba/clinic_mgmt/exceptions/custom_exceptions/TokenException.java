package sentia.aryamba.clinic_mgmt.exceptions.custom_exceptions;

public class TokenException extends AppException {
    @Override
    public String getMessage() {
        return "Token is Invalid or Expired";
    }
}
