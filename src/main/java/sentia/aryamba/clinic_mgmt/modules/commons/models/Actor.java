package sentia.aryamba.clinic_mgmt.modules.commons.models;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.UserType;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class Actor {
    private String id;
    private UserType userType;
    private String name;
}