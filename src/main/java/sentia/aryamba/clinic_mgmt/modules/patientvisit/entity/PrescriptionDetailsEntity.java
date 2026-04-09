package sentia.aryamba.clinic_mgmt.modules.patientvisit.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;
import lombok.*;
import sentia.aryamba.clinic_mgmt.constants.EntityConst;
import sentia.aryamba.clinic_mgmt.modules.audit.AuditTrackable;
import sentia.aryamba.clinic_mgmt.modules.audit.AuditUtils;
import sentia.aryamba.clinic_mgmt.modules.audit.AuditValue;
import sentia.aryamba.clinic_mgmt.modules.commons.entities.AuditableEntity;
import sentia.aryamba.clinic_mgmt.modules.patientvisit.constants.PrescriptionNotesConstants;

import java.time.LocalDateTime;
import java.util.List;

@EqualsAndHashCode(callSuper = true)
@Entity
@Table(name = PrescriptionNotesConstants.TABLE_NAME)
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PrescriptionDetailsEntity extends AuditableEntity
        implements AuditTrackable<PrescriptionDetailsEntity>, Cloneable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = PrescriptionNotesConstants.COL_PRES_ID)
    private Integer presscriptionId;

    @Column(name = PrescriptionNotesConstants.COL_BRANCH_ID)
    private Long branchId;

    @Column(name = PrescriptionNotesConstants.COL_DOCTOR_ID)
    private Long doctorId;

    @Column(name = PrescriptionNotesConstants.COL_PATIENT_ID)
    private String patientId;

    @Column(name = PrescriptionNotesConstants.COL_VISIT_ID)
    private Integer visitId;

    @Column(name = PrescriptionNotesConstants.COL_VISIT_TYPE)
    private String visitType;

    @Column(name = PrescriptionNotesConstants.COL_NOTE_ID)
    private Integer noteId;

    @Column(name = PrescriptionNotesConstants.COL_IsCurrentMedication)
    private Boolean isCurrentMedication;

    @Column(name = PrescriptionNotesConstants.COL_PRES_MED_NAME)
    private String medName;

    @Column(name = PrescriptionNotesConstants.COL_PRES_DOSE)
    private String dose;

    @Column(name = PrescriptionNotesConstants.COL_PRES_FREQUENCY)
    private String frequency;

    @Column(name = PrescriptionNotesConstants.COL_PRES_DURATION)
    private String duration;

    @Lob
    @Column(name = PrescriptionNotesConstants.COL_PRES_INSTRUCTIONS, columnDefinition = "TEXT")
    private String instructions;

    @Lob
    @Column(name = PrescriptionNotesConstants.COL_PRES_URL, columnDefinition = "TEXT")
    private String url;

    @Column(name = PrescriptionNotesConstants.COL_PRES_MEAL_TIMING)
    @JsonProperty(value = "medIntakeTiming")
    private String meanTime;

    @Column(name = PrescriptionNotesConstants.COL_PRES_ROUTE_OF_ADMINISTRATION)
    private String routeOfAdministration;

    @Column(name = EntityConst.COL_IS_ACTIVE)
    private Boolean isActive;

    @Column(name = EntityConst.COL_INACTIVATED_AT)
    private LocalDateTime inactivatedAt;

    @Column(name = EntityConst.COL_INACTIVATED_REASON)
    private String inactivatedReason;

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
        if (isActive == null) isActive = Boolean.TRUE;

    }

    @Override
    protected void onUpdate() {
        if (isActive == null) isActive = Boolean.TRUE;
    }

    @Override
    @JsonIgnore
    public List<AuditValue> getAuditData(PrescriptionDetailsEntity oldEntity) {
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
        return this.presscriptionId != null ? this.presscriptionId.toString() : null;
    }

    @Override
    public String getTableName() {
        return PrescriptionNotesConstants.TABLE_NAME;
    }

    @Override
    public PrescriptionDetailsEntity clone() {
        try {
            return (PrescriptionDetailsEntity) super.clone();
        } catch (CloneNotSupportedException e) {
            throw new AssertionError();
        }
    }
}

