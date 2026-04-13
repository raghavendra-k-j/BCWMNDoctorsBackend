package sentia.aryamba.clinic_mgmt.modules.transcriber.exceptions;

import lombok.Getter;
import sentia.aryamba.clinic_mgmt.core.exception.AppException;

/**
 * Exception thrown when audio transcription fails.
 * Extends AppException for consistent error handling across the application.
 * Contains an error code and descriptive message for the failure.
 */
@Getter
public class TranscriptionException extends AppException {

    // Error code constants
    public static final String AUDIO_FILE_REQUIRED = "AUDIO_FILE_REQUIRED";
    public static final String USER_PROMPT_REQUIRED = "USER_PROMPT_REQUIRED";
    public static final String UNSUPPORTED_AUDIO_FORMAT = "UNSUPPORTED_AUDIO_FORMAT";
    public static final String AUDIO_FILE_READ_ERROR = "AUDIO_FILE_READ_ERROR";
    public static final String API_CALL_FAILED = "API_CALL_FAILED";
    public static final String API_RESPONSE_PARSE_ERROR = "API_RESPONSE_PARSE_ERROR";
    public static final String API_RATE_LIMIT_EXCEEDED = "API_RATE_LIMIT_EXCEEDED";
    public static final String API_RESPONSE_JSON_PARSE_ERROR = "API_RESPONSE_JSON_PARSE_ERROR";
    public static final String API_KEY_INVALID = "API_KEY_INVALID";
    public static final String API_BAD_REQUEST = "API_BAD_REQUEST";
    public static final String API_PERMISSION_DENIED = "API_PERMISSION_DENIED";
    public static final String API_SERVICE_BUSY = "API_SERVICE_BUSY";
    public static final String API_SERVER_ERROR = "API_SERVER_ERROR";
    public static final String UNEXPECTED_ERROR = "UNEXPECTED_ERROR";

    /**
     * Creates a new TranscriptionException with the specified error code and message.
     *
     * @param errorCode The error code for the transcription failure
     * @param message   Message providing details about the failure (used as title)
     */
    public TranscriptionException(String errorCode, String message) {
        super(message);
        this.setErrorCode(errorCode);
    }

    /**
     * Creates a new TranscriptionException with the specified error code, message, and detail.
     *
     * @param errorCode The error code for the transcription failure
     * @param message   Message providing a brief summary (used as title)
     * @param detail    Detailed user-friendly message about the failure
     */
    public TranscriptionException(String errorCode, String message, String detail) {
        super(message, message, detail);
        this.setErrorCode(errorCode);
    }

    /**
     * Creates a new TranscriptionException with the specified error code, message, and cause.
     *
     * @param errorCode The error code for the transcription failure
     * @param message   Message providing details about the failure
     * @param cause     The underlying cause of the exception
     */
    public TranscriptionException(String errorCode, String message, Throwable cause) {
        super(message);
        this.setErrorCode(errorCode);
        this.setCause(cause);
    }
}
