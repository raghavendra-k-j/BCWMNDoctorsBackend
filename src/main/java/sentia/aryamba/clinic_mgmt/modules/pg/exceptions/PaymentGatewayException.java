package sentia.aryamba.clinic_mgmt.modules.pg.exceptions;

import lombok.Getter;
import lombok.Setter;
import sentia.aryamba.clinic_mgmt.core.exception.AppException;

@Getter
@Setter
public class PaymentGatewayException extends AppException {

    public PaymentGatewayException(String message) {
        super(message);
    }

    public PaymentGatewayException(String message, String title, String detail) {
        super(message, title, detail);
    }
}
