package sentia.aryamba.clinic_mgmt.modules.patientmgmt.entities;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;
import sentia.aryamba.clinic_mgmt.modules.audit.AuditTrackable;
import sentia.aryamba.clinic_mgmt.modules.audit.AuditUtils;
import sentia.aryamba.clinic_mgmt.modules.audit.AuditValue;
import sentia.aryamba.clinic_mgmt.modules.commons.entities.AuditableEntity;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.constants.ObstetricSummaryConstants;

import java.util.List;

@EqualsAndHashCode(callSuper = true)
@Entity
@Table(name = ObstetricSummaryConstants.TABLE_NAME)
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ObsSummaryEntity  extends AuditableEntity implements AuditTrackable<ObsSummaryEntity>, Cloneable{

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = ObstetricSummaryConstants.COL_OBS_SUM_ID)
    private Integer obsSummaryId;

    @Column(name = ObstetricSummaryConstants.COL_BRANCH_ID)
    private Long branchId;
       
    @Column(name = ObstetricSummaryConstants.COL_PATIENT_ID)
    private String patientId;

    @Column(name = ObstetricSummaryConstants.COL_OSUM_GRAVIDA)
    private Integer gravida;

    @Column(name = ObstetricSummaryConstants.COL_OSUM_PARA)
    private Integer para;

    @Column(name = ObstetricSummaryConstants.COL_OSUM_TOTAL_TERM_BIRTHS)
    private Integer totalTermBirths;

    @Column(name = ObstetricSummaryConstants.COL_OSUM_TOTAL_PRETERM_BIRTHS)
    private Integer totalPretermBirths;

    @Column(name = ObstetricSummaryConstants.COL_OSUM_TOTAL_ABORTIONS)
    private Integer totalAbortions;

    @Column(name = ObstetricSummaryConstants.COL_OSUM_TOTAL_LIVING_CHILDREN)
    private Integer totalLivingChildren;

    @Column(name = ObstetricSummaryConstants.COL_OSUM_TOTAL_MISCARRIAGES)
    private Integer totalMiscarriages;

    @Column(name = ObstetricSummaryConstants.COL_OSUM_ECTOPIC)
    private Integer ectopic;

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
        return ObstetricSummaryConstants.TABLE_NAME;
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
