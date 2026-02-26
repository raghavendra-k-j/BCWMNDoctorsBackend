package sentia.aryamba.clinic_mgmt.modules.patientmgmt.entities;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import sentia.aryamba.clinic_mgmt.constants.DBConstants;
import sentia.aryamba.clinic_mgmt.constants.EntityConst;
import sentia.aryamba.clinic_mgmt.modules.audit.AuditTrackable;
import sentia.aryamba.clinic_mgmt.modules.audit.AuditUtils;
import sentia.aryamba.clinic_mgmt.modules.audit.AuditValue;
import sentia.aryamba.clinic_mgmt.modules.commons.entities.AuditableEntity;
import sentia.aryamba.clinic_mgmt.modules.doctor_availability.converter.BreakSlotConverter;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.constants.PatientConst;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.constants.ObstetricHistoryConstants;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.converter.FetusDetailsConverter;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.converter.RiskConverter;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.dto.FetusDTO;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.dto.RiskDTO;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Year;
import java.util.List;

@Entity
@Table(name = ObstetricHistoryConstants.TABLE_NAME)
@Data
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
public class ObstetricHistoryEntity extends AuditableEntity implements AuditTrackable<ObstetricHistoryEntity>, Cloneable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = ObstetricHistoryConstants.COL_OBSTETRIC_HISTORY_ID)
    private Integer obstetricHistoryId;

    @Column(name = ObstetricHistoryConstants.COL_BRANCH_ID)
    private Long branchId;

    @Column(name = ObstetricHistoryConstants.COL_PATIENT_ID)
    private String patientId;

    @Column(name = ObstetricHistoryConstants.COL_OHIS_PREGNANCY_NO)
    private Integer pregnancyNo;

    @Column(name = ObstetricHistoryConstants.COL_OHIS_PREGNANCY_YEAR)
    private Year pregnancyYear;

    @Column(name = ObstetricHistoryConstants.COL_OHIS_PREGNANCY_OUTCOME)
    private String pregnancyOutcome;

    @Column(name = ObstetricHistoryConstants.COL_OHIS_GESTATIONAL_AGE)
    private String gestationalAge;

    @Column(name = ObstetricHistoryConstants.COL_OHIS_MODE_OF_DELIVERY)
    private String modeOfDelivery;

    @Column(name = ObstetricHistoryConstants.COL_OHIS_BABY_GENDER)
    private String babyGender;

    @Column(name = ObstetricHistoryConstants.COL_OHIS_BABY_WEIGHT)
    private String babyWeight;

    @Convert(converter = RiskConverter.class)
    @Column(name = ObstetricHistoryConstants.COL_OHIS_RISKS, columnDefinition = "JSON" , length = 255)
    private List<RiskDTO> risks;

    @Column(name = ObstetricHistoryConstants.COL_OHIS_REMARKS)
    private String remarks;

    @Column(name = ObstetricHistoryConstants.COL_OHIS_CONCEPTION_MODE)
    private String conceptionMode;

    @Column(name = ObstetricHistoryConstants.COL_OHIS_FETUS_COUNT)
    private Integer fetusCount;

    @Convert(converter = FetusDetailsConverter.class)
    @Column(name = ObstetricHistoryConstants.COL_OHIS_FETUS_DETAILS, columnDefinition = "JSON" , length = 255)
    private List<FetusDTO> fetusDetails;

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

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    @Override
    @JsonIgnore
    public List<AuditValue> getAuditData(ObstetricHistoryEntity oldEntity) {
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
        return patientId.toString();
    }

    @Override
    @JsonIgnore
    public String getTableName() {
        return ObstetricHistoryConstants.TABLE_NAME;
    }

    @Override
    public ObstetricHistoryEntity clone() {
        try {
            return (ObstetricHistoryEntity) super.clone();
        } catch (CloneNotSupportedException e) {
            throw new AssertionError("Clone not supported", e);
        }
    }
}
