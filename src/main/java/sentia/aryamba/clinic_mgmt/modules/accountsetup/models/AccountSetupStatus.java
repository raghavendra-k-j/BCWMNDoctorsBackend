package sentia.aryamba.clinic_mgmt.modules.accountsetup.models;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import sentia.aryamba.clinic_mgmt.modules.session.models.ConsentAcceptance;
import sentia.aryamba.clinic_mgmt.modules.session.models.PasswordChangeRequirement;

/**
 * DTO representing the current state of account setup progress for a user
 */
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class AccountSetupStatus {

    private ConsentAcceptance consentAcceptance;
    private PasswordChangeRequirement passwordChangeRequirement;


    private PhoneVerificationState phoneVerification;
    private EmailVerificationState emailVerification;
    private DoctorProfileSetupState doctorProfileSetup;

    /// Computed overall account setup completion status
    private Boolean accountSetupCompleted;
}