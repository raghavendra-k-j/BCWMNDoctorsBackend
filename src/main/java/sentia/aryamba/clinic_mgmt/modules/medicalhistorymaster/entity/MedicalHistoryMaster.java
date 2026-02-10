package sentia.aryamba.clinic_mgmt.modules.medicalhistorymaster.entity;

import jakarta.persistence.*;
import lombok.*;
import sentia.aryamba.clinic_mgmt.modules.audit.AuditTrackable;
import sentia.aryamba.clinic_mgmt.modules.audit.AuditUtils;
import sentia.aryamba.clinic_mgmt.modules.audit.AuditValue;
import sentia.aryamba.clinic_mgmt.modules.commons.entities.AuditableActivatableEntity;
import sentia.aryamba.clinic_mgmt.modules.medicalhistorydata.constants.MedicalHistoryDataConstants;
import sentia.aryamba.clinic_mgmt.modules.medicalhistorydata.entity.MedicalHistoryData;
import sentia.aryamba.clinic_mgmt.modules.medicalhistorymaster.constants.MedicalHistoryMasterConstants;

import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name =MedicalHistoryMasterConstants.TABLE_NAME)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MedicalHistoryMaster extends AuditableActivatableEntity implements AuditTrackable<MedicalHistoryMaster>,Cloneable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = MedicalHistoryMasterConstants.ID)
    private Integer medicalHistoryMasterId;

    @Column(name = MedicalHistoryMasterConstants.CATEGORY, length = 100)
    private String category;

    @Column(name = MedicalHistoryMasterConstants.NAME, length = 100)
    private String name;

    @Column(name = MedicalHistoryMasterConstants.INPUT_TYPE, length = 50)
    private String inputType;

    @Column(name = MedicalHistoryMasterConstants.OPTIONS, length = 250)
    private String options;

    @Column(name = MedicalHistoryMasterConstants.DISPLAY_DEFAULT, length = 50)
    private String displayDefault;

    @Column(name = MedicalHistoryMasterConstants.DISPLAY_ORDER)
    private Integer displayOrder;

    @Column(name = MedicalHistoryMasterConstants.IS_ACTIVE)
    private Boolean isActive;

    @Column(name = MedicalHistoryMasterConstants.ACTIVATED_AT)
    private LocalDateTime activatedAt;

    @Column(name = MedicalHistoryMasterConstants.INACTIVATED_AT)
    private LocalDateTime inactivatedAt;

    @Column(name = MedicalHistoryMasterConstants.INACTIVATED_REASON, length = 200)
    private String inactivatedReason;

    /* -------------------- Audit Fields -------------------- */

    @JoinColumn(name = MedicalHistoryMasterConstants.CREATED_BY)
    private Long createdBy;

    @Column(name = MedicalHistoryMasterConstants.CREATED_AT)
    private LocalDateTime createdAt;

    @JoinColumn(name = MedicalHistoryMasterConstants.UPDATED_BY)
    private Long updatedBy;

    @Column(name = MedicalHistoryMasterConstants.UPDATED_AT)
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        if (isActive == null) isActive = Boolean.TRUE;
        if (createdAt == null) createdAt = LocalDateTime.now();
        if (updatedAt == null) updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        if (isActive == null) isActive = Boolean.TRUE;
        updatedAt = LocalDateTime.now();
    }

    @Override
    public List<AuditValue> getAuditData(MedicalHistoryMaster oldEntity) {
        return AuditUtils.compareEntities(oldEntity, this);

    }
    @Override
    public List<AuditValue> getDeleteAuditData() {
        return AuditUtils.getDeleteAuditData(this);
    }

    @Override
    public String getAuditRecordId() {
        return this.medicalHistoryMasterId.toString();
    }

    @Override
    public String getTableName() {
        return MedicalHistoryMasterConstants.TABLE_NAME;

    }


    @Override
    public MedicalHistoryMaster clone() {
        try {
            return (MedicalHistoryMaster) super.clone();
        } catch (CloneNotSupportedException e) {
            throw new AssertionError();
        }
    }
}