package sentia.aryamba.clinic_mgmt.modules.verification.entities;

import io.micrometer.common.util.StringUtils;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import sentia.aryamba.clinic_mgmt.modules.verification.constants.VerificationConst;
import sentia.aryamba.clinic_mgmt.modules.verification.models.VerificationIntent;
import sentia.aryamba.clinic_mgmt.modules.verification.models.VerificationStatus;
import sentia.aryamba.clinic_mgmt.modules.commons.models.PhoneOtpChannel;

import java.time.LocalDateTime;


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

    @Column(name = VerificationConst.COL_STAFF_ID)
    private Long staffId;

    @Column(name = VerificationConst.COL_PATIENT_ID)
    private Long patientId;

    @Column(name = VerificationConst.COL_INTENT)
    @Enumerated(EnumType.STRING)
    private VerificationIntent intent;

    @Column(name = VerificationConst.COL_EMAIL)
    private String email;

    @Column(name = VerificationConst.COL_PHONE)
    private String phone;

    @Column(name = VerificationConst.COL_PHONE_OTP_CHANNEL)
    @Enumerated(EnumType.STRING)
    private PhoneOtpChannel phoneOtpChannel;

    @Column(name = VerificationConst.COL_CODE_HASH)
    private String codeHash;

    @Column(name = VerificationConst.COL_EXPIRES_AT)
    private LocalDateTime expiresAt;

    @Column(name = VerificationConst.COL_STATUS)
    @Enumerated(EnumType.STRING)
    private VerificationStatus status;

    @Column(name = VerificationConst.COL_ATTEMPTS)
    private Integer attempts;

    @Column(name = VerificationConst.COL_IP_ADDRESS)
    private String ipAddress;

    @Column(name = VerificationConst.COL_USER_AGENT)
    private String userAgent;

    @Column(name = VerificationConst.COL_CREATED_AT)
    private LocalDateTime createdAt;

    @Column(name = VerificationConst.COL_UPDATED_AT)
    private LocalDateTime updatedAt;


    public boolean isExpired() {
        return LocalDateTime.now().isAfter(expiresAt);
    }

    public boolean isStaff() {
        return staffId != null;
    }

    public boolean isPatient() {
        return patientId != null;
    }

    public boolean isEmailVerification() {
        return VerificationIntent.EXISTING_EMAIL_VERIFICATION.equals(intent);
    }

    public boolean isPhoneVerification() {
        return VerificationIntent.EXISTING_PHONE_VERIFICATION.equals(intent);
    }


    public String getIdentifier() {
        if (isEmailVerification() && StringUtils.isNotBlank(email)) {
            return email;
        } else if (isPhoneVerification() && StringUtils.isNotBlank(phone)) {
            return phone;
        } else {
            throw new IllegalStateException("Verification request has no valid identifier.");
        }
    }


    @PrePersist
    protected void onCreate() {
        LocalDateTime now = LocalDateTime.now();
        createdAt = now;
        updatedAt = now;
        if (attempts == null) {
            attempts = 0;
        }
        if (status == null) {
            status = VerificationStatus.PENDING;
        }
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
