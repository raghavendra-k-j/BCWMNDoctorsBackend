package sentia.aryamba.clinic_mgmt.modules.patientmgmt.entities;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;
import sentia.aryamba.clinic_mgmt.constants.EntityConst;
import sentia.aryamba.clinic_mgmt.modules.audit.AuditTrackable;
import sentia.aryamba.clinic_mgmt.modules.audit.AuditUtils;
import sentia.aryamba.clinic_mgmt.modules.audit.AuditValue;
import sentia.aryamba.clinic_mgmt.modules.commons.entities.AuditableEntity;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.constants.CurrentPregnancyConstants;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.constants.CurrentPregnancyConstants;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@EqualsAndHashCode(callSuper = true)
@Entity
@Table(name = CurrentPregnancyConstants.TABLE_NAME)
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CurrentPregnancyEntity extends AuditableEntity implements AuditTrackable<CurrentPregnancyEntity>, Cloneable{


    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = CurrentPregnancyConstants.COL_CURRENT_PREGNANCY_ID)
    private Integer curPregId;

    @Column(name = CurrentPregnancyConstants.COL_BRANCH_ID)
    private Long branchId;

    @Column(name = CurrentPregnancyConstants.COL_PATIENT_ID, length = 50, nullable = false)
    private Long patientId;

    @Column(name = CurrentPregnancyConstants.COL_CPRG_PATIENT_PREG_ID)
    private Integer patientPregId;

    @Lob
    @Column(name = CurrentPregnancyConstants.COL_CPRG_LMP_DATE, columnDefinition = "TEXT")
    private LocalDate lmpDate;

    @Column(name = CurrentPregnancyConstants.COL_CPRG_EDD_DATE)
    private LocalDate eddDate;

    @Lob
    @Column(name = CurrentPregnancyConstants.COL_CPRG_SCAN_EDD_DATE, columnDefinition = "TEXT")
    private LocalDate scanEDD;


    @Column(name = CurrentPregnancyConstants.COL_CPRG_PREGNANCY_END_DATE)
    private LocalDate endDate;

    @Lob
    @Column(name = CurrentPregnancyConstants.COL_CPRG_PREGNANCY_OUTCOME, columnDefinition = "TEXT")
    private String outCome;

    @Column(name = EntityConst.COL_CREATED_BY)
    private Long createdBy;

    @Column(name = EntityConst.COL_CREATED_AT)
    private LocalDateTime createdAt;

    @Column(name = EntityConst.COL_UPDATED_BY)
    private Long updatedBy;

    @Column(name = EntityConst.COL_UPDATED_AT)
    private LocalDateTime updatedAt;


    @Override
    @JsonIgnore
    public List<AuditValue> getAuditData(CurrentPregnancyEntity oldEntity) {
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
        return CurrentPregnancyConstants.TABLE_NAME;
    }

    @Override
    public CurrentPregnancyEntity clone() {
        try {
            return (CurrentPregnancyEntity) super.clone();
        } catch (CloneNotSupportedException e) {
            throw new AssertionError();
        }
    }

}
