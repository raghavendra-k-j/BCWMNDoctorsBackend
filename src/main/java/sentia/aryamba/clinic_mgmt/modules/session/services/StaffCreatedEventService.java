package sentia.aryamba.clinic_mgmt.modules.session.services;

import jakarta.validation.constraints.NotNull;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

@Service
@Validated
@Slf4j
public class StaffCreatedEventService {

    public void handle(@NotNull Long staffId) {
        log.debug("Handling staff created event for staffId: {}", staffId);
    }

}
