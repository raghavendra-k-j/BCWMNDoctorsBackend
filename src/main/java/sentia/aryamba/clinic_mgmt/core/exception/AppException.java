package sentia.aryamba.clinic_mgmt.core.exception;

import lombok.Getter;
import lombok.Setter;

import java.util.HashSet;

/**
 * Custom runtime exception following RFC 9457 Problem Details format.
 * <a href="https://www.rfc-editor.org/rfc/rfc9457.html">Learn More</a>
 * message: debug message
 * title: user-friendly title
 * detail: user-friendly detailed message
 * errorCode: application specific error code
 * severity: severity level of the error
 */
@Getter
@Setter
public class AppException extends RuntimeException {

    private String errorCode;
    private String title;
    private String detail;
    private Severity severity;
    private Object data;

    // Creates exception with message used as title.
    public AppException(String message) {
        super(message);
        this.title = message;
    }

    public AppException(String message, String title, String detail) {
        super(message);
        this.title = title;
        this.detail = detail;
    }

    public void setCause(Throwable cause) {
        super.initCause(cause);
    }


    private void ensureDataMapInitialized() {
        if (this.data == null) {
            this.data = new HashSet<>();
        } else if (!(this.data instanceof HashSet)) {
            throw new IllegalStateException("Data is not a HashSet");
        }
    }

    public AppException addDataItem(String key, Object value) {
        ensureDataMapInitialized();
        @SuppressWarnings("unchecked")
        HashSet<Object> dataMap = (HashSet<Object>) this.data;
        dataMap.add(value);
        return this;
    }

}
