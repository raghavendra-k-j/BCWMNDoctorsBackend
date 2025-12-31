package sentia.aryamba.clinic_mgmt.modules.facilitymgmt.repos;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;
import sentia.aryamba.clinic_mgmt.modules.facilitymgmt.entity.FacilityEntity;

import java.util.Optional;

@Repository
public interface FacilityRepo extends JpaRepository<FacilityEntity, Long>,
        JpaSpecificationExecutor<FacilityEntity> {

    boolean existsByFacilityIdAndIsActiveTrue(Long facilityId);

    Optional<FacilityEntity> findTopByFacilityId(Long facilityId);
}
