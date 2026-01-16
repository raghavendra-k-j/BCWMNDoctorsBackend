package sentia.aryamba.clinic_mgmt.controllers;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import sentia.aryamba.clinic_mgmt.modules.configmgmt.constants.ConfigDataType;
import sentia.aryamba.clinic_mgmt.modules.configmgmt.entity.ConfigEntity;
import sentia.aryamba.clinic_mgmt.modules.configmgmt.models.ConfigItem;
import sentia.aryamba.clinic_mgmt.modules.configmgmt.models.SaveConfigReq;
import sentia.aryamba.clinic_mgmt.modules.configmgmt.services.ConfigService;
import sentia.aryamba.clinic_mgmt.modules.configmgmt.services.UpsertConfigService;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentStaff;
import sentia.aryamba.clinic_mgmt.modules.session.services.CurrentActorService;

import java.util.List;

/**
 * REST controller for managing facility-level application configurations.
 * All configurations are facility-specific and automatically scoped to the current staff's facility.
 */
@Tag(name = "App Configuration", description = "Operations for managing facility-level application configurations")
@RestController
@RequestMapping("/configs")
@RequiredArgsConstructor
public class AppConfigController {

    private final ConfigService configService;
    private final UpsertConfigService upsertConfigService;
    private final CurrentActorService currentActorService;

    /**
     * Load all configurations for the current staff's facility.
     */
    @Operation(summary = "Load Configurations", description = "Load all configurations for the current staff's facility")
    @GetMapping
    public ResponseEntity<List<ConfigItem>> loadConfigs(HttpServletRequest request) {
        CurrentStaff staff = currentActorService.requireStaffFromRequest(request);

        List<ConfigEntity> entities = configService.getConfigsByFacility(staff.getFacilityId());
        List<ConfigItem> items = entities.stream().map(this::toConfigItem).toList();

        return ResponseEntity.ok(items);
    }

    /**
     * Load configurations by group for the current staff's facility.
     *
     * @param configGroup The configuration group
     */
    @Operation(summary = "Load Configurations by Group", description = "Load configurations for a specific group within the current staff's facility")
    @GetMapping("/group/{group}")
    public ResponseEntity<List<ConfigItem>> loadConfigsByGroup(HttpServletRequest request, @PathVariable("group") String configGroup) {
        CurrentStaff staff = currentActorService.requireStaffFromRequest(request);

        List<ConfigEntity> entities = configService.getConfigsByFacilityAndGroup(staff.getFacilityId(), configGroup);
        List<ConfigItem> items = entities.stream().map(this::toConfigItem).toList();

        return ResponseEntity.ok(items);
    }

    /**
     * Get a single configuration by key for the current staff's facility.
     *
     * @param configKey The configuration key
     */
    @Operation(summary = "Get Configuration by Key", description = "Get a specific configuration by its key within the current staff's facility")
    @GetMapping("/key/{configKey}")
    public ResponseEntity<ConfigItem> getConfigByKey(HttpServletRequest request, @PathVariable("configKey") String configKey) {
        CurrentStaff staff = currentActorService.requireStaffFromRequest(request);

        ConfigEntity entity = configService.getConfigOrThrow(staff.getFacilityId(), configKey);
        return ResponseEntity.ok(toConfigItem(entity));
    }

    // =========================================================================
    // Save Endpoints
    // =========================================================================

    /**
     * Create a new configuration for the current staff's facility.
     */
    @Operation(summary = "Create Configuration", description = "Create a new configuration for the current staff's facility")
    @PostMapping
    public ResponseEntity<ConfigItem> createConfig(HttpServletRequest request, @Valid @RequestBody SaveConfigReq req) {
        CurrentStaff staff = currentActorService.requireStaffFromRequest(request);

        ConfigDataType dataType = req.getDataType() != null ? req.getDataType() : ConfigDataType.STRING;

        ConfigEntity saved = upsertConfigService.upsert(staff.getFacilityId(),
                req.getConfigKey(), req.getConfigValue(), dataType, req.getConfigGroup());

        return ResponseEntity.ok(toConfigItem(saved));
    }

    /**
     * Update an existing configuration.
     */
    @Operation(summary = "Update Configuration", description = "Update an existing configuration by ID")
    @PutMapping("/{configId}")
    public ResponseEntity<ConfigItem> updateConfig(HttpServletRequest request, @PathVariable("configId") Long configId, @Valid @RequestBody SaveConfigReq req) {
        CurrentStaff staff = currentActorService.requireStaffFromRequest(request);

        // Set the configId from path
        req.setConfigId(configId);

        ConfigDataType dataType = req.getDataType() != null ? req.getDataType() : ConfigDataType.STRING;

        ConfigEntity saved = upsertConfigService.upsert(staff.getFacilityId(), req.getConfigKey(), req.getConfigValue(), dataType, req.getConfigGroup());

        return ResponseEntity.ok(toConfigItem(saved));
    }

    /**
     * Save multiple configurations in batch (create or update) for the current staff's facility.
     */
    @Operation(summary = "Save Configurations (Batch)", description = "Create or update multiple configurations for the current staff's facility")
    @PostMapping("/batch")
    public ResponseEntity<List<ConfigItem>> saveConfigsBatch(HttpServletRequest request, @Valid @RequestBody List<SaveConfigReq> requests) {
        CurrentStaff staff = currentActorService.requireStaffFromRequest(request);
        Long facilityId = staff.getFacilityId();

        List<ConfigItem> savedItems = requests.stream().map(req -> {
            ConfigDataType dataType = req.getDataType() != null ? req.getDataType() : ConfigDataType.STRING;
            ConfigEntity saved = upsertConfigService.upsert(facilityId, req.getConfigKey(), req.getConfigValue(), dataType, req.getConfigGroup());
            return toConfigItem(saved);
        }).toList();

        return ResponseEntity.ok(savedItems);
    }

    // =========================================================================
    // Delete Endpoints
    // =========================================================================

    /**
     * Delete a configuration by ID.
     */
    @Operation(summary = "Delete Configuration", description = "Delete a configuration by its ID")
    @DeleteMapping("/{configId}")
    public ResponseEntity<Void> deleteConfig(HttpServletRequest request, @PathVariable("configId") Long configId) {
        currentActorService.requireStaffFromRequest(request);

        upsertConfigService.delete(configId);
        return ResponseEntity.noContent().build();
    }

    /**
     * Delete a configuration by key within the current staff's facility.
     *
     * @param configKey The configuration key
     */
    @Operation(summary = "Delete Configuration by Key", description = "Delete a configuration by its key within the current staff's facility")
    @DeleteMapping("/key/{configKey}")
    public ResponseEntity<Void> deleteConfigByKey(HttpServletRequest request, @PathVariable("configKey") String configKey) {
        CurrentStaff staff = currentActorService.requireStaffFromRequest(request);

        upsertConfigService.delete(staff.getFacilityId(), configKey);
        return ResponseEntity.noContent().build();
    }

    // =========================================================================
    // Private Helpers
    // =========================================================================

    private ConfigItem toConfigItem(ConfigEntity entity) {
        return ConfigItem.builder()
                .configId(entity.getConfigId())
                .facilityId(entity.getFacilityId())
                .configKey(entity.getConfigKey())
                .configValue(entity.getConfigValue())
                .dataType(entity.getDataType())
                .configGroup(entity.getConfigGroup())
                .updatedAt(entity.getUpdatedAt())
                .build();
    }
}
