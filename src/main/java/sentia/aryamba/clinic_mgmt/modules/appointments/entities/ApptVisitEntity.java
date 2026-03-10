package sentia.aryamba.clinic_mgmt.modules.appointments.entities;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import sentia.aryamba.clinic_mgmt.constants.EntityConst;
import sentia.aryamba.clinic_mgmt.modules.appointments.constants.ApptVisitConst;
import sentia.aryamba.clinic_mgmt.modules.audit.AuditTrackable;
import sentia.aryamba.clinic_mgmt.modules.audit.AuditUtils;
import sentia.aryamba.clinic_mgmt.modules.audit.AuditValue;
import sentia.aryamba.clinic_mgmt.modules.visits.common.entities.VisitInternalCategory;
import sentia.aryamba.clinic_mgmt.modules.visits.common.entities.VisitInternalCategoryConverter;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Code Review: COMPLETED
 */
@Entity
@Table(name = ApptVisitConst.TBL_APPOINTMENT_VISIT)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ApptVisitEntity implements AuditTrackable<ApptVisitEntity>, Cloneable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = ApptVisitConst.COL_APPT_VISIT_ID)
    private Long apptVisitId;

    @Column(name = ApptVisitConst.COL_APPT_ID)
    private Long apptId;

    @Column(name = ApptVisitConst.COL_PATIENT_ID)
    private String patientId;

    @Column(name = ApptVisitConst.COL_VISIT_INTERNAL_CATEGORY)
    @Convert(converter = VisitInternalCategoryConverter.class)
    private VisitInternalCategory visitInternalCategory;

    @Column(name = ApptVisitConst.COL_VISIT_ID)
    private Long visitId;

    @Column(name = EntityConst.COL_CREATED_AT)
    private LocalDateTime createdAt;

    @Column(name = EntityConst.COL_CREATED_BY)
    private Long createdBy;

    @PrePersist
    protected void onCreate() {
        if (createdAt == null) createdAt = LocalDateTime.now();
    }

    @Override
    @JsonIgnore
    public List<AuditValue> getAuditData(ApptVisitEntity oldEntity) {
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
        return apptVisitId.toString();
    }

    @Override
    @JsonIgnore
    public String getTableName() {
        return ApptVisitConst.TBL_APPOINTMENT_VISIT;
    }

    @Override
    public ApptVisitEntity clone() {
        try {
            return (ApptVisitEntity) super.clone();
        } catch (CloneNotSupportedException e) {
            throw new AssertionError("Clone not supported", e);
        }
    }
}