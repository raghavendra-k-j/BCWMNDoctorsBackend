package sentia.aryamba.clinic_mgmt.modules.accountsetup.models;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import sentia.aryamba.clinic_mgmt.modules.session.models.ConsentAcceptance;
import sentia.aryamba.clinic_mgmt.modules.session.models.PasswordChangeRequirement;

/**
 * Class to represent the account setuo
 * */

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class AccSetupStatus {
    private ConsentAcceptance consentAcceptance;
    private PasswordChangeRequirement passwordChangeRequirement;
    private Boolean doctorProfileCompleted;
}