package sentia.aryamba.clinic_mgmt.modules.messaging.sms;

/**
 * Interface for SMS sending functionality.
 */
public interface SmsSender {

    /**
     * Send an SMS based on the provided request.
     *
     * @param request the SMS request containing recipient number and message
     * @return SmsSenderRes indicating success or failure
     */
    SmsSenderRes sendSms(SmsSenderReq request);
}
