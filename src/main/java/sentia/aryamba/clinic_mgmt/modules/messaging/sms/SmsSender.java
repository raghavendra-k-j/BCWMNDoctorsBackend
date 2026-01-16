package sentia.aryamba.clinic_mgmt.modules.messaging.sms;

/**
 * Interface for SMS sending functionality.
 */
public interface SmsSender {

    /**
     * Send an SMS based on the provided request.
     */
    SmsSenderRes sendSms(SmsSenderReq request);

    /**
     * Send an SMS with facility context.
     */
    default SmsSenderRes sendSms(Long facilityId, SmsSenderReq request) {
        return sendSms(request);
    }
}
