package sentia.aryamba.clinic_mgmt.exceptions.custom_exceptions;

import org.springframework.dao.DataIntegrityViolationException;

public class AppValidationException extends DataIntegrityViolationException {

  public AppValidationException(String message) {
    super(message);
  }

  @Override
  public String getMessage() {
    return super.getMessage();
  }
}
