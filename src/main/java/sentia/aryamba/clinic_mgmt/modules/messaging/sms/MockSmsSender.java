package sentia.aryamba.clinic_mgmt.modules.messaging.sms;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.UUID;

/**
 * Mock implementation of SmsSender that just logs the message.
 */
@Slf4j
@Service("mockSmsSender")
public class MockSmsSender implements SmsSender {

    @Override
    public SmsSenderRes sendSms(SmsSenderReq request) {
        log.debug("============== MOCK SMS SENDER ==============");
        log.debug("To: {}", request.getTo());
        log.debug("Message: {}", request.getMessage());
        if (request.getTemplateId() != null) {
            log.debug("TemplateId: {}", request.getTemplateId());
        }
        log.debug("=============================================");
        
        return SmsSenderRes.success("MOCK-" + UUID.randomUUID().toString());
    }
}
