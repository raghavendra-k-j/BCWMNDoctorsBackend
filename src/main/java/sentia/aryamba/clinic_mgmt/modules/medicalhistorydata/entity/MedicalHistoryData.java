package sentia.aryamba.clinic_mgmt.modules.medicalhistorydata.entity;

import jakarta.persistence.*;
import lombok.*;
import sentia.aryamba.clinic_mgmt.modules.audit.AuditTrackable;
import sentia.aryamba.clinic_mgmt.modules.audit.AuditUtils;
import sentia.aryamba.clinic_mgmt.modules.audit.AuditValue;
import sentia.aryamba.clinic_mgmt.modules.commons.entities.AuditableEntity;
import sentia.aryamba.clinic_mgmt.modules.medicalhistorydata.constants.MedicalHistoryDataConstants;

import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = MedicalHistoryDataConstants.TABLE_NAME)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MedicalHistoryData   extends AuditableEntity implements AuditTrackable<MedicalHistoryData>, Cloneable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = MedicalHistoryDataConstants.ID)
    private Integer medicalHistoryDataId;

    @Column(name = MedicalHistoryDataConstants.FACILITY_ID)
    private Long facilityId;

    @Column(name = MedicalHistoryDataConstants.BRANCH_ID)
    private Long branchId;

    @Column(name = MedicalHistoryDataConstants.PATIENT_ID)
    private String patientId;

    @Column(name = MedicalHistoryDataConstants.VISIT_ID)
    private Integer visitId;

    @Column(name = MedicalHistoryDataConstants.VISIT_TYPE)
    private String visitType;

    @Column(name = MedicalHistoryDataConstants.MEDD_PREGNANCY_NUMBER)
    private Integer pregnancyNo;

    @Column(name = MedicalHistoryDataConstants.MEDICAL_HISTORY_MASTER_ID)
    private Integer medicalHistoryMasterId;

    @Column(name = MedicalHistoryDataConstants.MEDD_CATEGORY, length = 250)
    private String category;

    @Column(name = MedicalHistoryDataConstants.MEDD_NAME, length = 250)
    private String name;

    @Column(name = MedicalHistoryDataConstants.MEDD_SELECTED_OPTION, length = 250)
    private String meddSelectedOption;

    @Column(name = MedicalHistoryDataConstants.MEDD_SINCE, length = 500)
    private String meddSince;

    @Column(name = MedicalHistoryDataConstants.MEDD_IS_RISK, length = 500)
    private Boolean meddIsRisk;

    @Column(name = MedicalHistoryDataConstants.MEDD_NOTES, length = 500)
    private String meddNotes;

    @Column(name = MedicalHistoryDataConstants.MEDD_PLAN_OF_MANAGEMENT, length = 500)
    private String meddPlanOfManagement;


    @Column(name = MedicalHistoryDataConstants.MEDD_COMMENTS, length = 500)
    private String meddComments;

    /* -------------------- Audit Fields -------------------- */

//    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = MedicalHistoryDataConstants.CREATED_BY)
    private Long createdBy;

    @Column(name = MedicalHistoryDataConstants.CREATED_AT)
    private LocalDateTime createdAt;

//    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = MedicalHistoryDataConstants.UPDATED_BY)
    private Long updatedBy;

    @Column(name = MedicalHistoryDataConstants.UPDATED_AT)
    private LocalDateTime updatedAt;

    @Override
    public List<AuditValue> getAuditData(MedicalHistoryData oldEntity) {
        return AuditUtils.compareEntities(oldEntity, this);

    }

    @Override
    public List<AuditValue> getDeleteAuditData() {
        return AuditUtils.getDeleteAuditData(this);
    }

    @Override
    public String getAuditRecordId() {
        return this.medicalHistoryDataId.toString();
    }

    @Override
    public String getTableName() {
        return MedicalHistoryDataConstants.TABLE_NAME;

    }


    @Override
    public MedicalHistoryData clone() {
        try {
            return (MedicalHistoryData) super.clone();
        } catch (CloneNotSupportedException e) {
            throw new AssertionError();
        }
    }

    @PrePersist
    protected void onCreate() {
        if (createdAt == null) createdAt = LocalDateTime.now();
        if (updatedAt == null) updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}

