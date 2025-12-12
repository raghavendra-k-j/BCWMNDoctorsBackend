package sentia.aryamba.clinic_mgmt.modules.configmgmt.repos;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import sentia.aryamba.clinic_mgmt.modules.configmgmt.entity.ConfigEntity;

import java.util.List;
import java.util.Optional;

/**
 * Repository for facility-level configuration entities.
 */
@Repository
public interface ConfigRepo extends JpaRepository<ConfigEntity, Long> {

    /**
     * Find a configuration by facility ID and config key.
     */
    Optional<ConfigEntity> findByFacilityIdAndConfigKey(Long facilityId, String configKey);

    /**
     * Find all configurations for a specific facility.
     */
    List<ConfigEntity> findByFacilityId(Long facilityId);

    /**
     * Check if a configuration exists for a facility and key.
     */
    boolean existsByFacilityIdAndConfigKey(Long facilityId, String configKey);

    /**
     * Delete a configuration by facility ID and config key.
     */
    void deleteByFacilityIdAndConfigKey(Long facilityId, String configKey);

    /**
     * Find all configurations by facility ID and config group.
     */
    List<ConfigEntity> findByFacilityIdAndConfigGroup(Long facilityId, String configGroup);
}
