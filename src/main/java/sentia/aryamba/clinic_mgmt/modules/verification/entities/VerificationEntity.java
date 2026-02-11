package sentia.aryamba.clinic_mgmt.modules.verification.entities;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import lombok.*;
import sentia.aryamba.clinic_mgmt.modules.commons.models.PhoneOtpChannel;
import sentia.aryamba.clinic_mgmt.modules.notifications.message_notification.message_builder.MessageTemplateData;
import sentia.aryamba.clinic_mgmt.modules.verification.constants.VerificationConst;
import sentia.aryamba.clinic_mgmt.modules.verification.models.VerificationIntent;
import sentia.aryamba.clinic_mgmt.modules.verification.models.VerificationStatus;


/**
 * Entity representing an email/phone verification session.
 * Tracks the verification request lifecycle from initiation to completion.
 */
@Entity
@Table(name = VerificationConst.TBL_NAME)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class VerificationEntity  {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = VerificationConst.COL_VERIFICATION_ID)
    private Long verificationId;

    @Column(name = VerificationConst.COL_ACTION_ID)
    private String actionId;

    @Column(name = VerificationConst.COL_FACILITY_ID)
    private Long facilityId;

    @Column(name = VerificationConst.COL_STAFF_ID)
    private Long staffId;

    @Column(name = VerificationConst.COL_PATIENT_ID)
    private String patientId;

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

    @Column(name = VerificationConst.COL_STATUS)
    @Enumerated(EnumType.STRING)
    private VerificationStatus status;

    @Column(name = VerificationConst.COL_EXPIRES_AT)
    private LocalDateTime expiresAt;

    @Column(name = VerificationConst.COL_VERIFIED_AT)
    private LocalDateTime verifiedAt;

    @Column(name = VerificationConst.COL_IP_ADDRESS)
    private String ipAddress;

    @Column(name = VerificationConst.COL_USER_AGENT)
    private String userAgent;

    @Column(name = VerificationConst.COL_CREATED_AT)
    private LocalDateTime createdAt;

    @Column(name = VerificationConst.COL_UPDATED_AT)
    private LocalDateTime updatedAt;


    @PrePersist
    protected void onCreate() {
        LocalDateTime now = LocalDateTime.now();
        createdAt = now;
        updatedAt = now;
        if (status == null) {
            status = VerificationStatus.PENDING;
        }
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    public boolean isStaff() {
        return staffId != null;
    }

    public boolean isPatient() {
        return patientId != null;
    }

    public boolean isRequestExpired() {
        return LocalDateTime.now().isAfter(expiresAt);
    }
}