package sentia.aryamba.clinic_mgmt.modules.patientreports.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;
import sentia.aryamba.clinic_mgmt.constants.DBConstants;
import sentia.aryamba.clinic_mgmt.constants.EntityConst;
import sentia.aryamba.clinic_mgmt.modules.audit.AuditTrackable;
import sentia.aryamba.clinic_mgmt.modules.audit.AuditUtils;
import sentia.aryamba.clinic_mgmt.modules.audit.AuditValue;
import sentia.aryamba.clinic_mgmt.modules.commons.entities.AuditableActivatableEntity;
import sentia.aryamba.clinic_mgmt.modules.commons.entities.AuditableEntity;
import sentia.aryamba.clinic_mgmt.modules.patientreports.constants.PatientUploadedReportConstants;

import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter

@Entity
@Table(name = PatientUploadedReportConstants.TABLE_NAME)
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PatientUploadedReport  implements AuditTrackable<PatientUploadedReport>, Cloneable{

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = PatientUploadedReportConstants.COL_ID)
    private Long patientUploadedReportId;

    @Column(name = PatientUploadedReportConstants.COL_APPOINTMENT_ID)
    private Long appointmentId;

    @Column(name = PatientUploadedReportConstants.COL_BRANCH_ID, nullable = false)
    private Long branchId;

    @Column(name = PatientUploadedReportConstants.COL_PATIENT_ID)
    private String patientId;

    @Column(name = PatientUploadedReportConstants.COL_VISIT_ID)
    private Long visitId;

    @Column(name = PatientUploadedReportConstants.COL_REVIEWED_BY_DOCTOR_ID)
    private Long doctorId;

    @Column(name = PatientUploadedReportConstants.COL_VISIT_TYPE)
    private String  visitType;

    @Column(name = PatientUploadedReportConstants.COL_REPORT_TYPE)
    private String  reportType;

    @Column(name = PatientUploadedReportConstants.COL_REPORT_NAME)
    private String  reportName;

    @Column(name = PatientUploadedReportConstants.COL_REPORT_URL)
    private String  reportUrl;

    @Column(name = PatientUploadedReportConstants.COL_REPORT_DONE_AT)
    private LocalDateTime reportDoneAt;

    @Column(name = PatientUploadedReportConstants.COL_REPORT_DONE_LOCATION)
    private String reportDoneLocation;

    @Column(name = PatientUploadedReportConstants.COL_REPOT_FACILITYNAME)
    private String  reportDoneFacilityName;

    @Column(name = PatientUploadedReportConstants.COL_REVIEWED_AT)
    private LocalDateTime  reviewedAt;

    @Column(name = PatientUploadedReportConstants.COL_DESCRIPTION)
    private String description;

    @Column(name = PatientUploadedReportConstants.COL_DOCTOR_COMMENTS)
    private String  doctorComments;

    @Column(name = PatientUploadedReportConstants.COL_REPORT_ORIGINAL_NAME)
    private String  reportOriginalName;

    @Column(name = EntityConst.COL_CREATED_BY)
    private String createdBy;

    /*@Column(name = EntityConst.COL_CREATED_BY_USERNAME, length = EntityConst.AUDIT_USERNAME_MAX_LEN)
    private String createdByUsername;*/

    @Column(name = EntityConst.COL_IS_ACTIVE)
    private Boolean isActive;

    @Column(name = EntityConst.COL_ACTIVATED_AT)
    private LocalDateTime activatedAt;

    @Column(name = EntityConst.COL_INACTIVATED_AT)
    private LocalDateTime inactivatedAt;

    @Column(name = EntityConst.COL_INACTIVATED_REASON, length = EntityConst.INACTIVE_REASON_MAX_LEN)
    private String inactivatedReason;

    @Column(name = EntityConst.COL_UPDATED_BY)
    private String updatedBy;

    @Column(name = DBConstants.BasicDateColumns.CREATED_DATE)
    private LocalDateTime createdAt;

    /*@Column(name = EntityConst.COL_CREATED_BY_USERNAME, length = EntityConst.AUDIT_USERNAME_MAX_LEN)
    private String createdByUsername;*/

    @Column(name = DBConstants.BasicDateColumns.UPDATED_DATE)
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        if (isActive == null) isActive = Boolean.TRUE;
        if (createdAt == null) createdAt = LocalDateTime.now();
        if (updatedAt == null) updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        if (isActive == null) isActive = Boolean.TRUE;
        updatedAt = LocalDateTime.now();
    }


    @Override
    public List<AuditValue> getAuditData(PatientUploadedReport oldEntity) {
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
        return this.patientUploadedReportId.toString();
    }

    @Override
    public String getTableName() {
        return PatientUploadedReportConstants.TABLE_NAME;
    }

    @Override
    public PatientUploadedReport clone() {
        try {
            return (PatientUploadedReport) super.clone();
        } catch (CloneNotSupportedException e) {
            throw new AssertionError();
        }
    }

}
