package sentia.aryamba.clinic_mgmt.modules.session.models;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.UserType;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class StaffOnboardingContext {
    private Long staffId;
    private UserType userType = UserType.STAFF;
    private AccountSetupData accountSetupData;
    private Boolean isProfessionInfoRequired;
    private Boolean isRegistrationCertificateRequired;
    private Boolean isDigitalSignatureRequired;
}