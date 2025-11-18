package sentia.aryamba.clinic_mgmt.modules.patientmgmt.entities;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;
import sentia.aryamba.clinic_mgmt.modules.audit.AuditTrackable;
import sentia.aryamba.clinic_mgmt.modules.audit.AuditUtils;
import sentia.aryamba.clinic_mgmt.modules.audit.AuditValue;
import sentia.aryamba.clinic_mgmt.modules.commons.entities.AuditableEntity;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.constants.MedicalHistoryConstants;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.constants.ObstetricHistoryConstants;

import java.util.List;

@EqualsAndHashCode(callSuper = true)
@Entity
@Table(name = ObstetricHistoryConstants.TABLE_NAME)
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ObsSummaryEntity  extends AuditableEntity implements AuditTrackable<ObsSummaryEntity>, Cloneable{

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = ObstetricHistoryConstants.COL_OBS_ID)
    private Integer obsSummaryId;

    @Column(name = ObstetricHistoryConstants.COL_OBS_BRANCH_ID)
    private Long branchId;

    @Column(name = ObstetricHistoryConstants.COL_OBS_PATIENT_ID)
    private Long patientId;

    @Column(name = ObstetricHistoryConstants.COL_OBS_GRAVIDA)
    private Integer gravida;

    @Column(name = ObstetricHistoryConstants.COL_OBS_PARA)
    private Integer para;

    @Column(name = ObstetricHistoryConstants.COL_OBS_TOTAL_TERM_BIRTHS)
    private Integer totalTermBirths;

    @Column(name = ObstetricHistoryConstants.COL_OBS_TOTAL_PRETERM_BIRTHS)
    private Integer totalPretermBirths;

    @Column(name = ObstetricHistoryConstants.COL_OBS_TOTAL_ABORTIONS)
    private Integer totalAbortions;

    @Column(name = ObstetricHistoryConstants.COL_OBS_TOTAL_LIVING_CHILDREN)
    private Integer totalLivingChildren;

    @Column(name = ObstetricHistoryConstants.COL_OBS_TOTAL_MISCARRIAGES)
    private Integer totalMiscarriages;


    @Override
    public List<AuditValue> getAuditData(ObsSummaryEntity oldEntity) {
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
        return ObstetricHistoryConstants.TABLE_NAME;
    }

    @Override
    public ObsSummaryEntity clone() {
        try {
            return (ObsSummaryEntity) super.clone();
        } catch (CloneNotSupportedException e) {
            throw new AssertionError();
        }
    }
}
