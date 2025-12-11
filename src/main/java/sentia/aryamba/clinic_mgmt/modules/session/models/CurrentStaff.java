package sentia.aryamba.clinic_mgmt.modules.session.models;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class CurrentStaff extends CurrentActor {
    private Long facilityId;
    private Long branchId;
    private Long id;
    private String code;
    private String username;
    private String email;
    private String firstName;
    private String lastName;
    private String phone;
    private Long roleId;
}
