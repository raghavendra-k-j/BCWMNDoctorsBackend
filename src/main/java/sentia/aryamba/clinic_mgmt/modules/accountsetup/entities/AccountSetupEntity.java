package sentia.aryamba.clinic_mgmt.modules.accountsetup.entities;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import sentia.aryamba.clinic_mgmt.constants.EntityConst;
import sentia.aryamba.clinic_mgmt.modules.accountsetup.constants.AccountSetupConst;
import sentia.aryamba.clinic_mgmt.modules.accountsetup.converters.VerificationModeConverter;
import sentia.aryamba.clinic_mgmt.modules.accountsetup.models.VerificationMode;
import sentia.aryamba.clinic_mgmt.modules.audit.AuditTrackable;
import sentia.aryamba.clinic_mgmt.modules.audit.AuditUtils;
import sentia.aryamba.clinic_mgmt.modules.audit.AuditValue;
import sentia.aryamba.clinic_mgmt.modules.commons.conveters.MapStringObjectJsonConverter;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.UserType;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.UserTypeConverter;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * Tracks the temporary state of an in-progress account-setup flow.
 * The entity exists only until setup is completed or expires, after which the
 * final values are copied onto the real user record.
 */
@Entity
@Table(name = AccountSetupConst.TBL_ACCOUNT_SETUP)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class AccountSetupEntity implements AuditTrackable<AccountSetupEntity>, Cloneable {

    /** Public identifier used by the frontend to continue an account-setup flow. */
    @Id
    @Column(name = AccountSetupConst.COL_ACCOUNT_SETUP_ID, length = EntityConst.UID_LEN)
    private String accountSetupId;

    /** Facility that owns both the setup flow and the underlying user. */
    @Column(name = AccountSetupConst.COL_FACILITY_ID, nullable = false)
    private Long facilityId;

    /** Distinguishes staff and patient setup rules. */
    @Column(name = AccountSetupConst.COL_USER_TYPE, nullable = false)
    @Convert(converter = UserTypeConverter.class)
    private UserType userType;

    /** Stores the real user id as a string for both staff and patient flows. */
    @Column(name = AccountSetupConst.COL_USER_ID, length = EntityConst.USER_ID_MAX_LEN, nullable = false)
    private String userId;

    /** Email currently being verified or carried forward into completion. */
    @Column(name = AccountSetupConst.COL_EMAIL, length = EntityConst.EMAIL_MAX_LEN)
    private String email;

    /** Phone currently being verified or carried forward into completion. */
    @Column(name = AccountSetupConst.COL_PHONE, length = EntityConst.PHONE_MAX_LEN)
    private String phone;

    /** Contact mode that must be verified first before other setup steps continue. */
    @Column(name = AccountSetupConst.COL_PRIMARY_VERIFICATION_MODE, nullable = false)
    @Convert(converter = VerificationModeConverter.class)
    private VerificationMode primaryVerificationMode;

    /** Timestamp set after email verification succeeds. */
    @Column(name = AccountSetupConst.COL_EMAIL_VERIFIED_AT)
    private LocalDateTime emailVerifiedAt;

    /** Timestamp set when the email step is skipped because it is optional. */
    @Column(name = AccountSetupConst.COL_EMAIL_VERIFICATION_SKIPPED_AT)
    private LocalDateTime emailVerificationSkippedAt;

    /** Active OTP session for email verification, if one is currently open. */
    @Column(name = AccountSetupConst.COL_CURRENT_EMAIL_VERIFICATION_SESSION_ID, length = EntityConst.UID_LEN)
    private String currentEmailVerificationSessionId;

    /** Timestamp set after phone verification succeeds. */
    @Column(name = AccountSetupConst.COL_PHONE_VERIFIED_AT)
    private LocalDateTime phoneVerifiedAt;

    /** Timestamp set when the phone step is skipped because it is optional. */
    @Column(name = AccountSetupConst.COL_PHONE_VERIFICATION_SKIPPED_AT)
    private LocalDateTime phoneVerificationSkippedAt;

    /** Active OTP session for phone verification, if one is currently open. */
    @Column(name = AccountSetupConst.COL_CURRENT_PHONE_VERIFICATION_SESSION_ID, length = EntityConst.UID_LEN)
    private String currentPhoneVerificationSessionId;

    /** Marks the point where the user chose a password and accepted the legal step. */
    @Column(name = AccountSetupConst.COL_PASSWORD_SETUP_COMPLETED_AT)
    private LocalDateTime passwordSetupCompletedAt;

    /** Marks the point where a doctor finished the profile sub-flow, when applicable. */
    @Column(name = AccountSetupConst.COL_DOCTOR_PROFILE_SETUP_COMPLETED_AT)
    private LocalDateTime doctorProfileSetupCompletedAt;

    /** Hard expiry after which the setup flow must be restarted. */
    @Column(name = AccountSetupConst.COL_EXPIRES_AT, nullable = false)
    private LocalDateTime expiresAt;

    /** Request IP captured when the setup flow was created. */
    @Column(name = AccountSetupConst.COL_IP_ADDRESS, length = EntityConst.IP_ADDRESS_MAX_LEN, nullable = false)
    private String ipAddress;

    /** User-agent captured when the setup flow was created. */
    @Column(name = AccountSetupConst.COL_USER_AGENT, length = EntityConst.USER_AGENT_MAX_LEN, nullable = false)
    private String userAgent;

    /** Soft-delete flag used to retire the setup flow after completion. */
    @Column(name = AccountSetupConst.COL_IS_ACTIVE, nullable = false)
    private Boolean isActive;

    /** Temporary password hash kept here until the final completion handoff. */
    @Column(name = AccountSetupConst.COL_TEMP_PASSWORD_HASH)
    private String tempPasswordHash;

    /** Temporary doctor-profile payload kept here until the final completion handoff. */
    @Lob
    @Convert(converter = MapStringObjectJsonConverter.class)
    @Column(name = AccountSetupConst.COL_TEMP_DOCTOR_PROFILE_DATA)
    private Map<String, Object> tempDoctorProfileData;

    /** Standard creation timestamp for auditing. */
    @Column(name = EntityConst.COL_CREATED_AT, nullable = false)
    private LocalDateTime createdAt;

    /** Standard update timestamp for auditing. */
    @Column(name = EntityConst.COL_UPDATED_AT, nullable = false)
    private LocalDateTime updatedAt;

    /** Initializes audit timestamps and default activation state on first persist. */
    @PrePersist
    protected void onCreate() {
        if (createdAt == null) createdAt = LocalDateTime.now();
        if (updatedAt == null) updatedAt = LocalDateTime.now();
        if (isActive == null) isActive = true;
    }

    /** Refreshes the update timestamp whenever the entity changes. */
    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    @Override
    @JsonIgnore
    public List<AuditValue> getAuditData(AccountSetupEntity oldEntity) {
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
        return accountSetupId;
    }

    @Override
    @JsonIgnore
    public String getTableName() {
        return AccountSetupConst.TBL_ACCOUNT_SETUP;
    }

    @Override
    public AccountSetupEntity clone() {
        try {
            return (AccountSetupEntity) super.clone();
        } catch (CloneNotSupportedException e) {
            throw new AssertionError("Clone not supported", e);
        }
    }

    /**
     * Returns whether this setup flow can no longer be used because it was deactivated
     * or because the configured expiry time has already passed.
     */
    public boolean isNotActiveOrExpiredNow() {
        return Boolean.FALSE.equals(isActive) || (expiresAt != null && expiresAt.isBefore(LocalDateTime.now()));
    }
}
