package sentia.aryamba.clinic_mgmt.modules.patientmgmt.entities;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;
import sentia.aryamba.clinic_mgmt.modules.audit.AuditTrackable;
import sentia.aryamba.clinic_mgmt.modules.audit.AuditUtils;
import sentia.aryamba.clinic_mgmt.modules.audit.AuditValue;
import sentia.aryamba.clinic_mgmt.modules.commons.entities.AuditableEntity;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.constants.MedicalHistoryConstants;

import java.util.List;

@EqualsAndHashCode(callSuper = true)
@Entity
@Table(name = MedicalHistoryConstants.TABLE_NAME)
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MedicalHistoryEntity  extends AuditableEntity implements AuditTrackable<PatientMedicalHistoryEntity>, Cloneable{

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = MedicalHistoryConstants.COL_MED_HISTORY_ID)
    private Integer medHistoryId;

    @Column(name = MedicalHistoryConstants.COL_BRANCH_ID)
    private Long branchId;

    @Column(name = MedicalHistoryConstants.COL_PATIENT_ID, length = 50, nullable = false)
    private Long patientId;

    @Lob
    @Column(name = MedicalHistoryConstants.COL_PAST_HISTORY, columnDefinition = "TEXT")
    private String pastHistory;

    @Column(name = MedicalHistoryConstants.COL_PAST_HISTORY_HAS_RISK)
    private Boolean pastHistoryHasRisk;

    @Lob
    @Column(name = MedicalHistoryConstants.COL_PERSONAL_HISTORY, columnDefinition = "TEXT")
    private String personalHistory;


    @Column(name = MedicalHistoryConstants.COL_PERSONAL_HISTORY_HAS_RISK)
    private Boolean personalHistoryHasRisk;

    @Lob
    @Column(name = MedicalHistoryConstants.COL_FAMILY_HISTORY, columnDefinition = "TEXT")
    private String familyHistory;


    @Column(name = MedicalHistoryConstants.COL_FAMILY_HISTORY_HAS_RISK)
    private Boolean familyHistoryHasRisk;

    @Lob
    @Column(name = MedicalHistoryConstants.COL_PRESENT_MEDICATION, columnDefinition = "TEXT")
    private String presentMedication;

    @Lob
    @Column(name = MedicalHistoryConstants.COL_ALLERGIES, columnDefinition = "TEXT")
    private String allergies;

    @Lob
    @Column(name = MedicalHistoryConstants.COL_SURGICAL_HISTORY, columnDefinition = "TEXT")
    private String surgicalHistory;

    @Override
    @JsonIgnore
    public List<AuditValue> getAuditData(PatientMedicalHistoryEntity oldEntity) {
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
    public PatientMedicalHistoryEntity clone() {
        try {
            return (PatientMedicalHistoryEntity) super.clone();
        } catch (CloneNotSupportedException e) {
            throw new AssertionError();
        }
    }
}
