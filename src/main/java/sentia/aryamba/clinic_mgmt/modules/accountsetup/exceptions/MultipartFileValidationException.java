package sentia.aryamba.clinic_mgmt.modules.accountsetup.exceptions;

import lombok.Getter;

import java.util.Set;

/**
 * Exception thrown when file validation fails during doctor profile setup.
 * Includes detailed validation data for API response consumers.
 */
@Getter
public class MultipartFileValidationException extends DoctorProfileSetupException {

    private final Long expectedFileSize;
    private final Long providedFileSize;
    private final Set<String> expectedFileExtensions;
    private final String providedFileExtension;

    public MultipartFileValidationException(String message) {
        super(message);
        this.expectedFileSize = null;
        this.providedFileSize = null;
        this.expectedFileExtensions = null;
        this.providedFileExtension = null;
    }

    public MultipartFileValidationException(
            String message,
            Long expectedFileSize,
            Long providedFileSize,
            Set<String> expectedFileExtensions,
            String providedFileExtension
    ) {
        super(message);
        this.expectedFileSize = expectedFileSize;
        this.providedFileSize = providedFileSize;
        this.expectedFileExtensions = expectedFileExtensions;
        this.providedFileExtension = providedFileExtension;
    }
}