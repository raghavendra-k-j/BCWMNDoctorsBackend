package sentia.aryamba.clinic_mgmt.modules.session.models;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import sentia.aryamba.clinic_mgmt.modules.authentication.models.PatientSessionUser;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class PatientLoginRes {
    private PatientSessionUser user;
    private AuthToken authToken;
}
