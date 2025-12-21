package sentia.aryamba.clinic_mgmt.modules.verification.entities;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import sentia.aryamba.clinic_mgmt.modules.verification.constants.VerificationConst;
import sentia.aryamba.clinic_mgmt.modules.verification.models.IdentifierType;
import sentia.aryamba.clinic_mgmt.modules.verification.models.OtpChannel;
import sentia.aryamba.clinic_mgmt.modules.verification.models.VerificationIntent;
import sentia.aryamba.clinic_mgmt.modules.verification.models.VerificationStatus;

import java.time.LocalDateTime;

/**
 * Entity representing a verification (OTP) request in the system.
 * <p>
 * Stores OTP codes (hashed), their status, expiration, and metadata for
 * security auditing (IP address, user agent, attempt count).
 * <p>
 * Uses separate email and phone columns instead of a generic identifier
 * for better indexing and query performance.
 */
@Entity
@Table(name = VerificationConst.TBL_NAME)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class VerificationEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = VerificationConst.COL_VERIFICATION_ID)
    private Long verificationId;

    @Column(name = VerificationConst.COL_FACILITY_ID)
    private Long facilityId;

    /** Email address (nullable - either email or phone must be set) */
    @Column(name = VerificationConst.COL_EMAIL)
    private String email;

    /** Phone number (nullable - either email or phone must be set) */
    @Column(name = VerificationConst.COL_PHONE)
    private String phone;

    @Column(name = VerificationConst.COL_OTP_CHANNEL)
    @Enumerated(EnumType.STRING)
    private OtpChannel otpChannel;

    @Column(name = VerificationConst.COL_VERIFICATION_INTENT)
    @Enumerated(EnumType.STRING)
    private VerificationIntent verificationIntent;

    @Column(name = VerificationConst.COL_CODE)
    private String code;

    @Column(name = VerificationConst.COL_EXPIRES_AT)
    private LocalDateTime expiresAt;

    @Column(name = VerificationConst.COL_STATUS)
    @Enumerated(EnumType.STRING)
    private VerificationStatus status;

    @Column(name = VerificationConst.COL_IP_ADDRESS)
    private String ipAddress;

    @Column(name = VerificationConst.COL_USER_AGENT)
    private String userAgent;

    @Column(name = VerificationConst.COL_ATTEMPTS)
    private Integer attempts;

    @Column(name = VerificationConst.COL_CREATED_AT)
    private LocalDateTime createdAt;

    @Column(name = VerificationConst.COL_UPDATED_AT)
    private LocalDateTime updatedAt;

    /**
     * Gets the identifier type based on which field is populated.
     */
    public IdentifierType getIdentifierType() {
        if (email != null && !email.isEmpty()) {
            return IdentifierType.EMAIL;
        }
        return IdentifierType.PHONE;
    }

    /**
     * Gets the identifier value (email or phone, whichever is set).
     */
    public String getIdentifier() {
        if (email != null && !email.isEmpty()) {
            return email;
        }
        return phone;
    }

    public boolean isExpired() {
        return LocalDateTime.now().isAfter(expiresAt);
    }

    @PrePersist
    protected void onCreate() {
        var now = LocalDateTime.now();
        createdAt = now;
        updatedAt = now;
        this.attempts = 0;
        this.status = VerificationStatus.PENDING;
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
