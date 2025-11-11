package sentia.aryamba.clinic_mgmt.modules.patientanc.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import sentia.aryamba.clinic_mgmt.modules.patientanc.entity.ANC;

import java.util.List;

public interface ANCRepository extends JpaRepository<ANC,Integer> {
    boolean existsByAncWomanidAndAncVisitid(String ancWomanid, Integer ancVisitid);

    List<ANC> findByFacilityIdAndBranchIdAndAncWomanid(Long facilityId, Long branchId, String id);
}
