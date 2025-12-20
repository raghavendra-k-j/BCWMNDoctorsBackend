package sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import sentia.aryamba.clinic_mgmt.constants.EntityConst;
import sentia.aryamba.clinic_mgmt.modules.audit.AuditTrackable;
import sentia.aryamba.clinic_mgmt.modules.audit.AuditUtils;
import sentia.aryamba.clinic_mgmt.modules.audit.AuditValue;
import sentia.aryamba.clinic_mgmt.modules.commons.entities.Gender;
import sentia.aryamba.clinic_mgmt.modules.commons.entities.GenderConverter;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.constants.StaffConst;

import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = StaffConst.TBL_STAFF)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class StaffEntity implements AuditTrackable<StaffEntity>, Cloneable, UserEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = StaffConst.COL_STAFF_ID)
    private Long staffId;

    @Column(name = StaffConst.COL_FACILITY_ID)
    private Long facilityId;

    @Column(name = StaffConst.COL_BRANCH_ID)
    private Long branchId;

    @Column(name = StaffConst.COL_USERNAME, length = EntityConst.USERNAME_MAX_LEN)
    private String username;

    @Column(name = StaffConst.COL_FIRST_NAME, length = EntityConst.PERSON_NAME_PART_MAX_LEN)
    private String firstName;

    @Column(name = StaffConst.COL_LAST_NAME, length = EntityConst.PERSON_NAME_PART_MAX_LEN)
    private String lastName;

    @Column(name = StaffConst.COL_EMAIL, length = EntityConst.EMAIL_MAX_LEN)
    private String email;

    @Column(name = StaffConst.COL_PHONE, length = EntityConst.PHONE_MAX_LEN)
    private String phone;

    @Column(name = StaffConst.COL_GENDER)
    @Convert(converter = GenderConverter.class)
    private Gender gender;

    @Column(name = StaffConst.COL_PASSWORD_HASH, length = EntityConst.PASSWORD_HASH_MAX_LEN)
    private String passwordHash;

    @Column(name = StaffConst.COL_PROFILE_PICTURE_URL, length = EntityConst.FILE_URL_MAX_LEN)
    private String profilePictureUrl;

    @Column(name = StaffConst.COL_SHOW_PROFILE_PICTURE)
    private Boolean showProfilePicture;

    @Column(name = StaffConst.COL_ROLE_ID)
    private Long roleId;

    @Column(name = StaffConst.COL_INIT_PASSWORD_CHANGED)
    private Boolean isInitPasswordChanged;

    @Column(name = StaffConst.COL_EMAIL_VERIFIED)
    private Boolean isEmailVerified;

    @Column(name = StaffConst.COL_EMAIL_VERIFIED_AT)
    private LocalDateTime emailVerifiedAt;

    @Column(name = StaffConst.COL_PHONE_VERIFIED)
    private Boolean isPhoneVerified;

    @Column(name = StaffConst.COL_PHONE_VERIFIED_AT)
    private LocalDateTime phoneVerifiedAt;

    @Column(name = EntityConst.COL_TAC_ACCEPTED)
    private Boolean tacAccepted;

    @Column(name = EntityConst.COL_TAC_ACCEPTED_AT)
    private LocalDateTime tacAcceptedAt;

    @Column(name = EntityConst.COL_IS_ACTIVE)
    private Boolean isActive;

    @Column(name = EntityConst.COL_INACTIVATED_AT)
    private LocalDateTime inactivatedAt;

    @Column(name = EntityConst.COL_INACTIVATED_REASON, length = EntityConst.INACTIVE_REASON_MAX_LEN)
    private String inactivatedReason;

    @Column(name = EntityConst.COL_CREATED_BY)
    private Long createdBy;

    @Column(name = EntityConst.COL_CREATED_AT)
    private LocalDateTime createdAt;

    @Column(name = EntityConst.COL_UPDATED_BY)
    private Long updatedBy;

    @Column(name = EntityConst.COL_UPDATED_AT)
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        if (isActive == null) isActive = Boolean.TRUE;
        if (tacAccepted == null) tacAccepted = Boolean.FALSE;
        if (createdAt == null) createdAt = LocalDateTime.now();
        if (updatedAt == null) updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    @Override
    @JsonIgnore
    public List<AuditValue> getAuditData(StaffEntity oldEntity) {
        return AuditUtils.compareEntities(oldEntity, this);
    }

    @Override
    @JsonIgnore
    public List<AuditValue> getDeleteAuditData() {
        return AuditUtils.getDeleteAuditData(this);
    }

    @Override
    public String getAuditRecordId() {
        return staffId.toString();
    }

    @Override
    public String getTableName() {
        return StaffConst.TBL_STAFF;
    }

    @Override
    public StaffEntity clone() {
        try {
            return (StaffEntity) super.clone();
        } catch (CloneNotSupportedException e) {
            throw new AssertionError("Clone not supported", e);
        }
    }

    public String getFullName() {
        return String.format("%s %s", firstName != null ? firstName : "", lastName != null ? lastName : "").trim();
    }
}