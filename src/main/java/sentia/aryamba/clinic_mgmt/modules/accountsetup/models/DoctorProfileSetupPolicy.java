package sentia.aryamba.clinic_mgmt.modules.accountsetup.models;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class DoctorProfileSetupPolicy {

    /**
     * Weather doctor profile setup is enabled or not
     * If not enabled, users won't be prompted for doctor profile setup during account setup
     */
    private Boolean enabled;

    /***
     * Weather doctor profile setup is required or not
     * If required, users must complete their doctor profile to complete account setup
     * If not required, users can skip doctor profile setup during account setup
     * */
    private Boolean required;
}
