package sentia.aryamba.clinic_mgmt.modules.facilityconfig.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import sentia.aryamba.clinic_mgmt.modules.audit.AuditTrackable;
import sentia.aryamba.clinic_mgmt.modules.audit.AuditUtils;
import sentia.aryamba.clinic_mgmt.modules.audit.AuditValue;
import sentia.aryamba.clinic_mgmt.modules.commons.entities.AuditableEntity;
import sentia.aryamba.clinic_mgmt.modules.facilityconfig.constants.FacilityConfigConst;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import sentia.aryamba.clinic_mgmt.modules.commons.conveters.MapStringObjectJsonConverter;

@Entity
@Table(name = FacilityConfigConst.TBL_FACILITY_CONFIG)
@Data
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
public class FacilityConfigEntity extends AuditableEntity implements AuditTrackable<FacilityConfigEntity>, Cloneable {

    @Id
    @Column(name = FacilityConfigConst.COL_CONFIG_ID, length = 50, nullable = false)
    private String configId;

    @Column(name = FacilityConfigConst.COL_FACILITY_ID, nullable = false)
    private Long facilityId;

    @Lob
    @Column(name = FacilityConfigConst.COL_DATA, nullable = false)
    @Convert(converter = MapStringObjectJsonConverter.class)
    private Map<String, Object> data;

    @PostLoad
    protected void onLoad() {
        if (data == null) {
            data = new HashMap<>();
        }
    }

    @PrePersist
    protected void onCreate() {
        super.onCreate();
        if (data == null) {
            data = new HashMap<>();
        }
    }

    @Override
    @JsonIgnore
    public List<AuditValue> getAuditData(FacilityConfigEntity oldEntity) {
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
        return this.configId == null ? null : this.configId;
    }

    @Override
    @JsonIgnore
    public String getTableName() {
        return FacilityConfigConst.TBL_FACILITY_CONFIG;
    }

    @Override
    public FacilityConfigEntity clone() {
        try {
            return (FacilityConfigEntity) super.clone();
        } catch (CloneNotSupportedException e) {
            throw new AssertionError(e);
        }
    }
}
