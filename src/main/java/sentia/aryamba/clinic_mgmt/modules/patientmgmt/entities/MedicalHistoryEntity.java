package sentia.aryamba.clinic_mgmt.modules.patientmgmt.entities;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;
import sentia.aryamba.clinic_mgmt.constants.EntityConst;
import sentia.aryamba.clinic_mgmt.encryption.Encrypted;
import sentia.aryamba.clinic_mgmt.encryption.EncryptionConverter;
import sentia.aryamba.clinic_mgmt.modules.audit.AuditTrackable;
import sentia.aryamba.clinic_mgmt.modules.audit.AuditUtils;
import sentia.aryamba.clinic_mgmt.modules.audit.AuditValue;
import sentia.aryamba.clinic_mgmt.modules.commons.entities.AuditableEntity;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.constants.MedicalHistoryConstants;

import java.time.LocalDateTime;
import java.util.List;

@EqualsAndHashCode(callSuper = true)
@Entity
@Table(name = MedicalHistoryConstants.TABLE_NAME)
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MedicalHistoryEntity extends AuditableEntity implements AuditTrackable<MedicalHistoryEntity>, Cloneable{

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = MedicalHistoryConstants.COL_MEDICAL_HISTORY_ID)
    private Integer medHistoryId;

    @Column(name = MedicalHistoryConstants.COL_BRANCH_ID)
    private Long branchId;


    @Column(name = MedicalHistoryConstants.COL_PATIENT_ID, length = 50, nullable = false)
    private String patientId;

    @Lob
    @Column(name = MedicalHistoryConstants.COL_MHIS_PAST_HISTORY, columnDefinition = "TEXT")
    private String pastHistory;

    @Column(name = MedicalHistoryConstants.COL_MHIS_PAST_HISTORY_HAS_RISK)
    private Boolean pastHistoryHasRisk;

    @Lob
    @Column(name = MedicalHistoryConstants.COL_MHIS_PERSONAL_HISTORY, columnDefinition = "TEXT")
    private String personalHistory;


    @Column(name = MedicalHistoryConstants.COL_MHIS_PERSONAL_HISTORY_HAS_RISK)
    private Boolean personalHistoryHasRisk;

    @Lob
    @Column(name = MedicalHistoryConstants.COL_MHIS_FAMILY_HISTORY, columnDefinition = "TEXT")
    private String familyHistory;


    @Column(name = MedicalHistoryConstants.COL_MHIS_FAMILY_HISTORY_HAS_RISK)
    private Boolean familyHistoryHasRisk;

    @Lob
    @Column(name = MedicalHistoryConstants.COL_MHIS_PRESENT_MEDICATION, columnDefinition = "TEXT")
    private String presentMedication;

    /*@Encrypted
    @Convert(converter = EncryptionConverter.class)*/
    @Lob
    @Column(name = MedicalHistoryConstants.COL_MHIS_ALLERGIES, columnDefinition = "TEXT")
    private String allergies;

    @Lob
    @Column(name = MedicalHistoryConstants.COL_MHIS_SURGICAL_HISTORY, columnDefinition = "TEXT")
    private String surgicalHistory;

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
        if (createdAt == null) createdAt = LocalDateTime.now();
        if (updatedAt == null) updatedAt = LocalDateTime.now();
    }

    @Override
    @JsonIgnore
    public List<AuditValue> getAuditData(MedicalHistoryEntity oldEntity) {
        return AuditUtils.compareEntities(oldEntity, this);
    }

    @Override
    @JsonIgnore
    public List<AuditValue> getDeleteAuditData() {
        return AuditUtils.getDeleteAuditData(this);
    }

    @Override
    @JsonIgnore
    public String getAuditRecordId() {
        return this.patientId.toString();
    }

    @Override
    public String getTableName() {
        return MedicalHistoryConstants.TABLE_NAME;
    }

    @Override
    public MedicalHistoryEntity clone() {
        try {
            return (MedicalHistoryEntity) super.clone();
        } catch (CloneNotSupportedException e) {
            throw new AssertionError();
        }
    }
}
