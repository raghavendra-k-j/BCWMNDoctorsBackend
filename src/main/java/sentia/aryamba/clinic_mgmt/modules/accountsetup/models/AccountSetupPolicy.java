package sentia.aryamba.clinic_mgmt.modules.accountsetup.models;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import sentia.aryamba.clinic_mgmt.modules.commons.models.ConsentDocument;

/**
 * DTO Representing the policy for account setup
 */
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class AccountSetupPolicy {

    private ConsentDocument consentDocument;
    private EmailVerificationPolicy emailVerification;
    private PhoneVerificationPolicy phoneVerification;

    ///  Only available for staff with doctor role
    private DoctorProfileSetupPolicy doctorProfileSetup;
}
