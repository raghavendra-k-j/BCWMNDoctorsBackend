package sentia.aryamba.clinic_mgmt.modules.session.models;

/**
 * Represents the details extracted from a decoded access token.
 * Contains user identification and session context information.
 */

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.UserType;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class AccessTokenDetails {
    private UserType userType;
    private Long facilityId;
    private Long userId;
    private Long sessionId;
    private String sessionSecretKey;
    private Long staffRole;

    public AccessTokenDetails(
            UserType userType,
            Long facilityId,
            Long userId,
            Long sessionId
    ) {
        this.userType = userType;
        this.facilityId = facilityId;
        this.userId = userId;
        this.sessionId = sessionId;
    }

    // Helper methods
    public boolean isStaff() {
        return UserType.STAFF.equals(userType);
    }

    public boolean isPatient() {
        return UserType.PATIENT.equals(userType);
    }

    public boolean isSuperAdmin() {
        return UserType.STAFF.equals(userType) && staffRole == 4 ;
    }


    public Long getStaffId() {
        return isStaff() ? userId : null;
    }

    public Long getPatientId() {
        return isPatient() ? userId : null;
    }
}
