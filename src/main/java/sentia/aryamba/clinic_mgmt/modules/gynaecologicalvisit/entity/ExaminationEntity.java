package sentia.aryamba.clinic_mgmt.modules.gynaecologicalvisit.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import sentia.aryamba.clinic_mgmt.modules.audit.AuditTrackable;
import sentia.aryamba.clinic_mgmt.modules.audit.AuditUtils;
import sentia.aryamba.clinic_mgmt.modules.audit.AuditValue;
import sentia.aryamba.clinic_mgmt.modules.commons.entities.AuditableEntity;
import sentia.aryamba.clinic_mgmt.modules.gynaecologicalvisit.constants.ExaminationConstants;
import sentia.aryamba.clinic_mgmt.modules.patientvisit.constants.VisitHistoryConstants;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = ExaminationConstants.TABLE)
@Getter
@Setter
public class ExaminationEntity  extends AuditableEntity
        implements AuditTrackable<ExaminationEntity>, Cloneable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = ExaminationConstants.ID)
    private Long visitExaminationId;

    @Column(name = ExaminationConstants.COL_VISIT_ID)
    private Integer visitId;

    @Column(name = ExaminationConstants.COL_VISIT_TYPE)
    private String  visitType;

    @Column(name = ExaminationConstants.COL_PATIENT_ID)
    private String patientId;

    @Column(name = ExaminationConstants.COL_HEIGHT)
    private BigDecimal examHeight;

    @Column(name = ExaminationConstants.COL_WEIGHT)
    private BigDecimal examWeight;

    @Column(name = ExaminationConstants.COL_BMI)
    private BigDecimal examBmi;

    @Column(name = ExaminationConstants.COL_PULSE)
    private Integer examPulse;

    @Column(name = ExaminationConstants.COL_BP_SYS)
    private Integer examBpSystolic;

    @Column(name = ExaminationConstants.COL_BP_DIA)
    private Integer examBpDiastolic;

    @Column(name = ExaminationConstants.COL_PALLOR)
    private String pallor;
    @Column(name = ExaminationConstants.COL_THYROID)
    private String thyroid;
    @Column(name = ExaminationConstants.COL_CVS)
    private String cvs;
    @Column(name = ExaminationConstants.COL_BREASTS)
    private String breats;
    @Column(name = ExaminationConstants.COL_RESPIRATORY_SYSTEM)
    private String respiratorySystem;
    @Column(name = ExaminationConstants.COL_PER_ABDOMEN)
    private String perAbdomen;
    @Column(name = ExaminationConstants.COL_VAGINA_VULVA)
    private String vaginaVulva;
    @Column(name = ExaminationConstants.COL_CERVIX)
    private String cervix;
    @Column(name = ExaminationConstants.COL_UTERUS)
    private String uterus;
    @Column(name = ExaminationConstants.COL_ADNEXA)
    private String adnexa;

    private Long createdBy;
    private LocalDateTime createdAt;
    private Long updatedBy;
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
    public List<AuditValue> getAuditData(ExaminationEntity oldEntity) {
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
        return this.visitExaminationId != null ? this.visitExaminationId.toString() : null;
    }

    @Override
    public String getTableName() {
        return VisitHistoryConstants.TABLE_NAME;
    }

    @Override
    public ExaminationEntity clone() {
        try {
            return (ExaminationEntity) super.clone();
        } catch (CloneNotSupportedException e) {
            throw new AssertionError();
        }
    }
}
