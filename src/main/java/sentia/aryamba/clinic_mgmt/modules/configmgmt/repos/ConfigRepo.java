package sentia.aryamba.clinic_mgmt.modules.configmgmt.repos;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import sentia.aryamba.clinic_mgmt.modules.configmgmt.entity.ConfigEntity;

import java.util.List;
import java.util.Optional;

/**
 * Repository for configuration entities.
 */
@Repository
public interface ConfigRepo extends JpaRepository<ConfigEntity, Long> {

    Optional<ConfigEntity> findByFacilityIdAndConfigKey(Long facilityId, String configKey);

    List<ConfigEntity> findByFacilityId(Long facilityId);

    boolean existsByFacilityIdAndConfigKey(Long facilityId, String configKey);

    void deleteByFacilityIdAndConfigKey(Long facilityId, String configKey);

    List<ConfigEntity> findByFacilityIdAndConfigGroup(Long facilityId, String configGroup);
}
