package sentia.aryamba.clinic_mgmt.modules.accountsetup.models;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import sentia.aryamba.clinic_mgmt.modules.identityverification.models.ContactVerificationStatus;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.UserType;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public abstract class UserOnboardingStatus {
    private UserType userType;
    private ContactVerificationStatus contactVerificationStatus;
    private Boolean onboardingCompleted;
}