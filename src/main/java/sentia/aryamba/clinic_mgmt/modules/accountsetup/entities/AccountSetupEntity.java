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

/* Entity for account setup process tracking */
@Entity
@Table(name = AccountSetupConst.TBL_ACCOUNT_SETUP)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class AccountSetupEntity implements AuditTrackable<AccountSetupEntity>, Cloneable {

    @Id
    @Column(name = AccountSetupConst.COL_ACCOUNT_SETUP_ID, length = EntityConst.UID_LEN)
    private String accountSetupId;

    @Column(name = AccountSetupConst.COL_FACILITY_ID, nullable = false)
    private Long facilityId;

    @Column(name = AccountSetupConst.COL_USER_TYPE, nullable = false)
    @Convert(converter = UserTypeConverter.class)
    private UserType userType;

    @Column(name = AccountSetupConst.COL_USER_ID, length = EntityConst.USER_ID_MAX_LEN, nullable = false)
    private String userId;

    @Column(name = AccountSetupConst.COL_EMAIL, length = EntityConst.EMAIL_MAX_LEN)
    private String email;

    @Column(name = AccountSetupConst.COL_PHONE, length = EntityConst.PHONE_MAX_LEN)
    private String phone;

    @Column(name = AccountSetupConst.COL_PRIMARY_VERIFICATION_MODE, nullable = false)
    @Convert(converter = VerificationModeConverter.class)
    private VerificationMode primaryVerificationMode;

    @Column(name = AccountSetupConst.COL_EMAIL_VERIFIED_AT)
    private LocalDateTime emailVerifiedAt;

    @Column(name = AccountSetupConst.COL_EMAIL_VERIFICATION_SKIPPED_AT)
    private LocalDateTime emailVerificationSkippedAt;

    @Column(name = AccountSetupConst.COL_CURRENT_EMAIL_VERIFICATION_SESSION_ID, length = EntityConst.UID_LEN)
    private String currentEmailVerificationSessionId;

    @Column(name = AccountSetupConst.COL_PHONE_VERIFIED_AT)
    private LocalDateTime phoneVerifiedAt;

    @Column(name = AccountSetupConst.COL_PHONE_VERIFICATION_SKIPPED_AT)
    private LocalDateTime phoneVerificationSkippedAt;

    @Column(name = AccountSetupConst.COL_CURRENT_PHONE_VERIFICATION_SESSION_ID, length = EntityConst.UID_LEN)
    private String currentPhoneVerificationSessionId;

    @Column(name = AccountSetupConst.COL_PASSWORD_SETUP_COMPLETED_AT)
    private LocalDateTime passwordSetupCompletedAt;

    @Column(name = AccountSetupConst.COL_DOCTOR_PROFILE_SETUP_COMPLETED_AT)
    private LocalDateTime doctorProfileSetupCompletedAt;

    @Column(name = AccountSetupConst.COL_EXPIRES_AT, nullable = false)
    private LocalDateTime expiresAt;

    @Column(name = AccountSetupConst.COL_IP_ADDRESS, length = EntityConst.IP_ADDRESS_MAX_LEN, nullable = false)
    private String ipAddress;

    @Column(name = AccountSetupConst.COL_USER_AGENT, length = EntityConst.USER_AGENT_MAX_LEN, nullable = false)
    private String userAgent;

    @Column(name = AccountSetupConst.COL_IS_ACTIVE, nullable = false)
    private Boolean isActive;

    @Column(name = AccountSetupConst.COL_TEMP_PASSWORD_HASH)
    private String tempPasswordHash;

    @Lob
    @Convert(converter = MapStringObjectJsonConverter.class)
    @Column(name = AccountSetupConst.COL_TEMP_DOCTOR_PROFILE_DATA)
    private Map<String, Object> tempDoctorProfileData;

    @Column(name = EntityConst.COL_CREATED_AT, nullable = false)
    private LocalDateTime createdAt;

    @Column(name = EntityConst.COL_UPDATED_AT, nullable = false)
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        if (createdAt == null) createdAt = LocalDateTime.now();
        if (updatedAt == null) updatedAt = LocalDateTime.now();
        if (isActive == null) isActive = true;
    }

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
     * Checks if the account setup is either not active or has expired based on the current time and expiresAt field.
     */
    public boolean isNotActiveOrExpiredNow() {
        return Boolean.FALSE.equals(isActive) || (expiresAt != null && expiresAt.isBefore(LocalDateTime.now()));
    }
}