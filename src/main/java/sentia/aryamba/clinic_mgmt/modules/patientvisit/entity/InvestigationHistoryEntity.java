package sentia.aryamba.clinic_mgmt.modules.patientvisit.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;
import sentia.aryamba.clinic_mgmt.constants.EntityConst;
import sentia.aryamba.clinic_mgmt.modules.audit.AuditTrackable;
import sentia.aryamba.clinic_mgmt.modules.audit.AuditUtils;
import sentia.aryamba.clinic_mgmt.modules.audit.AuditValue;
import sentia.aryamba.clinic_mgmt.modules.commons.entities.AuditableEntity;
import sentia.aryamba.clinic_mgmt.modules.patientvisit.constants.InvestigationHistoryConstants;

import java.time.LocalDateTime;
import java.util.List;


@EqualsAndHashCode(callSuper = true)
@Entity
@Table(name = InvestigationHistoryConstants.TABLE_NAME)
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class InvestigationHistoryEntity extends AuditableEntity
        implements AuditTrackable<InvestigationHistoryEntity>, Cloneable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = InvestigationHistoryConstants.COL_INVH_ID)
    private Integer investigationId;

    @Column(name = InvestigationHistoryConstants.COL_BRANCH_ID)
    private Long branchId;

    @Column(name = InvestigationHistoryConstants.COL_DOCTOR_ID)
    private Long doctorId;

    @Column(name = InvestigationHistoryConstants.COL_PATIENT_ID)
    private String patientId;

    @Column(name = InvestigationHistoryConstants.COL_VISIT_ID)
    private Integer visitId;

    @Column(name = InvestigationHistoryConstants.COL_VISIT_TYPE)
    private String visitType;

    @Column(name = InvestigationHistoryConstants.COL_NOTE_ID)
    private Integer noteId;

    @Column(name = InvestigationHistoryConstants.COL_INVH_PRESCRIBED_AT)
    private LocalDateTime prescribedAt;

    @Lob
    @Column(name = InvestigationHistoryConstants.COL_INVH_TEST, columnDefinition = "TEXT")
    private String test;

    @Lob
    @Column(name = InvestigationHistoryConstants.COL_INVH_SCANS, columnDefinition = "TEXT")
    private String scans;

    @Lob
    @Column(name = InvestigationHistoryConstants.COL_INVH_DOCTOR_PRES_URL, columnDefinition = "TEXT")
    private String doctorPresUrl;

    @Column(name = InvestigationHistoryConstants.COL_INVH_TEST_UPDATED_STATUS)
    private String testUpdatedStatus;

    @Column(name = InvestigationHistoryConstants.COL_INVH_SCAN_UPDATED_STATUS)
    private String scanUpdatedStatus;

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
    public List<AuditValue> getAuditData(InvestigationHistoryEntity oldEntity) {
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
        return this.investigationId != null ? this.investigationId.toString() : null;
    }

    @Override
    public String getTableName() {
        return InvestigationHistoryConstants.TABLE_NAME;
    }

    @Override
    public InvestigationHistoryEntity clone() {
        try {
            return (InvestigationHistoryEntity) super.clone();
        } catch (CloneNotSupportedException e) {
            throw new AssertionError();
        }
    }
}

