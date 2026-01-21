/*
package sentia.aryamba.clinic_mgmt.modules.patientmgmt.entities;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import sentia.aryamba.clinic_mgmt.modules.audit.AuditTrackable;
import sentia.aryamba.clinic_mgmt.modules.audit.AuditUtils;
import sentia.aryamba.clinic_mgmt.modules.audit.AuditValue;
import sentia.aryamba.clinic_mgmt.modules.commons.entities.AuditableEntity;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.constants.PatientMedicalHistoryConst;

import java.util.List;

@EqualsAndHashCode(callSuper = true)
@Entity
@Table(name = PatientMedicalHistoryConst.TBL_PATIENT_MEDICAL_HISTORY)
@Data
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
public class PatientMedicalHistoryEntity extends AuditableEntity implements AuditTrackable<PatientMedicalHistoryEntity>, Cloneable {

    @Id
    @Column(name = PatientMedicalHistoryConst.COL_PATIENT_ID, nullable = false)
    private String patientId;

    @Lob
    @Column(name = PatientMedicalHistoryConst.COL_PAST_HISTORY)
    private String pastHistory;

    @Lob
    @Column(name = PatientMedicalHistoryConst.COL_PERSONAL_HISTORY)
    private String personalHistory;

    @Lob
    @Column(name = PatientMedicalHistoryConst.COL_FAMILY_HISTORY)
    private String familyHistory;

    @Lob
    @Column(name = PatientMedicalHistoryConst.COL_PRESENT_MEDICATION)
    private String presentMedication;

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
        return PatientMedicalHistoryConst.TBL_PATIENT_MEDICAL_HISTORY;
    }

    @Override
    public PatientMedicalHistoryEntity clone() {
        try {
            return (PatientMedicalHistoryEntity) super.clone();
        } catch (CloneNotSupportedException e) {
            throw new AssertionError();
        }
    }
}*/
