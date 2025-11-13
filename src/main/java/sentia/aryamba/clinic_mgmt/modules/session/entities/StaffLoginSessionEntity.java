package sentia.aryamba.clinic_mgmt.modules.session.entities;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import sentia.aryamba.clinic_mgmt.constants.EntityConst;
import sentia.aryamba.clinic_mgmt.modules.session.constants.StaffLoginSessionConst;

import java.time.LocalDateTime;

@Entity
@Table(name = StaffLoginSessionConst.TBL_STAFF_LOGIN_SESSION)
@Data
@NoArgsConstructor
@AllArgsConstructor
public class StaffLoginSessionEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = StaffLoginSessionConst.COL_SESSION_ID, nullable = false)
    private Long sessionId;

    @Column(name = StaffLoginSessionConst.COL_STAFF_ID, nullable = false)
    private Long staffId;

    @Column(name = StaffLoginSessionConst.COL_IDENTIFIER_USED, length = StaffLoginSessionConst.IDENTIFIER_USED_MAX_LEN)
    private String identifierUsed;

    @Column(name = StaffLoginSessionConst.COL_EMAIL, length = EntityConst.EMAIL_MAX_LEN)
    private String email;

    @Column(name = StaffLoginSessionConst.COL_USERNAME, length = EntityConst.USERNAME_MAX_LEN)
    private String username;

    @Column(name = StaffLoginSessionConst.COL_PHONE, length = EntityConst.PHONE_MAX_LEN)
    private String phone;

    @Column(name = StaffLoginSessionConst.COL_SECRET_KEY, nullable = false, length = StaffLoginSessionConst.SECRET_KEY_LEN)
    private String secretKey;

    @Column(name = StaffLoginSessionConst.COL_LOGIN_AT, nullable = false)
    private LocalDateTime loginAt;

    @Column(name = StaffLoginSessionConst.COL_EXPIRES_AT)
    private LocalDateTime expiresAt;

    @Column(name = StaffLoginSessionConst.COL_LOGOUT_AT)
    private LocalDateTime logoutAt;

    @Column(name = StaffLoginSessionConst.COL_IP_ADDRESS, length = StaffLoginSessionConst.IP_ADDRESS_MAX_LEN)
    private String ipAddress;

    @Column(name = StaffLoginSessionConst.COL_USER_AGENT, length = StaffLoginSessionConst.USER_AGENT_MAX_LEN)
    private String userAgent;

    @Column(name = StaffLoginSessionConst.COL_IS_ACTIVE)
    private Boolean isActive;

    @PrePersist
    protected void onCreate() {
        if (loginAt == null) {
            loginAt = LocalDateTime.now();
        }
        if (isActive == null) {
            isActive = Boolean.TRUE;
        }
    }
}
