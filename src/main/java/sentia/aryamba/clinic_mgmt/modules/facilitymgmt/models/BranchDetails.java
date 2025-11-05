package sentia.aryamba.clinic_mgmt.modules.facilitymgmt.models;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class BranchDetails {
    private Long id;
    private Long facilityId;
    private String name;
}
