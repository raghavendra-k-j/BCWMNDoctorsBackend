package sentia.aryamba.clinic_mgmt.modules.messaging.sms;

import lombok.extern.slf4j.Slf4j;

import org.springframework.stereotype.Service;



/**
 * Mock implementation of SmsSender that just logs the message.
 */
@Slf4j
@Service("mockSmsSender")
public class MockSmsSender implements SmsSender {

    //#region Implementation

    /**
     * Mock implementation that logs the SMS.
     */
    @Override
    public SmsSenderRes sendSms(SmsSenderReq request) {
        log.debug("============== MOCK SMS SENDER ==============");
        
        // Log basic details
        log.debug("To: {}", request.getTo());
        log.debug("Message: {}", request.getMessage());
        
        log.debug("=============================================");
        
        return SmsSenderRes.success();
    }

    /**
     * Send an SMS with facility context (Mock).
     */
    @Override
    public SmsSenderRes sendSms(Long facilityId, SmsSenderReq request) {
        log.debug("============== MOCK SMS SENDER (Facility: {}) ==============", facilityId);
        log.debug("To: {}", request.getTo());
        log.debug("Message: {}", request.getMessage());
        log.debug("=============================================================");
        return SmsSenderRes.success();
    }

    //#endregion
}

