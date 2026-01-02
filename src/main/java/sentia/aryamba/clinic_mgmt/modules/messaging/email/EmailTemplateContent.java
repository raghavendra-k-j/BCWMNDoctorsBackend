package sentia.aryamba.clinic_mgmt.modules.messaging.email;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public class EmailTemplateContent {
    private final String subject;
    private final String body;
}
