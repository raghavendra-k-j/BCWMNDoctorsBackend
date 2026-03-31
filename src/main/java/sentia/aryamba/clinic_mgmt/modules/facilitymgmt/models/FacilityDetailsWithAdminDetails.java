package sentia.aryamba.clinic_mgmt.modules.facilitymgmt.models;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class FacilityDetailsWithAdminDetails {

    FacilityDetails facilityDetails;
    private String email;
    private String phone;
//    private String passwordHash;
}
