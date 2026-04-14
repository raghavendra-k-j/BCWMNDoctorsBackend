package sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import sentia.aryamba.clinic_mgmt.constants.EntityConst;
import sentia.aryamba.clinic_mgmt.core.utils.AppStrFormatter;
import sentia.aryamba.clinic_mgmt.modules.audit.AuditTrackable;
import sentia.aryamba.clinic_mgmt.modules.audit.AuditUtils;
import sentia.aryamba.clinic_mgmt.modules.audit.AuditValue;
import sentia.aryamba.clinic_mgmt.modules.commons.conveters.MapStringObjectJsonConverter;
import sentia.aryamba.clinic_mgmt.modules.commons.entities.Gender;
import sentia.aryamba.clinic_mgmt.modules.commons.entities.GenderConverter;
import sentia.aryamba.clinic_mgmt.modules.notifications.message_notification.message_builder.AbstractNotifiableData;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.constants.PatientConst;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.constants.StaffConst;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.UserType;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Entity
@Table(name = StaffConst.TBL_STAFF)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class StaffEntity extends AbstractNotifiableData implements AuditTrackable<StaffEntity>, Cloneable, UserEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = StaffConst.COL_STAFF_ID)
    private Long staffId;

    @Column(name = StaffConst.COL_FACILITY_ID)
    private Long facilityId;

    @Column(name = StaffConst.COL_BRANCH_ID)
    private Long branchId;

    //#region Basic Info
    @Column(name = StaffConst.COL_USERNAME)
    private String username;

    @Column(name = StaffConst.COL_SALUTATION)
    private String salutation;

    @Column(name = StaffConst.COL_FIRST_NAME)
    private String firstName;

    @Column(name = StaffConst.COL_LAST_NAME)
    private String lastName;

    @Column(name = StaffConst.COL_EMAIL)
    private String email;

    @Column(name = StaffConst.COL_PHONE)
    private String phone;

    @Column(name = StaffConst.COL_GENDER)
    @Convert(converter = GenderConverter.class)
    private Gender gender;
    //#endregion

    //#region Password and Security
    @Column(name = StaffConst.COL_PASSWORD_HASH)
    private String passwordHash;

    @Column(name = StaffConst.COL_INIT_PASSWORD_CHANGED)
    private Boolean initPasswordChanged;
    //#endregion

    //#region Profile Picture
    @Column(name = StaffConst.COL_PROFILE_PICTURE_URL)
    private String profilePictureUrl;

    @Column(name = StaffConst.COL_SHOW_PROFILE_PICTURE)
    private Boolean showProfilePicture;
    //#endregion

    @Column(name = StaffConst.COL_ROLE_ID)
    private Long roleId;

    //#region Contact
    @Column(name = StaffConst.COL_EMAIL_VERIFIED)
    private Boolean isEmailVerified;

    @Column(name = StaffConst.COL_EMAIL_VERIFIED_AT)
    private LocalDateTime emailVerifiedAt;

    @Column(name = StaffConst.COL_EMAIL_VERIFICATION_SKIPPED_AT)
    private LocalDateTime emailVerificationSkippedAt;

    @Column(name = StaffConst.COL_PHONE_VERIFIED)
    private Boolean isPhoneVerified;

    @Column(name = StaffConst.COL_PHONE_VERIFIED_AT)
    private LocalDateTime phoneVerifiedAt;

    @Column(name = StaffConst.COL_PHONE_VERIFICATION_SKIPPED_AT)
    private LocalDateTime phoneVerificationSkippedAt;
    //#endregion

    //#region Consent
    @Column(name = EntityConst.COL_CONSENT_ACCEPTED)
    private Boolean consentAccepted;

    @Column(name = EntityConst.COL_CONSENT_ACCEPTED_VERSION)
    private Integer consentAcceptedVersion;

    @Column(name = EntityConst.COL_CONSENT_ACCEPTED_AT)
    private LocalDateTime consentAcceptedAt;

    @Lob
    @Convert(converter = MapStringObjectJsonConverter.class)
    @Column(name = EntityConst.COL_CONSENT_ACCEPTED_META_DATA)
    private Map<String, Object> consentAcceptedMetaData;
    //#endregion

    //#region Computed Account Setup and Onboarding
    @Column(name = PatientConst.COL_ACCOUNT_SETUP_COMPLETED)
    private Boolean accountSetupCompleted;
    //#endregion

    //#region Status and Audit Fields
    @Column(name = EntityConst.COL_IS_ACTIVE)
    private Boolean isActive;

    @Column(name = EntityConst.COL_INACTIVATED_AT)
    private LocalDateTime inactivatedAt;

    @Column(name = EntityConst.COL_INACTIVATED_REASON)
    private String inactivatedReason;

    @Column(name = EntityConst.COL_CREATED_BY)
    private Long createdBy;

    @Column(name = EntityConst.COL_CREATED_AT)
    private LocalDateTime createdAt;

    @Column(name = EntityConst.COL_UPDATED_BY)
    private Long updatedBy;

    @Column(name = EntityConst.COL_UPDATED_AT)
    private LocalDateTime updatedAt;
    //#endregion

    //#region Audit and Defaults
    @PrePersist
    protected void onCreate() {
        if (initPasswordChanged == null) initPasswordChanged = Boolean.FALSE;
        if (accountSetupCompleted == null) accountSetupCompleted = Boolean.FALSE;
        if (isActive == null) isActive = Boolean.TRUE;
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
    //#endregion


    @Override
    public UserType getUserType() {
        return UserType.STAFF;
    }

    public String getFullName() {
        return AppStrFormatter.fullName(firstName, lastName, salutation);
    }

    public void resetEmailVerification() {
        isEmailVerified = Boolean.FALSE;
        emailVerifiedAt = null;
        emailVerificationSkippedAt = null;
    }

    public void resetPhoneVerification() {
        isPhoneVerified = Boolean.FALSE;
        phoneVerifiedAt = null;
        phoneVerificationSkippedAt = null;
    }

    @Override
    public String getUserId() {
        return getStaffIdString();
    }

    public String getStaffIdString() {
        return staffId.toString();
    }

    @Override
    public void setUpdatedBy(String updatedBy) {
        this.updatedBy = Long.parseLong(updatedBy);
    }
}
