package sentia.aryamba.clinic_mgmt.modules.patientmedicalhistory.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import sentia.aryamba.clinic_mgmt.modules.patientmedicalhistory.entity.MedHistEntity;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.RoleEntity;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.repos.QueryRolesRepo;

import java.util.List;
import java.util.Optional;

@Repository
public interface MedHistRepo  extends JpaRepository<MedHistEntity, Long> {
    List<MedHistEntity> findByFacilityIdAndBranchIdAndMedWomanid(Long facilityId, Long branchId, String id);
}
