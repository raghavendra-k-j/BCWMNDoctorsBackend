package sentia.aryamba.clinic_mgmt.modules.otpsession.entities;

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
import sentia.aryamba.clinic_mgmt.modules.otpsession.constants.OtpCodeConst;
import sentia.aryamba.clinic_mgmt.modules.otpsession.converters.OtpCodeStatusConverter;
import sentia.aryamba.clinic_mgmt.modules.otpsession.enums.OtpCodeStatus;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Entity for individual OTP codes
 */
@Entity
@Table(name = OtpCodeConst.TBL_OTP_CODE)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class OtpCodeEntity implements AuditTrackable<OtpCodeEntity>, Cloneable {

    @Id
    @Column(name = OtpCodeConst.COL_OTP_CODE_ID, length = EntityConst.UID_LEN)
    private String otpCodeId;

    @Column(name = OtpCodeConst.COL_OTP_SESSION_ID, length = EntityConst.UID_LEN)
    private String otpSessionId;

    @Column(name = OtpCodeConst.COL_CODE, length = OtpCodeConst.OTP_CODE_LENGTH)
    private String code;

    @Column(name = OtpCodeConst.COL_EXPIRES_AT)
    private LocalDateTime expiresAt;

    @Column(name = OtpCodeConst.COL_STATUS)
    @Convert(converter = OtpCodeStatusConverter.class)
    private OtpCodeStatus status;

    @Column(name = OtpCodeConst.COL_VERIFIED_AT)
    private LocalDateTime verifiedAt;

    @Column(name = EntityConst.COL_CREATED_AT)
    private LocalDateTime createdAt;

    @Column(name = EntityConst.COL_UPDATED_AT)
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        if (createdAt == null) createdAt = LocalDateTime.now();
        if (updatedAt == null) updatedAt = LocalDateTime.now();
        if (status == null) status = OtpCodeStatus.SENT;
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    @Override
    @JsonIgnore
    public List<AuditValue> getAuditData(OtpCodeEntity oldEntity) {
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
        return otpCodeId != null ? otpCodeId : null;
    }

    @Override
    @JsonIgnore
    public String getTableName() {
        return OtpCodeConst.TBL_OTP_CODE;
    }

    @Override
    public OtpCodeEntity clone() {
        try {
            return (OtpCodeEntity) super.clone();
        } catch (CloneNotSupportedException e) {
            throw new AssertionError("Clone not supported", e);
        }
    }

    /**
     * Check if the OTP code is expired
     */
    public boolean isExpired() {
        return expiresAt != null && expiresAt.isBefore(LocalDateTime.now());
    }
}