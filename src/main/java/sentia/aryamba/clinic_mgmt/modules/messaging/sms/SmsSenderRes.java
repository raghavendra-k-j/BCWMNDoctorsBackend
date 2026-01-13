package sentia.aryamba.clinic_mgmt.modules.messaging.sms;

import lombok.Builder;
import lombok.Data;

/**
 * Response object for SMS sending result.
 */
@Data
@Builder
public class SmsSenderRes {

    private boolean success;

    /**
     * Creates a success response.
     */
    public static SmsSenderRes success() {
        return SmsSenderRes.builder()
                .success(true)
                .build();
    }

    /**
     * Creates a failure response.
     */
    public static SmsSenderRes failure() {
        return SmsSenderRes.builder()
                .success(false)
                .build();
    }
}
