package sentia.aryamba.clinic_mgmt.modules.facilitymgmt.repos;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import sentia.aryamba.clinic_mgmt.modules.facilitymgmt.entity.FacilityEntity;

@Repository
public interface FacilityRepo extends JpaRepository<FacilityEntity, Long> {



}
