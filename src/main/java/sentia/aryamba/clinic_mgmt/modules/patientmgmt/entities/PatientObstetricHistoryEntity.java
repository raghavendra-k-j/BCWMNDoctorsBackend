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
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.constants.PatientObstetricHistoryConst;

import java.util.List;

@EqualsAndHashCode(callSuper = true)
@Entity
@Table(name = PatientObstetricHistoryConst.TBL_PATIENT_OBSTETRIC_HISTORY)
@Data
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
public class PatientObstetricHistoryEntity extends AuditableEntity implements AuditTrackable<PatientObstetricHistoryEntity>, Cloneable {

    @Id
    @Column(name = PatientObstetricHistoryConst.COL_PATIENT_ID, nullable = false, length = 50)
    private String patientId;

    @Column(name = PatientObstetricHistoryConst.COL_YEAR, nullable = false)
    private Integer year;

    @Lob
    @Column(name = PatientObstetricHistoryConst.COL_ANTENATAL, nullable = false)
    private String antenatal;

    @Column(name = PatientObstetricHistoryConst.COL_MODE_OF_DELIVERY, nullable = false)
    private String modeOfDelivery;

    @Column(name = PatientObstetricHistoryConst.COL_SEX, nullable = false)
    private String sex;

    @Column(name = PatientObstetricHistoryConst.COL_WEIGHT, nullable = false)
    private String weight;

    @Lob
    @Column(name = PatientObstetricHistoryConst.COL_REMARKS, nullable = false)
    private String remarks;

    @Override
    @JsonIgnore
    public List<AuditValue> getAuditData(PatientObstetricHistoryEntity oldEntity) {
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
        return this.patientId;
    }

    @Override
    public String getTableName() {
        return PatientObstetricHistoryConst.TBL_PATIENT_OBSTETRIC_HISTORY;
    }

    @Override
    public PatientObstetricHistoryEntity clone() {
        try {
            return (PatientObstetricHistoryEntity) super.clone();
        } catch (CloneNotSupportedException e) {
            throw new AssertionError();
        }
    }
}