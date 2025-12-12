package sentia.aryamba.clinic_mgmt.modules.configmgmt.services;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import sentia.aryamba.clinic_mgmt.core.exception.HttpError;
import sentia.aryamba.clinic_mgmt.core.exception.HttpException;
import sentia.aryamba.clinic_mgmt.i18n.AppMessageSource;
import sentia.aryamba.clinic_mgmt.i18n.MError;
import sentia.aryamba.clinic_mgmt.modules.configmgmt.constants.ConfigConst;
import sentia.aryamba.clinic_mgmt.modules.configmgmt.constants.ConfigDataType;
import sentia.aryamba.clinic_mgmt.modules.configmgmt.entity.ConfigEntity;
import sentia.aryamba.clinic_mgmt.modules.configmgmt.repos.ConfigRepo;

import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Service for creating, updating, and deleting facility-level configuration values.
 * All configurations are facility-specific - global configurations are not supported.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class UpsertConfigService {

    private final ConfigRepo configRepo;
    private final AppMessageSource ms;
    private static final ObjectMapper MAPPER = new ObjectMapper();

    // =====================================================
    // Core CRUD Operations
    // =====================================================

    /**
     * Save or update a configuration entity.
     * @param entity The configuration entity (facilityId is required)
     * @return The saved configuration entity
     * @throws IllegalArgumentException if facilityId is null
     */
    @Transactional
    public ConfigEntity save(ConfigEntity entity) {
        if (entity.getFacilityId() == null) {
            throw new IllegalArgumentException("facilityId is required for configuration");
        }
        
        boolean isEdit = entity.getConfigId() != null && configRepo.existsById(entity.getConfigId());

        // Check for duplicate key (only for new entities)
        if (!isEdit) {
            boolean exists = configRepo.existsByFacilityIdAndConfigKey(entity.getFacilityId(), entity.getConfigKey());
            if (exists) {
                throw HttpException.fromError(HttpError.conflict(
                        ms.get(MError.field_already_exists, "config_key")));
            }
        }

        return configRepo.save(entity);
    }

    /**
     * Create or update a configuration with simple API.
     */
    @Transactional
    public ConfigEntity upsert(Long facilityId, String configKey, String value, ConfigDataType dataType) {
        return upsert(facilityId, configKey, value, dataType, null);
    }

    /**
     * Create or update a configuration with group.
     */
    @Transactional
    public ConfigEntity upsert(Long facilityId, String configKey, String value, ConfigDataType dataType, String configGroup) {
        Optional<ConfigEntity> existing = findConfig(facilityId, configKey);

        ConfigEntity entity;
        if (existing.isPresent()) {
            entity = existing.get();
            entity.setConfigValue(value);
            entity.setDataType(dataType);
            if (configGroup != null) {
                entity.setConfigGroup(configGroup);
            }
        } else {
            entity = ConfigEntity.builder()
                    .facilityId(facilityId)
                    .configKey(configKey)
                    .configValue(value)
                    .dataType(dataType)
                    .configGroup(configGroup)
                    .build();
        }

        return configRepo.save(entity);
    }

    /**
     * Delete a configuration by ID.
     */
    @Transactional
    public void delete(Long id) {
        var entity = configRepo.findById(id)
                .orElseThrow(() -> HttpException.fromError(HttpError.notFound(
                        ms.get(MError.resource_not_found_details, "config", id))));
        configRepo.delete(entity);
    }

    /**
     * Delete a configuration by facility ID and config key.
     */
    @Transactional
    public void delete(Long facilityId, String configKey) {
        var entity = findConfig(facilityId, configKey)
                .orElseThrow(() -> HttpException.fromError(HttpError.notFound(
                        ms.get(MError.resource_not_found_details, "config", configKey))));
        configRepo.delete(entity);
    }

    // =====================================================
    // Type-Safe Value Setters
    // =====================================================

    /**
     * Set a string configuration value.
     */
    @Transactional
    public ConfigEntity setStringValue(Long facilityId, String configKey, String value) {
        String jsonValue = wrapSimpleValue(value);
        return upsert(facilityId, configKey, jsonValue, ConfigDataType.STRING);
    }

    /**
     * Set a string configuration value with group.
     */
    @Transactional
    public ConfigEntity setStringValue(Long facilityId, String configKey, String value, String configGroup) {
        String jsonValue = wrapSimpleValue(value);
        return upsert(facilityId, configKey, jsonValue, ConfigDataType.STRING, configGroup);
    }

    /**
     * Set a numeric configuration value.
     */
    @Transactional
    public ConfigEntity setNumberValue(Long facilityId, String configKey, Number value) {
        String jsonValue = wrapSimpleValue(value);
        return upsert(facilityId, configKey, jsonValue, ConfigDataType.NUMBER);
    }

    /**
     * Set a numeric configuration value with group.
     */
    @Transactional
    public ConfigEntity setNumberValue(Long facilityId, String configKey, Number value, String configGroup) {
        String jsonValue = wrapSimpleValue(value);
        return upsert(facilityId, configKey, jsonValue, ConfigDataType.NUMBER, configGroup);
    }

    /**
     * Set a boolean configuration value.
     */
    @Transactional
    public ConfigEntity setBooleanValue(Long facilityId, String configKey, Boolean value) {
        String jsonValue = wrapSimpleValue(value);
        return upsert(facilityId, configKey, jsonValue, ConfigDataType.BOOLEAN);
    }

    /**
     * Set a boolean configuration value with group.
     */
    @Transactional
    public ConfigEntity setBooleanValue(Long facilityId, String configKey, Boolean value, String configGroup) {
        String jsonValue = wrapSimpleValue(value);
        return upsert(facilityId, configKey, jsonValue, ConfigDataType.BOOLEAN, configGroup);
    }

    /**
     * Set a map configuration value.
     */
    @Transactional
    public ConfigEntity setMapValue(Long facilityId, String configKey, Map<String, Object> value) {
        try {
            String jsonValue = MAPPER.writeValueAsString(value);
            return upsert(facilityId, configKey, jsonValue, ConfigDataType.JSON);
        } catch (JsonProcessingException e) {
            throw new IllegalArgumentException("Failed to serialize map to JSON", e);
        }
    }

    /**
     * Set a map configuration value with group.
     */
    @Transactional
    public ConfigEntity setMapValue(Long facilityId, String configKey, Map<String, Object> value, String configGroup) {
        try {
            String jsonValue = MAPPER.writeValueAsString(value);
            return upsert(facilityId, configKey, jsonValue, ConfigDataType.JSON, configGroup);
        } catch (JsonProcessingException e) {
            throw new IllegalArgumentException("Failed to serialize map to JSON", e);
        }
    }

    /**
     * Set a list configuration value.
     */
    @Transactional
    public ConfigEntity setListValue(Long facilityId, String configKey, List<?> value) {
        try {
            String jsonValue = MAPPER.writeValueAsString(value);
            return upsert(facilityId, configKey, jsonValue, ConfigDataType.LIST);
        } catch (JsonProcessingException e) {
            throw new IllegalArgumentException("Failed to serialize list to JSON", e);
        }
    }

    /**
     * Set a list configuration value with group.
     */
    @Transactional
    public ConfigEntity setListValue(Long facilityId, String configKey, List<?> value, String configGroup) {
        try {
            String jsonValue = MAPPER.writeValueAsString(value);
            return upsert(facilityId, configKey, jsonValue, ConfigDataType.LIST, configGroup);
        } catch (JsonProcessingException e) {
            throw new IllegalArgumentException("Failed to serialize list to JSON", e);
        }
    }

    // =====================================================
    // Private Helper Methods
    // =====================================================

    /**
     * Find a configuration by facility ID and config key.
     * @param facilityId The facility ID (required, cannot be null)
     * @param configKey The configuration key
     * @return Optional containing the configuration entity if found
     * @throws IllegalArgumentException if facilityId is null
     */
    private Optional<ConfigEntity> findConfig(Long facilityId, String configKey) {
        if (facilityId == null) {
            throw new IllegalArgumentException("facilityId is required for configuration lookups");
        }
        return configRepo.findByFacilityIdAndConfigKey(facilityId, configKey);
    }

    /**
     * Wrap a simple value in the standard format {"value": <primitive>}
     */
    private String wrapSimpleValue(Object value) {
        try {
            Map<String, Object> wrapper = Map.of(ConfigConst.JSON_VALUE_KEY, value);
            return MAPPER.writeValueAsString(wrapper);
        } catch (JsonProcessingException e) {
            throw new IllegalArgumentException("Failed to serialize value to JSON", e);
        }
    }
}
