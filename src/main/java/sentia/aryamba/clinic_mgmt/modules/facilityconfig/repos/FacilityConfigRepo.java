package sentia.aryamba.clinic_mgmt.modules.facilityconfig.repos;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import sentia.aryamba.clinic_mgmt.modules.facilityconfig.entity.FacilityConfigEntity;

import java.util.Optional;

@Repository
public interface FacilityConfigRepo extends JpaRepository<FacilityConfigEntity, String> {
    Optional<FacilityConfigEntity> findByFacilityId(Long facilityId);
    boolean existsByFacilityId(Long facilityId);
    void deleteByFacilityId(Long facilityId);
}
