package sentia.aryamba.clinic_mgmt.modules.session.models;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class StaffAccessTokenDetails {
    private Long facilityId;
    private Long branchId;
    private Long staffId;
    private Long sessionId;
    private String sessionSecretKey;
}
