package sentia.aryamba.clinic_mgmt.exceptions;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter

public class ErrorResponse {
    private LocalDateTime timestamp;
    private int status;
    private String error;
    private String message;
    private String path;
    private String errorCode; // Optional error code
    private Object details;   // Optional additional details (like validation errors)

    // Convenience constructors
    public ErrorResponse(LocalDateTime timestamp, int status, String error, String message, String path) {
        this.timestamp = timestamp;
        this.status = status;
        this.error = error;
        this.message = message;
        this.path = path;
    }

    public ErrorResponse(LocalDateTime timestamp, int status, String error, String message, String path, String errorCode) {
        this(timestamp, status, error, message, path);
        this.errorCode = errorCode;
    }

    public ErrorResponse(LocalDateTime timestamp, int status, String error, String message, String path, String errorCode, Object details) {
        this(timestamp, status, error, message, path, errorCode);
        this.details = details;
    }
}
