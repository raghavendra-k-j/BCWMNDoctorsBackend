package sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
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
@Data
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
public class StaffEntity implements AuditTrackable<StaffEntity>, Cloneable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = StaffConst.COL_STAFF_ID, nullable = false)
    private Long staffId;

    @Column(name = StaffConst.COL_FACILITY_ID, nullable = false)
    private Long facilityId;

    @Column(name = StaffConst.COL_BRANCH_ID, nullable = false)
    private Long branchId;

    @Column(name = StaffConst.COL_STAFF_CODE, length = StaffConst.STAFF_CODE_MAX_LEN)
    private String staffCode;

    @Column(name = StaffConst.COL_USERNAME, nullable = false, length = EntityConst.USERNAME_MAX_LEN)
    private String username;

    @Column(name = StaffConst.COL_FIRST_NAME, nullable = false, length = EntityConst.PERSON_NAME_PART_MAX_LEN)
    private String firstName;

    @Column(name = StaffConst.COL_LAST_NAME, length = EntityConst.PERSON_NAME_PART_MAX_LEN)
    private String lastName;

    @Column(name = StaffConst.COL_EMAIL, nullable = false, length = EntityConst.EMAIL_MAX_LEN)
    private String email;

    @Column(name = StaffConst.COL_PHONE, length = EntityConst.PHONE_MAX_LEN)
    private String phone;

    @Column(name = StaffConst.COL_GENDER, nullable = false)
    @Convert(converter = GenderConverter.class)
    private Gender gender;

    @JsonIgnore
    @Column(name = StaffConst.COL_PASSWORD_HASH, nullable = false, length = EntityConst.PASSWORD_HASH_MAX_LEN)
    private String passwordHash;

    @Column(name = StaffConst.COL_PROFILE_PICTURE_URL, length = EntityConst.FILE_URL_MAX_LEN)
    private String profilePictureUrl;

    @Column(name = StaffConst.COL_SHOW_PROFILE_PICTURE)
    private Boolean showProfilePicture;

    @Column(name = StaffConst.COL_ROLE_ID, nullable = false)
    private Long roleId;

    @JsonIgnore
    @Column(name = EntityConst.COL_TAC_ACCEPTED)
    private Boolean tacAccept;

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
        if (tacAccept == null) tacAccept = Boolean.FALSE;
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
    @JsonIgnore
    public String getAuditRecordId() {
        return staffId != null ? staffId.toString() : null;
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
}