package sentia.aryamba.clinic_mgmt.modules.session.entities;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import sentia.aryamba.clinic_mgmt.constants.EntityConst;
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
    @Column(name = AccountSetupConst.ACCOUNT_SETUP_ID)
    private Long accountSetupId;

    @Column(name = AccountSetupConst.COL_FACILITY_ID)
    private Long facilityId;

    @Column(name = AccountSetupConst.COL_STAFF_ID)
    private Long staffId;

    @Column(name = AccountSetupConst.COL_PATIENT_ID)
    private String patientId;

    @Column(name = AccountSetupConst.COL_PARENT_SETUP_ID)
    private Long parentSetupId;

    @Column(name = AccountSetupConst.COL_TOKEN)
    private String token;

    @Column(name = AccountSetupConst.COL_EXPIRES_AT)
    private LocalDateTime expiresAt;

    @Column(name = AccountSetupConst.COL_IS_INVALIDATED)
    private Boolean isInvalidated;

    @Column(name = EntityConst.COL_CREATED_BY)
    private Long createdBy;

    @Column(name = EntityConst.COL_CREATED_AT)
    private LocalDateTime createdAt;

    @Column(name = EntityConst.COL_UPDATED_BY)
    private Long updatedBy;

    @Column(name = EntityConst.COL_UPDATED_AT)
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        if (isInvalidated == null) isInvalidated = Boolean.FALSE;
        LocalDateTime now = LocalDateTime.now();
        createdAt = now;
        updatedAt = now;
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
