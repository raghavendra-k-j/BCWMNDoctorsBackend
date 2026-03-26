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
import sentia.aryamba.clinic_mgmt.modules.otpsession.constants.OtpSessionConst;
import sentia.aryamba.clinic_mgmt.modules.otpsession.converters.OtpDeliveryChannelConverter;
import sentia.aryamba.clinic_mgmt.modules.otpsession.converters.OtpSessionStatusConverter;
import sentia.aryamba.clinic_mgmt.modules.otpsession.enums.OtpDeliveryChannel;
import sentia.aryamba.clinic_mgmt.modules.otpsession.enums.OtpSessionStatus;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Entity for OTP session management
 */
@Entity
@Table(name = OtpSessionConst.TBL_OTP_SESSION)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class OtpSessionEntity implements AuditTrackable<OtpSessionEntity>, Cloneable {

    @Id
    @Column(name = OtpSessionConst.COL_OTP_SESSION_ID, length = EntityConst.UID_LEN)
    private String otpSessionId;

    @Column(name = OtpSessionConst.COL_EMAIL, length = EntityConst.EMAIL_MAX_LEN)
    private String email;

    @Column(name = OtpSessionConst.COL_PHONE, length = EntityConst.PHONE_MAX_LEN)
    private String phone;

    @Column(name = OtpSessionConst.COL_DELIVERY_CHANNEL)
    @Convert(converter = OtpDeliveryChannelConverter.class)
    private OtpDeliveryChannel otpDeliveryChannel;

    @Column(name = OtpSessionConst.COL_STATUS)
    @Convert(converter = OtpSessionStatusConverter.class)
    private OtpSessionStatus status;

    @Column(name = OtpSessionConst.COL_CURRENT_OTP_CODE_ID, length = EntityConst.UID_LEN)
    private String currentOtpCodeId;

    @Column(name = OtpSessionConst.COL_EXPIRES_AT)
    private LocalDateTime expiresAt;

    @Column(name = OtpSessionConst.COL_VERIFIED_AT)
    private LocalDateTime verifiedAt;

    @Column(name = OtpSessionConst.COL_RETRY_COUNT, nullable = false)
    private Integer retryCount = 0;

    @Column(name = OtpSessionConst.COL_IP_ADDRESS, length = EntityConst.IP_ADDRESS_MAX_LEN)
    private String ipAddress;

    @Column(name = OtpSessionConst.COL_USER_AGENT, length = EntityConst.USER_AGENT_MAX_LEN)
    private String userAgent;

    @Column(name = EntityConst.COL_CREATED_AT, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = EntityConst.COL_UPDATED_AT)
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        if (createdAt == null) createdAt = LocalDateTime.now();
        if (updatedAt == null) updatedAt = LocalDateTime.now();
        if (status == null) status = OtpSessionStatus.PENDING;
        if (retryCount == null) retryCount = 0;
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    @Override
    @JsonIgnore
    public List<AuditValue> getAuditData(OtpSessionEntity oldEntity) {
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
        return otpSessionId != null ? otpSessionId.toString() : null;
    }

    @Override
    @JsonIgnore
    public String getTableName() {
        return OtpSessionConst.TBL_OTP_SESSION;
    }

    @Override
    public OtpSessionEntity clone() {
        try {
            return (OtpSessionEntity) super.clone();
        } catch (CloneNotSupportedException e) {
            throw new AssertionError("Clone not supported", e);
        }
    }

    /**
     * Returns the identifier (email or phone) for this session
     */
    public String getIdentifier() {
        return email != null ? email : phone;
    }

    /**
     * Check if the session is expired
     */
    public boolean isExpiredNow() {
        return OtpSessionStatus.EXPIRED.equals(status) || (expiresAt != null && expiresAt.isBefore(LocalDateTime.now()));
    }
}