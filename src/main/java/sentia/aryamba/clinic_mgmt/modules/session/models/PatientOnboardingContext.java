package sentia.aryamba.clinic_mgmt.modules.session.models;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class PatientOnboardingContext {
    private Long patientId;
    private Boolean isInitPasswordSet;
    private Boolean isTACAccepted;
    private Boolean isPhoneVerified;
    private Boolean isEmailVerified;
    private Boolean isEmailVerificationRequired;
    private Boolean isPhoneVerificationRequired;
}
