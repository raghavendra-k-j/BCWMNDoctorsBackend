package sentia.aryamba.clinic_mgmt.modules.messaging.email;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Response object for email sending operation.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EmailSenderRes {

    /**
     * Indicates whether the email was sent successfully.
     */
    private boolean success;

    /**
     * Optional message providing additional details about the result.
     */
    private String message;

    /**
     * Creates a successful response.
     *
     * @return EmailSenderRes with success = true
     */
    public static EmailSenderRes success() {
        return EmailSenderRes.builder()
                .success(true)
                .message("Email sent successfully")
                .build();
    }

    /**
     * Creates a successful response with a custom message.
     *
     * @param message custom success message
     * @return EmailSenderRes with success = true
     */
    public static EmailSenderRes success(String message) {
        return EmailSenderRes.builder()
                .success(true)
                .message(message)
                .build();
    }

    /**
     * Creates a failure response.
     *
     * @param message error message describing the failure
     * @return EmailSenderRes with success = false
     */
    public static EmailSenderRes failure(String message) {
        return EmailSenderRes.builder()
                .success(false)
                .message(message)
                .build();
    }
}
