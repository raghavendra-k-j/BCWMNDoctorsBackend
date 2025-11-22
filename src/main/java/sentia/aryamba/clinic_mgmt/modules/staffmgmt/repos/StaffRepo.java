package sentia.aryamba.clinic_mgmt.modules.staffmgmt.repos;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.StaffEntity;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.StaffActor;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

@Repository
public interface StaffRepo extends JpaRepository<StaffEntity, Long>, QueryStaffsRepo {

    Optional<StaffEntity> findFirstByFacilityIdAndBranchIdAndEmailIgnoreCase(Long facilityId, Long branchId, String email);

    Optional<StaffEntity> findFirstByFacilityIdAndBranchIdAndPhone(Long facilityId, Long branchId, String phone);

    Optional<StaffEntity> findFirstByFacilityIdAndBranchIdAndUsernameIgnoreCase(Long facilityId, Long branchId, String username);

    @Query("SELECT new sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.StaffActor(s.staffId, s.firstName, s.lastName, s.email) FROM StaffEntity s WHERE s.staffId = :staffId")
    Optional<StaffActor> findStaffActorById(Long staffId);

    @Query("""
                SELECT new sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.StaffActor(s.staffId, s.firstName, s.lastName, s.email)
                FROM StaffEntity s WHERE s.staffId IN :ids
            """)
    List<StaffActor> findAllStaffActorByIdIn(@Param("ids") Collection<Long> ids);


    Optional<StaffEntity> findByFacilityIdAndBranchIdAndStaffId(Long facilityId, Long branchId, Long staffId);

    Optional<StaffEntity> findByStaffIdAndFacilityId(Long staffId, Long facilityId);
}
