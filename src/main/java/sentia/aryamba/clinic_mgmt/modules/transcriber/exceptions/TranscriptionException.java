package sentia.aryamba.clinic_mgmt.modules.transcriber.exceptions;

import lombok.Getter;

/**
 * Exception thrown when audio transcription fails.
 * Contains an error code and descriptive message for the failure.
 */
@Getter
public class TranscriptionException extends RuntimeException {

    // Error code constants
    public static final String AUDIO_FILE_REQUIRED = "AUDIO_FILE_REQUIRED";
    public static final String USER_PROMPT_REQUIRED = "USER_PROMPT_REQUIRED";
    public static final String UNSUPPORTED_AUDIO_FORMAT = "UNSUPPORTED_AUDIO_FORMAT";
    public static final String AUDIO_FILE_READ_ERROR = "AUDIO_FILE_READ_ERROR";
    public static final String API_CALL_FAILED = "API_CALL_FAILED";
    public static final String API_RESPONSE_PARSE_ERROR = "API_RESPONSE_PARSE_ERROR";
    public static final String UNEXPECTED_ERROR = "UNEXPECTED_ERROR";

    private final String errorCode;

    /**
     * Creates a new TranscriptionException with the specified error code and message.
     *
     * @param errorCode The error code for the transcription failure
     * @param message   Message providing details about the failure
     */
    public TranscriptionException(String errorCode, String message) {
        super(message);
        this.errorCode = errorCode;
    }

    /**
     * Creates a new TranscriptionException with the specified error code, message, and cause.
     *
     * @param errorCode The error code for the transcription failure
     * @param message   Message providing details about the failure
     * @param cause     The underlying cause of the exception
     */
    public TranscriptionException(String errorCode, String message, Throwable cause) {
        super(message, cause);
        this.errorCode = errorCode;
    }
}
