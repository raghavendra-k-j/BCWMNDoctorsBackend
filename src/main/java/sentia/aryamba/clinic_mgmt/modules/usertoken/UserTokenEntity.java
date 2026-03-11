package sentia.aryamba.clinic_mgmt.modules.usertoken;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import sentia.aryamba.clinic_mgmt.constants.EntityConst;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.UserType;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.UserTypeConverter;

import java.time.LocalDateTime;

/**
 * Entity for storing login tokens for Staff and Patients.
 * Code Review: COMPLETED
 */
@Entity
@Table(name = UserTokenConst.TBL_USER_TOKEN)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class UserTokenEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = UserTokenConst.COL_USER_TOKEN_ID)
    private Long userTokenId;

    @Column(name = UserTokenConst.COL_USER_TYPE, nullable = false)
    @Convert(converter = UserTypeConverter.class)
    private UserType userType;

    @Column(name = UserTokenConst.COL_STAFF_ID)
    private Long staffId;

    @Column(name = UserTokenConst.COL_PATIENT_ID)
    private String patientId;

    @Column(name = UserTokenConst.COL_FACILITY_ID)
    private Long facilityId;

    @Column(name = UserTokenConst.COL_TOKEN)
    private String token;

    @Column(name = UserTokenConst.COL_EXPIRES_AT)
    private LocalDateTime expiresAt;

    @Column(name = UserTokenConst.COL_IS_ACTIVE)
    private Boolean isActive;

    @Column(name = UserTokenConst.COL_SHOULD_EXPIRE_AFTER_USE)
    private Boolean shouldExpireAfterUse;

    @Column(name = EntityConst.COL_CREATED_AT)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        if (isActive == null) isActive = Boolean.TRUE;
        if (shouldExpireAfterUse == null) shouldExpireAfterUse = Boolean.TRUE;
        if (createdAt == null) createdAt = LocalDateTime.now();
    }

    public boolean isStaffToken() {
        return UserType.STAFF.equals(userType);
    }

    public boolean isPatientToken() {
        return UserType.PATIENT.equals(userType);
    }

    public boolean isExpired() {
        return expiresAt != null && LocalDateTime.now().isAfter(expiresAt);
    }

    public boolean isValid() {
        return Boolean.TRUE.equals(isActive) && !isExpired();
    }
}