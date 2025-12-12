package sentia.aryamba.clinic_mgmt.modules.configmgmt.entity;

import java.time.LocalDateTime;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.persistence.Column;
import jakarta.persistence.Convert;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Lob;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import sentia.aryamba.clinic_mgmt.modules.audit.AuditTrackable;
import sentia.aryamba.clinic_mgmt.modules.audit.AuditUtils;
import sentia.aryamba.clinic_mgmt.modules.audit.AuditValue;
import sentia.aryamba.clinic_mgmt.modules.configmgmt.constants.ConfigConst;
import sentia.aryamba.clinic_mgmt.modules.configmgmt.constants.ConfigDataType;
import sentia.aryamba.clinic_mgmt.modules.configmgmt.constants.ConfigDataTypeConverter;

/**
 * Entity for storing configuration key-value pairs per facility.
 * All configurations are facility-level. Configuration values are stored in JSON format.
 */
@Entity
@Table(name = ConfigConst.TBL_CONFIG)
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ConfigEntity implements AuditTrackable<ConfigEntity>, Cloneable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = ConfigConst.COL_CONFIG_ID)
    private Long configId;

    /**
     * Facility ID this configuration belongs to.
     * This is a required field - all configurations must belong to a facility.
     */
    @Column(name = ConfigConst.COL_FACILITY_ID)
    private Long facilityId;

    /**
     * Unique configuration key (per facility).
     */
    @Column(name = ConfigConst.COL_CONFIG_KEY)
    private String configKey;

    /**
     * Configuration value stored as JSON string.
     * For simple values: {"value": <primitive>}
     * For complex values: full JSON object or array
     */
    @Lob
    @Column(name = ConfigConst.COL_CONFIG_VALUE, columnDefinition = "LONGTEXT")
    private String configValue;

    /**
     * Data type of the configuration value.
     */
    @Column(name = ConfigConst.COL_DATA_TYPE)
    @Convert(converter = ConfigDataTypeConverter.class)
    private ConfigDataType dataType;

    /**
     * Group name for organizing configs in UI.
     */
    @Column(name = ConfigConst.COL_CONFIG_GROUP)
    private String configGroup;

    /**
     * Last updated timestamp.
     */
    @Column(name = ConfigConst.COL_UPDATED_AT)
    private LocalDateTime updatedAt;

    @PrePersist
    @PreUpdate
    protected void onSave() {
        this.updatedAt = LocalDateTime.now();
    }

   

    @Override
    @JsonIgnore
    public List<AuditValue> getAuditData(ConfigEntity oldEntity) {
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
        return String.valueOf(this.configId);
    }

    @Override
    @JsonIgnore
    public String getTableName() {
        return ConfigConst.TBL_CONFIG;
    }

    @Override
    public ConfigEntity clone() {
        try {
            return (ConfigEntity) super.clone();
        } catch (CloneNotSupportedException e) {
            throw new AssertionError(e);
        }
    }
}
