package sentia.aryamba.clinic_mgmt.modules.facilityStaff.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import sentia.aryamba.clinic_mgmt.modules.facilityStaff.entity.FacilityStaff;

@Repository
public interface FacilityStaffRepo extends JpaRepository<FacilityStaff, Long> {
    List<FacilityStaff> findByFacilityId_FacilityId(Integer facilityId);

    Optional<FacilityStaff> findByUserId(String userId);
}
