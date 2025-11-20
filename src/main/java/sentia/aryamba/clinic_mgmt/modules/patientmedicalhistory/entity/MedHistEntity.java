package sentia.aryamba.clinic_mgmt.modules.patientmedicalhistory.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import sentia.aryamba.clinic_mgmt.constants.DBConstants;
import sentia.aryamba.clinic_mgmt.modules.audit.AuditTrackable;
import sentia.aryamba.clinic_mgmt.modules.audit.AuditUtils;
import sentia.aryamba.clinic_mgmt.modules.audit.AuditValue;
import sentia.aryamba.clinic_mgmt.modules.commons.entities.AuditableActivatableEntity;
import sentia.aryamba.clinic_mgmt.modules.commons.entities.AuditableEntity;
import sentia.aryamba.clinic_mgmt.modules.commons.entities.TimestampEntity;
import sentia.aryamba.clinic_mgmt.modules.patientmedicalhistory.constants.MedHistoryConstants;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.constants.RoleConst;

import java.util.List;


@EqualsAndHashCode(callSuper = true)
@Entity
@Table(name = MedHistoryConstants.TBL_MEDHIST)
@Data
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
public class MedHistEntity extends AuditableEntity implements AuditTrackable<MedHistEntity>, Cloneable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = MedHistoryConstants.AUTO_ID)
    private Long Id;
    @Column(name = MedHistoryConstants.FACILITY_ID)
    private Long facilityId;
    @Column(name = MedHistoryConstants.BRANCH_ID)
    private Long branchId;
    @Column(name = MedHistoryConstants.MED_WOMANID)
    private String medWomanid;
    @Lob
    @Column(name = MedHistoryConstants.MED_PASTHISTORY)
    private String medPasthistory;
    @Lob
    @Column(name = MedHistoryConstants.MED_PERSONALHISTORY)
    private String medPersonalhistory;
    @Lob
    @Column(name = MedHistoryConstants.MED_FAMILYHISTORY)
    private String medFamilyhistory;
    @Lob
    @Column(name = MedHistoryConstants.MED_PRESENTMEDICATION)
    private String medPresentmedication;


    @PrePersist
    protected void onCreate() {
        super.onCreate();
        // if (isDefault == null) isDefault = Boolean.FALSE;
    }

    @Override
    public List<AuditValue> getAuditData(MedHistEntity oldEntity) {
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
        return this.Id.toString();
    }

    @Override
    @JsonIgnore
    public String getTableName() {
        return MedHistoryConstants.TBL_MEDHIST;
    }

    @Override
    public MedHistEntity clone() {
        try {
            return (MedHistEntity) super.clone();
        } catch (CloneNotSupportedException e) {
            throw new AssertionError();
        }
    }


}
