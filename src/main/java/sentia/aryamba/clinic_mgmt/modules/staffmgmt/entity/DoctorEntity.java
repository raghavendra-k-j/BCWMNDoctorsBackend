package sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import sentia.aryamba.clinic_mgmt.constants.EntityConst;
import sentia.aryamba.clinic_mgmt.modules.audit.AuditTrackable;
import sentia.aryamba.clinic_mgmt.modules.audit.AuditUtils;
import sentia.aryamba.clinic_mgmt.modules.audit.AuditValue;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.constants.DoctorConst;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = DoctorConst.TBL_DOCTOR)
@Data
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
public class DoctorEntity implements AuditTrackable<DoctorEntity>, Cloneable {

    @Id
    @Column(name = DoctorConst.COL_DOCTOR_ID)
    private Long staffId;

    @Column(name = DoctorConst.COL_SPECIALITY)
    private String speciality;

    @Column(name = DoctorConst.COL_QUALIFICATION)
    private String qualification;

    @Column(name = DoctorConst.COL_REGISTRATION_NO)
    private String registrationNo;

    @Column(name = DoctorConst.COL_REGISTRATION_CERTIFICATE_URL)
    private String registrationCertificateUrl;

    @Column(name = DoctorConst.COL_CAREER_START_DATE)
    private LocalDate careerStartDate;

    @Column(name = DoctorConst.COL_FACILITY_JOIN__DATE)
    private LocalDate facilityJoinDate;

    @Column(name = DoctorConst.COL_YEARS_OF_EXPERIENCE)
    private Integer yearsOfExperience;

    @Column(name = DoctorConst.COL_DIGITAL_SIGNATURE_URL)
    private String digitalSignatureUrl;

    @Column(name = DoctorConst.COL_DOCTOR_PROFILE_COMPLETED)
    protected Boolean doctorProfileCompleted;

    @Column(name = DoctorConst.COL_DOCTOR_PROFILE_SETUP_SKIPPED_AT)
    protected LocalDateTime doctorProfileSetupSkippedAt;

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
        if (facilityJoinDate == null) facilityJoinDate = LocalDate.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }


    @Override
    @JsonIgnore
    public List<AuditValue> getAuditData(DoctorEntity oldEntity) {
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
        return staffId.toString();
    }

    @Override
    @JsonIgnore
    public String getTableName() {
        return DoctorConst.TBL_DOCTOR;
    }

    @Override
    public DoctorEntity clone() {
        try {
            return (DoctorEntity) super.clone();
        } catch (CloneNotSupportedException e) {
            throw new AssertionError("Clone not supported", e);
        }
    }
}
