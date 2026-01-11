package sentia.aryamba.clinic_mgmt.modules.messaging.sms;

import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Service;



/**
 * Mock implementation of SmsSender that just logs the message.
 */
@Slf4j
@Service("mockSmsSender")
@Primary
public class MockSmsSender implements SmsSender {

    //#region Implementation

    /**
     * Mock implementation that simply logs the SMS details to the console.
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

    //#endregion
}

