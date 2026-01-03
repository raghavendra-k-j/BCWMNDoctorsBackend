package sentia.aryamba.clinic_mgmt.modules.configmgmt.services;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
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
 * Service for querying facility-level configuration values.
 * Provides type-safe helper methods for retrieving configuration values.
 * All configurations are facility-specific - global configurations are not supported.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class ConfigService {

    private final ConfigRepo configRepo;
    private final AppMessageSource ms;
    private static final ObjectMapper MAPPER = new ObjectMapper();

    /**
     * Get a configuration entity by facility ID and config key.
     * @param facilityId The facility ID (required, cannot be null)
     * @param configKey The configuration key
     * @return Optional containing the configuration entity if found
     * @throws IllegalArgumentException if facilityId is null
     */
    public Optional<ConfigEntity> getConfig(Long facilityId, String configKey) {
        if (facilityId == null) {
            throw new IllegalArgumentException("facilityId is required for configuration lookups");
        }
        return configRepo.findByFacilityIdAndConfigKey(facilityId, configKey);
    }

    /**
     * Get a configuration entity, throwing an exception if not found.
     * @param facilityId The facility ID (required, cannot be null)
     * @param configKey The configuration key
     * @return The configuration entity
     * @throws HttpException if configuration not found
     * @throws IllegalArgumentException if facilityId is null
     */
    public ConfigEntity getConfigOrThrow(Long facilityId, String configKey) {
        return getConfig(facilityId, configKey).orElseThrow(() -> HttpException.fromError(HttpError.notFound(ms.get(MError.resource_not_found_details, "config", configKey))));
    }

    /**
     * Get all configurations for a facility.
     * @param facilityId The facility ID (required, cannot be null)
     * @return List of configuration entities for the facility
     * @throws IllegalArgumentException if facilityId is null
     */
    public List<ConfigEntity> getConfigsByFacility(Long facilityId) {
        if (facilityId == null) {
            throw new IllegalArgumentException("facilityId is required for configuration lookups");
        }
        return configRepo.findByFacilityId(facilityId);
    }

    /**
     * Get all configurations for a facility grouped by configGroup.
     * @param facilityId The facility ID (required, cannot be null)
     * @param configGroup The configuration group
     * @return List of configuration entities matching the facility and group
     * @throws IllegalArgumentException if facilityId is null
     */
    public List<ConfigEntity> getConfigsByFacilityAndGroup(Long facilityId, String configGroup) {
        if (facilityId == null) {
            throw new IllegalArgumentException("facilityId is required for configuration lookups");
        }
        return configRepo.findByFacilityIdAndConfigGroup(facilityId, configGroup);
    }

    /**
     * Get configuration value as String.
     */
    public Optional<String> getStringValue(Long facilityId, String configKey) {
        return getConfig(facilityId, configKey).flatMap(this::extractStringValue);
    }

    /**
     * Get configuration value as String with default fallback.
     */
    public String getStringValue(Long facilityId, String configKey, String defaultValue) {
        return getStringValue(facilityId, configKey).orElse(defaultValue);
    }

    /**
     * Get configuration value as Integer.
     */
    public Optional<Integer> getIntegerValue(Long facilityId, String configKey) {
        return getConfig(facilityId, configKey).flatMap(this::extractIntegerValue);
    }

    /**
     * Get configuration value as Integer with default fallback.
     */
    public Integer getIntegerValue(Long facilityId, String configKey, Integer defaultValue) {
        return getIntegerValue(facilityId, configKey).orElse(defaultValue);
    }

    /**
     * Get configuration value as Long.
     */
    public Optional<Long> getLongValue(Long facilityId, String configKey) {
        return getConfig(facilityId, configKey).flatMap(this::extractLongValue);
    }

    /**
     * Get configuration value as Long with default fallback.
     */
    public Long getLongValue(Long facilityId, String configKey, Long defaultValue) {
        return getLongValue(facilityId, configKey).orElse(defaultValue);
    }

    /**
     * Get configuration value as Boolean.
     */
    public Optional<Boolean> getBooleanValue(Long facilityId, String configKey) {
        return getConfig(facilityId, configKey).flatMap(this::extractBooleanValue);
    }

    /**
     * Get configuration value as Boolean with default fallback.
     */
    public Boolean getBooleanValue(Long facilityId, String configKey, Boolean defaultValue) {
        return getBooleanValue(facilityId, configKey).orElse(defaultValue);
    }

    /**
     * Get configuration value as Map.
     */
    public Optional<Map<String, Object>> getMap(Long facilityId, String configKey) {
        return getConfig(facilityId, configKey).flatMap(this::extractMapValue);
    }

    /**
     * Get configuration value as List.
     */
    public Optional<List<Object>> getList(Long facilityId, String configKey) {
        return getConfig(facilityId, configKey).flatMap(this::extractListValue);
    }


    // =====================================================
    // Static Utility Methods for Map Value Parsing
    // =====================================================

    /**
     * Safely parses an integer value from an Object with a default fallback.
     * Useful when extracting values from map-based configurations.
     *
     * @param value The object to parse (can be null, Number, or String)
     * @param defaultValue The default value if parsing fails
     * @return The parsed integer or defaultValue
     */
    public static int parseIntOrDefault(Object value, int defaultValue) {
        if (value == null) {
            return defaultValue;
        }
        try {
            if (value instanceof Number) {
                return ((Number) value).intValue();
            }
            return Integer.parseInt(value.toString());
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }

    /**
     * Safely parses a long value from an Object with a default fallback.
     * Useful when extracting values from map-based configurations.
     *
     * @param value The object to parse (can be null, Number, or String)
     * @param defaultValue The default value if parsing fails
     * @return The parsed long or defaultValue
     */
    public static long parseLongOrDefault(Object value, long defaultValue) {
        if (value == null) {
            return defaultValue;
        }
        try {
            if (value instanceof Number) {
                return ((Number) value).longValue();
            }
            return Long.parseLong(value.toString());
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }

    /**
     * Safely parses a boolean value from an Object with a default fallback.
     * Useful when extracting values from map-based configurations.
     *
     * @param value The object to parse (can be null, Boolean, or String)
     * @param defaultValue The default value if parsing fails
     * @return The parsed boolean or defaultValue
     */
    public static boolean parseBooleanOrDefault(Object value, boolean defaultValue) {
        if (value == null) {
            return defaultValue;
        }
        if (value instanceof Boolean) {
            return (Boolean) value;
        }
        String str = value.toString().toLowerCase();
        if ("true".equals(str)) {
            return true;
        } else if ("false".equals(str)) {
            return false;
        }
        return defaultValue;
    }

    // =====================================================
    // Private Extraction Methods
    // =====================================================

    private Optional<String> extractStringValue(ConfigEntity entity) {
        if (entity.getConfigValue() == null || entity.getConfigValue().isBlank()) {
            return Optional.empty();
        }
        try {
            Object value = extractValue(entity);
            return value != null ? Optional.of(String.valueOf(value)) : Optional.empty();
        } catch (Exception e) {
            log.warn("Failed to extract string value for key: {}", entity.getConfigKey(), e);
            return Optional.empty();
        }
    }

    private Optional<Integer> extractIntegerValue(ConfigEntity entity) {
        if (entity.getConfigValue() == null || entity.getConfigValue().isBlank()) {
            return Optional.empty();
        }
        try {
            Object value = extractValue(entity);
            if (value == null) return Optional.empty();
            if (value instanceof Number) {
                return Optional.of(((Number) value).intValue());
            }
            return Optional.of(Integer.parseInt(String.valueOf(value)));
        } catch (Exception e) {
            log.warn("Failed to extract integer value for key: {}", entity.getConfigKey(), e);
            return Optional.empty();
        }
    }

    private Optional<Long> extractLongValue(ConfigEntity entity) {
        if (entity.getConfigValue() == null || entity.getConfigValue().isBlank()) {
            return Optional.empty();
        }
        try {
            Object value = extractValue(entity);
            if (value == null) return Optional.empty();
            if (value instanceof Number) {
                return Optional.of(((Number) value).longValue());
            }
            return Optional.of(Long.parseLong(String.valueOf(value)));
        } catch (Exception e) {
            log.warn("Failed to extract long value for key: {}", entity.getConfigKey(), e);
            return Optional.empty();
        }
    }

    private Optional<Boolean> extractBooleanValue(ConfigEntity entity) {
        if (entity.getConfigValue() == null || entity.getConfigValue().isBlank()) {
            return Optional.empty();
        }
        try {
            Object value = extractValue(entity);
            if (value == null) return Optional.empty();
            if (value instanceof Boolean) {
                return Optional.of((Boolean) value);
            }
            return Optional.of(Boolean.parseBoolean(String.valueOf(value)));
        } catch (Exception e) {
            log.warn("Failed to extract boolean value for key: {}", entity.getConfigKey(), e);
            return Optional.empty();
        }
    }

    @SuppressWarnings("unchecked")
    private Optional<Map<String, Object>> extractMapValue(ConfigEntity entity) {
        if (entity.getConfigValue() == null || entity.getConfigValue().isBlank()) {
            return Optional.empty();
        }
        try {
            // For JSON type, the value is stored as-is
            if (entity.getDataType() == ConfigDataType.JSON) {
                return Optional.of(MAPPER.readValue(entity.getConfigValue(), new TypeReference<Map<String, Object>>() {
                }));
            }
            // For other types, extract from the wrapper
            Map<String, Object> wrapper = MAPPER.readValue(entity.getConfigValue(), new TypeReference<Map<String, Object>>() {
            });
            Object value = wrapper.get(ConfigConst.JSON_VALUE_KEY);
            if (value instanceof Map) {
                return Optional.of((Map<String, Object>) value);
            }
            return Optional.empty();
        } catch (Exception e) {
            log.warn("Failed to extract map value for key: {}", entity.getConfigKey(), e);
            return Optional.empty();
        }
    }

    @SuppressWarnings("unchecked")
    private Optional<List<Object>> extractListValue(ConfigEntity entity) {
        if (entity.getConfigValue() == null || entity.getConfigValue().isBlank()) {
            return Optional.empty();
        }
        try {
            // For LIST type, the value is stored as-is
            if (entity.getDataType() == ConfigDataType.LIST) {
                return Optional.of(MAPPER.readValue(entity.getConfigValue(), new TypeReference<List<Object>>() {
                }));
            }
            // For other types, extract from the wrapper
            Map<String, Object> wrapper = MAPPER.readValue(entity.getConfigValue(), new TypeReference<Map<String, Object>>() {
            });
            Object value = wrapper.get(ConfigConst.JSON_VALUE_KEY);
            if (value instanceof List) {
                return Optional.of((List<Object>) value);
            }
            return Optional.empty();
        } catch (Exception e) {
            log.warn("Failed to extract list value for key: {}", entity.getConfigKey(), e);
            return Optional.empty();
        }
    }

    /**
     * Extract the value from simple type storage format {"value": <primitive>}
     */
    private Object extractValue(ConfigEntity entity) throws Exception {
        // For JSON or LIST types, return the raw parsed value
        if (entity.getDataType() == ConfigDataType.JSON || entity.getDataType() == ConfigDataType.LIST) {
            return MAPPER.readValue(entity.getConfigValue(), Object.class);
        }

        // For simple types (STRING, NUMBER, BOOLEAN), extract from {"value": ...}
        Map<String, Object> wrapper = MAPPER.readValue(entity.getConfigValue(), new TypeReference<Map<String, Object>>() {
        });
        return wrapper.get(ConfigConst.JSON_VALUE_KEY);
    }
}
