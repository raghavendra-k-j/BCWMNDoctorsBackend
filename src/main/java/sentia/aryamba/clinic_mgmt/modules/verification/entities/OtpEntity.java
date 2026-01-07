package sentia.aryamba.clinic_mgmt.modules.verification.entities;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import sentia.aryamba.clinic_mgmt.modules.verification.constants.OtpConst;
import sentia.aryamba.clinic_mgmt.modules.verification.models.OtpDeliveryStatus;
import sentia.aryamba.clinic_mgmt.modules.verification.models.OtpStatus;

import java.time.LocalDateTime;


/**
 * Entity representing an individual OTP code within a verification session.
 * Tracks OTP lifecycle including delivery status and verification attempts.
 */
@Entity
@Table(name = OtpConst.TBL_NAME)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class OtpEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = OtpConst.COL_VERIFICATION_OTP_ID)
    private Long verificationOtpId;

    @Column(name = OtpConst.COL_VERIFICATION_ID)
    private Long verificationId;

    @Column(name = OtpConst.COL_OTP)
    private String otp;

    @Column(name = OtpConst.COL_OTP_EXPIRES_AT)
    private LocalDateTime otpExpiresAt;

    @Column(name = OtpConst.COL_STATUS)
    @Enumerated(EnumType.STRING)
    private OtpStatus status;

    @Column(name = OtpConst.COL_ATTEMPTS)
    private Integer attempts;

    @Column(name = OtpConst.COL_DELIVERY_STATUS)
    @Enumerated(EnumType.STRING)
    private OtpDeliveryStatus deliveryStatus;

    @Column(name = OtpConst.COL_DELIVERY_FAIL_REASON)
    private String deliveryFailReason;

    @Column(name = OtpConst.COL_VERIFIED_AT)
    private LocalDateTime verifiedAt;

    @Column(name = OtpConst.COL_CREATED_AT)
    private LocalDateTime createdAt;


    @PrePersist
    protected void onCreate() {
        if (createdAt == null) {
            createdAt = LocalDateTime.now();
        }
        if (attempts == null) {
            attempts = 0;
        }
        if (status == null) {
            status = OtpStatus.SENT;
        }
        if (deliveryStatus == null) {
            deliveryStatus = OtpDeliveryStatus.PENDING;
        }
    }


    //#region Helper Methods
    public boolean isExpired() {
        return LocalDateTime.now().isAfter(otpExpiresAt);
    }

    public boolean isVerified() {
        return status == OtpStatus.VERIFIED;
    }

    public boolean isFailed() {
        return status == OtpStatus.FAILED;
    }
    //#endregion
}
