package sentia.aryamba.clinic_mgmt.modules.accountsetup.models;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class StaffOnboardingStatus extends UserOnboardingStatus {

    // Doctor profile (null if not doctor)
    private Boolean doctorProfileSetupEnabled;
    private Boolean doctorProfileSetupRequired;
    private Boolean doctorProfileSetupComplete;
}
