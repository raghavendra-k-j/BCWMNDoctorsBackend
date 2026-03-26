package sentia.aryamba.clinic_mgmt.modules.gynaecologicalvisit.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;
import sentia.aryamba.clinic_mgmt.constants.DBConstants;
import sentia.aryamba.clinic_mgmt.constants.EntityConst;
import sentia.aryamba.clinic_mgmt.modules.audit.AuditTrackable;
import sentia.aryamba.clinic_mgmt.modules.audit.AuditUtils;
import sentia.aryamba.clinic_mgmt.modules.audit.AuditValue;
import sentia.aryamba.clinic_mgmt.modules.commons.entities.AuditableEntity;
import sentia.aryamba.clinic_mgmt.modules.gynaecologicalvisit.constants.GynaecologyConstants;
import sentia.aryamba.clinic_mgmt.modules.patientvisit.constants.VisitHistoryConstants;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Year;
import java.util.List;

@Entity
@Table(name = GynaecologyConstants.TABLE)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class GynaecologyEntity  extends AuditableEntity
        implements AuditTrackable<GynaecologyEntity>, Cloneable{

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = GynaecologyConstants.ID)
    private Long gyneVisitId;

    @Column(name = GynaecologyConstants.COL_PATIENT_ID)
    private String patientId;

    @Column(name = GynaecologyConstants.COL_VISIT_ID)
    private Integer visitId;

    @Column(name = GynaecologyConstants.COL_PRESENT_COMPLAINTS)
    private String presentComplaints;

    @Column(name = GynaecologyConstants.COL_CERVICAL_SCREENING_DONE)
    private String cervicalScreeningDone;

    @Column(name = GynaecologyConstants.COL_CERVICAL_SCREENING_TYPE)
    private String cervicalScreeningType;

    @Column(name = GynaecologyConstants.COL_CERVICAL_SCREENING_DATE)
    private LocalDate cervicalScreeningDate;

    @Column(name = GynaecologyConstants.COL_CERVICAL_SCREENING_RESULT)
    private String cervicalScreeningResult;

    @Column(name = GynaecologyConstants.COL_MENSTRUAL_STATUS)
    private String menstrualStatus;

    @Column(name = GynaecologyConstants.COL_MENOPAUSE_ATTAINED_YEAR)
    private Year menopauseAttainedYear;

    @Column(name = GynaecologyConstants.COL_LMP)
    private LocalDate lmp;

    @Column(name = GynaecologyConstants.COL_PARA)
    private Integer para;

    @Column(name = GynaecologyConstants.COL_CONTRACEPTION)
    private String contraception;

    @Column(name = GynaecologyConstants.COL_MENSTRUAL_PATTERN)
    private String menstrualPattern;

    @Column(name = GynaecologyConstants.COL_MENARCHE)
    private Integer menarche;

    @Column(name = GynaecologyConstants.COL_GYNE_FLOW)
    private String flow;

    @Column(name = GynaecologyConstants.COL_CYCLE_LENGTH)
    private String  cycleLength;

    @Column(name = GynaecologyConstants.COL_BLEEDING_DURATION)
    private Integer bleedingDuration;

    @Column(name = GynaecologyConstants.COL_PAIN_WITH_PERIODS)
    private String painWithPeriods;

    @Column(name = GynaecologyConstants.COL_PAIN_DURATION)
    private Integer painDuration;

    @Column(name = GynaecologyConstants.COL_INTER_MENSTRUAL_SPOTTING)
    private Boolean interMenstrualSpotting;

    @Column(name = GynaecologyConstants.COL_POSTCOITAL_BLEEDING)
    private Boolean postcoitalBleeding;

    @Column(name = GynaecologyConstants.COL_MICTURITION)
    private String micturition;

    @Column(name = GynaecologyConstants.COL_BOWELS)
    private String bowels;

    @Column(name = GynaecologyConstants.COL_WEIGHT_CHANGES)
    private String weightChanges;

    @Column(name = GynaecologyConstants.COL_MICTURITION_COMMENTS)
    private String micturitionComments;

    @Column(name = GynaecologyConstants.COL_BOWELS_COMMENTS)
    private String bowelsComments;

    @Column(name = GynaecologyConstants.COL_WEIGHT_CHANGE_COMMENTS)
    private String weightChangeComments;

    @Column(name = EntityConst.COL_IS_ACTIVE)
    private Boolean isActive;

    @Column(name = EntityConst.COL_INACTIVATED_AT)
    private LocalDateTime inactivatedAt;

    @Column(name = EntityConst.COL_INACTIVATED_REASON)
    private String inactivatedReason;


    @Column(name = DBConstants.BasicDateColumns.CREATED_BY)
    private Long createdBy;

    @Column(name = DBConstants.BasicDateColumns.CREATED_DATE)
    private LocalDateTime createdAt;

    @Column(name = DBConstants.BasicDateColumns.CREATED_BY)
    private Long updatedBy;

    @Column(name = DBConstants.BasicDateColumns.CREATED_DATE)
    private LocalDateTime updatedAt;


    // ---------- Hooks ----------
    @PrePersist
    protected void onCreate() {
        if (createdAt == null) createdAt = LocalDateTime.now();
        if (updatedAt == null) updatedAt = LocalDateTime.now();
    }

    // ---------- Audit ----------
    @Override
    @JsonIgnore
    public List<AuditValue> getAuditData(GynaecologyEntity oldEntity) {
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
        return this.gyneVisitId != null ? this.gyneVisitId.toString() : null;
    }

    @Override
    public String getTableName() {
        return GynaecologyConstants.TABLE;
    }

    @Override
    public GynaecologyEntity clone() {
        try {
            return (GynaecologyEntity) super.clone();
        } catch (CloneNotSupportedException e) {
            throw new AssertionError();
        }
    }
}
