package sentia.aryamba.clinic_mgmt.modules.session.entities;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import sentia.aryamba.clinic_mgmt.modules.session.constants.LoginSessionConst;
import sentia.aryamba.clinic_mgmt.modules.session.models.LogoutReason;
import sentia.aryamba.clinic_mgmt.modules.session.models.LogoutReasonConverter;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.UserType;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.UserTypeConverter;

import java.time.LocalDateTime;

@Entity
@Table(name = LoginSessionConst.TBL_LOGIN_SESSION)
@Data
@NoArgsConstructor
@AllArgsConstructor
public class LoginSessionEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = LoginSessionConst.COL_SESSION_ID)
    private Long sessionId;

    @Column(name = LoginSessionConst.COL_USER_TYPE)
    @Convert(converter = UserTypeConverter.class)
    private UserType userType;

    @Column(name = LoginSessionConst.COL_STAFF_ID)
    private Long staffId;

    @Column(name = LoginSessionConst.COL_PATIENT_ID)
    private String patientId;

    @Column(name = LoginSessionConst.COL_IDENTIFIER)
    private String identifier;

    @Column(name = LoginSessionConst.COL_SECRET_KEY)
    private String secretKey;

    @Column(name = LoginSessionConst.COL_LOGIN_AT)
    private LocalDateTime loginAt;

    @Column(name = LoginSessionConst.COL_EXPIRES_AT)
    private LocalDateTime expiresAt;

    @Column(name = LoginSessionConst.COL_LOGOUT_AT)
    private LocalDateTime logoutAt;

    @Column(name = LoginSessionConst.COL_IP_ADDRESS)
    private String ipAddress;

    @Column(name = LoginSessionConst.COL_USER_AGENT)
    private String userAgent;

    @Column(name = LoginSessionConst.COL_IS_ACTIVE)
    private Boolean isActive;

    @Column(name = LoginSessionConst.COL_LOGOUT_REASON, length = LoginSessionConst.LOGOUT_REASON_MAX_LEN)
    @Convert(converter = LogoutReasonConverter.class)
    private LogoutReason logoutReason;

    @PrePersist
    protected void onCreate() {
        if (loginAt == null) {
            loginAt = LocalDateTime.now();
        }
        if (isActive == null) {
            isActive = Boolean.TRUE;
        }
    }

    public boolean isStaffSession() {
        return UserType.STAFF.equals(userType);
    }

    public boolean isPatientSession() {
        return UserType.PATIENT.equals(userType);
    }

    public boolean getIsExpiredNow() {
        if (Boolean.FALSE.equals(isActive)) {
            return true;
        }
        if (expiresAt == null) {
            return false;
        }
        return LocalDateTime.now().isAfter(expiresAt);
    }
}
