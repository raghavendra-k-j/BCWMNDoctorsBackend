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
    private String message;
    private String msgId;

    public static SmsSenderRes success(String msgId) {
        return SmsSenderRes.builder()
                .success(true)
                .msgId(msgId)
                .message("SMS submitted successfully")
                .build();
    }

    public static SmsSenderRes failure(String message) {
        return SmsSenderRes.builder()
                .success(false)
                .message(message)
                .build();
    }
}
