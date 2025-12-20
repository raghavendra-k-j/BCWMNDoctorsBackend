package sentia.aryamba.clinic_mgmt.modules.session.entities;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import sentia.aryamba.clinic_mgmt.modules.session.constants.AccountSetupConst;

import java.time.LocalDateTime;

@Entity
@Table(name = AccountSetupConst.TBL_ACCOUNT_SETUP_ID)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class AccountSetupEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = AccountSetupConst.COL_ACCOUNT_SETUP_TOKEN_ID)
    private Long accountSetupId;

    @Column(name = AccountSetupConst.COL_FACILITY_ID)
    private Long facilityId;

    @Column(name = AccountSetupConst.COL_STAFF_ID)
    private Long staffId;

    @Column(name = AccountSetupConst.COL_PATIENT_ID)
    private Long patientId;

    @Column(name = AccountSetupConst.COL_PARENT_SETUP_ID)
    private Long parentSetupId;

    @Column(name = AccountSetupConst.COL_TOKEN)
    private String token;

    @Column(name = AccountSetupConst.COL_EMAIL_TOKEN)
    private String emailToken;

    @Column(name = AccountSetupConst.COL_EXPIRES_AT)
    private LocalDateTime expiresAt;

    @Column(name = AccountSetupConst.COL_CREATED_AT)
    private LocalDateTime createdAt;

    @Column(name = AccountSetupConst.COL_IS_USED)
    private Boolean isUsed;

    @Column(name = AccountSetupConst.COL_UPDATED_AT)
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        LocalDateTime now = LocalDateTime.now();
        createdAt = now;
        updatedAt = now;
        if (isUsed == null) {
            isUsed = false;
        }
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
