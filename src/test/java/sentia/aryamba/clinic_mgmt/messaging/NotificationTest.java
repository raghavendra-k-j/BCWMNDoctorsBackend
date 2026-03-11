package sentia.aryamba.clinic_mgmt.messaging;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;
import sentia.aryamba.clinic_mgmt.modules.authentication.notification.models.AccountCreatedPatientDto;
import sentia.aryamba.clinic_mgmt.modules.authentication.notification.models.AccountCreatedStaffDto;
import sentia.aryamba.clinic_mgmt.modules.authentication.notification.models.EmailVerificationDto;
import sentia.aryamba.clinic_mgmt.modules.commons.services.AppLinkService;
import sentia.aryamba.clinic_mgmt.modules.facilitymgmt.repos.FacilityRepo;
import sentia.aryamba.clinic_mgmt.modules.notification.config.MessageTemplateKeys;
import sentia.aryamba.clinic_mgmt.modules.notification.models.NotificationRecipient;
import sentia.aryamba.clinic_mgmt.modules.notification.services.NotificationDtoHelper;
import sentia.aryamba.clinic_mgmt.modules.notification.services.NotificationSender;

@SpringBootTest
@ActiveProfiles("test")
@TestPropertySource(locations = "file:properties/application.properties")
public class NotificationTest {

    public static final Long TESTING_FACILITY_ID = 1001L;

    @Autowired
    private FacilityRepo facilityRepo;

    @Autowired
    private NotificationSender notificationSender;

    @Autowired
    private NotificationDtoHelper notificationDtoHelper;

    @Autowired
    private AppLinkService appLinkService;

    @Test
    void sendAccountCreatedNotification() {
        NotificationRecipient recipient = new NotificationRecipient();
        recipient.setEmail("raghavendra.kj@bluecrimson.in");
        AccountCreatedPatientDto patientDto = new AccountCreatedPatientDto();
        patientDto.setBase(notificationDtoHelper.buildBaseDto(TESTING_FACILITY_ID));
        patientDto.setPatientId("WMN12345");
        patientDto.setPatientFullName("Sanjana Sharma");
        patientDto.setLoginLink(appLinkService.getTokenLoginUrl(TESTING_FACILITY_ID, "abcd-efgh-ijkl-mnop"));
        notificationDtoHelper.buildBaseDto(TESTING_FACILITY_ID);
        notificationSender.sendNotification(MessageTemplateKeys.ACCOUNT_CREATED_PATIENT, recipient, patientDto);
    }

    @Test
    void sendAccountCreatedStaffNotification() {
        NotificationRecipient recipient = new NotificationRecipient();
        recipient.setEmail("raghavendra.kj@bluecrimson.in");
        AccountCreatedStaffDto staffDto = new AccountCreatedStaffDto();
        staffDto.setBase(notificationDtoHelper.buildBaseDto(TESTING_FACILITY_ID));
        staffDto.setStaffFullName("Dr. Rahul Sharma");
        staffDto.setLoginLink(appLinkService.getTokenLoginUrl(TESTING_FACILITY_ID, "stuv-wxyz-abcd-efgh"));
        notificationSender.sendNotification(MessageTemplateKeys.ACCOUNT_CREATED_STAFF, recipient, staffDto);
    }

    @Test
    void sendEmailVerificationNotification() {
        NotificationRecipient recipient = new NotificationRecipient();
        recipient.setEmail("raghavendra.kj@bluecrimson.in");
        EmailVerificationDto dto = new EmailVerificationDto();
        dto.setBase(notificationDtoHelper.buildBaseDto(TESTING_FACILITY_ID));
        dto.setFullName("John Doe");
        dto.setVerificationCode("847291");
        dto.setExpiresInMinutes(15);
        notificationSender.sendNotification(MessageTemplateKeys.ACCOUNT_SETUP_EMAIL_VERIFICATION, recipient, dto);
    }

}
