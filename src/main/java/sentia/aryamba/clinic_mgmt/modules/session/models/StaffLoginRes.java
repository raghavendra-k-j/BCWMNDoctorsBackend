package sentia.aryamba.clinic_mgmt.modules.session.models;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import sentia.aryamba.clinic_mgmt.modules.authentication.models.StaffSessionUser;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class StaffLoginRes {
    private StaffSessionUser user;
    private AuthToken authToken;
}