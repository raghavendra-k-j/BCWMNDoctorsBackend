package sentia.aryamba.clinic_mgmt.modules.session.entities;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import sentia.aryamba.clinic_mgmt.constants.EntityConst;
import sentia.aryamba.clinic_mgmt.modules.session.constants.StaffLoginSessionConst;

@Entity
@Table(
        name = StaffLoginSessionConst.TBL_STAFF_LOGIN_SESSION,
        uniqueConstraints = {
                @UniqueConstraint(
                        name = StaffLoginSessionConst.UK_SESSION_ID,
                        columnNames = StaffLoginSessionConst.COL_SESSION_ID
                )
        }
)
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class StaffLoginSessionEntity {

    // PK / FKs
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = StaffLoginSessionConst.COL_ID, nullable = false)
    private Long id;

    @Column(name = StaffLoginSessionConst.COL_FACILITY_ID, nullable = false)
    private Long facilityId;

    @Column(name = StaffLoginSessionConst.COL_BRANCH_ID, nullable = false)
    private Long branchId;

    @Column(name = StaffLoginSessionConst.COL_STAFF_ID, nullable = false)
    private Long staffId;

    // Identity used
    @Column(name = StaffLoginSessionConst.COL_IDENTIFIER_USED, length = StaffLoginSessionConst.IDENTIFIER_USED_MAX_LEN)
    private String identifierUsed;

    @Column(name = StaffLoginSessionConst.COL_EMAIL, length = EntityConst.EMAIL_MAX_LEN)
    private String email;

    @Column(name = StaffLoginSessionConst.COL_USERNAME, length = 150) // SQL = 150
    private String username;

    @Column(name = StaffLoginSessionConst.COL_PHONE, length = EntityConst.PHONE_MAX_LEN)
    private String phone;

    // Session
    @Column(name = StaffLoginSessionConst.COL_SESSION_ID, nullable = false, length = StaffLoginSessionConst.SESSION_ID_LEN)
    private String sessionId;

    @Column(name = StaffLoginSessionConst.COL_LOGIN_AT, nullable = false)
    private LocalDateTime loginAt;

    @Column(name = StaffLoginSessionConst.COL_EXPIRES_AT)
    private LocalDateTime expiresAt;

    @Column(name = StaffLoginSessionConst.COL_LOGOUT_AT)
    private LocalDateTime logoutAt;

    // Client info
    @Column(name = StaffLoginSessionConst.COL_IP_ADDRESS, length = StaffLoginSessionConst.IP_ADDRESS_MAX_LEN)
    private String ipAddress;

    @Column(name = StaffLoginSessionConst.COL_USER_AGENT, length = StaffLoginSessionConst.USER_AGENT_MAX_LEN)
    private String userAgent;

    // Status
    @Column(name = StaffLoginSessionConst.COL_IS_ACTIVE)
    private Boolean isActive;

    // Defaults
    @PrePersist
    protected void onCreate() {
        if (loginAt == null) loginAt = LocalDateTime.now();
        if (isActive == null) isActive = Boolean.TRUE;
    }
}
