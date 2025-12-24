package sentia.aryamba.clinic_mgmt.modules.passwordreset.entities;

import io.micrometer.common.util.StringUtils;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import sentia.aryamba.clinic_mgmt.modules.passwordreset.constants.PasswordResetConst;
import sentia.aryamba.clinic_mgmt.modules.passwordreset.models.PasswordResetStatus;
import sentia.aryamba.clinic_mgmt.modules.verification.models.PhoneOtpChannel;

import java.time.LocalDateTime;


@Entity
@Table(name = PasswordResetConst.TBL_NAME)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class PasswordResetEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = PasswordResetConst.COL_PASSWORD_RESET_ID)
    private Long passwordResetId;

    @Column(name = PasswordResetConst.COL_FACILITY_ID)
    private Long facilityId;

    @Column(name = PasswordResetConst.COL_STAFF_ID)
    private Long staffId;

    @Column(name = PasswordResetConst.COL_PATIENT_ID)
    private Long patientId;

    @Column(name = PasswordResetConst.COL_EMAIL)
    private String email;

    @Column(name = PasswordResetConst.COL_PHONE)
    private String phone;

    @Column(name = PasswordResetConst.COL_PHONE_OTP_CHANNEL)
    @Enumerated(EnumType.STRING)
    private PhoneOtpChannel phoneOtpChannel;

    @Column(name = PasswordResetConst.COL_CODE_HASH)
    private String codeHash;

    @Column(name = PasswordResetConst.COL_EXPIRES_AT)
    private LocalDateTime expiresAt;

    @Column(name = PasswordResetConst.COL_STATUS)
    @Enumerated(EnumType.STRING)
    private PasswordResetStatus status;

    @Column(name = PasswordResetConst.COL_ATTEMPTS)
    private Integer attempts;

    @Column(name = PasswordResetConst.COL_IP_ADDRESS)
    private String ipAddress;

    @Column(name = PasswordResetConst.COL_USER_AGENT)
    private String userAgent;

    @Column(name = PasswordResetConst.COL_CREATED_AT)
    private LocalDateTime createdAt;

    @Column(name = PasswordResetConst.COL_UPDATED_AT)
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

    public boolean isEmailReset() {
        return StringUtils.isNotBlank(email);
    }

    public boolean isPhoneReset() {
        return StringUtils.isNotBlank(phone);
    }


    public String getIdentifier() {
        if (isEmailReset()) {
            return email;
        } else if (isPhoneReset()) {
            return phone;
        } else {
            throw new IllegalStateException("Password reset request has no valid identifier.");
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
            status = PasswordResetStatus.PENDING;
        }
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
