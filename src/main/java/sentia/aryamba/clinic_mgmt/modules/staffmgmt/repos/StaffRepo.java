package sentia.aryamba.clinic_mgmt.modules.staffmgmt.repos;

import jakarta.validation.constraints.NotNull;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import sentia.aryamba.clinic_mgmt.modules.patientvisit.models.VisitListItemDTO;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.StaffEntity;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.StaffActor;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.Set;

@Repository
public interface StaffRepo extends JpaRepository<StaffEntity, Long>, QueryStaffsRepo {


    Optional<StaffEntity> findByStaffId(Long staffId);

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

    Optional<StaffEntity> findByFacilityIdAndStaffId(Long facilityId, Long staffId);

    boolean existsByFacilityIdAndStaffId(@NotNull Long facilityId, @NotNull Long doctorId);
    boolean existsByFacilityIdAndUsernameIgnoreCase(Long facilityId, String username);
    boolean existsByFacilityIdAndUsernameIgnoreCaseAndStaffIdNot(Long facilityId, String username, Long staffId);
    boolean existsByFacilityIdAndEmail(Long facilityId, String email);
    boolean existsByFacilityIdAndEmailAndStaffIdNot(Long facilityId, String email, Long staffId);
    boolean existsByFacilityIdAndPhone(Long facilityId, String phone);
    boolean existsByFacilityIdAndPhoneAndStaffIdNot(Long facilityId, String phone, Long staffId);

    Optional<StaffEntity> findFirstByFacilityIdAndEmailIgnoreCase(Long facilityId, String email);
    Optional<StaffEntity> findFirstByFacilityIdAndPhone(Long facilityId, String phone);
    Optional<StaffEntity> findFirstByFacilityIdAndUsernameIgnoreCase(Long facilityId, String username);


    Optional<StaffEntity> findByFacilityIdAndStaffIdAndIsActiveTrue(@NotNull Long facilityId, @NotNull Long staffId);


    Optional<StaffEntity> findByStaffIdAndRoleId(Long userId, Integer roleId);

    @Query("SELECT s FROM StaffEntity s WHERE s.staffId = :staffId AND s.isActive = true")
    Optional<StaffEntity> findByStaffIdAndIsActiveTrue(@NotNull Long staffId);


    Optional<StaffEntity> findFirstByEmailOrPhone(String email,String phone);

    /**
     * Finds which of the given IDs already exist in the database.
     * Used for efficient batch collision checking during ID generation.
     * Code Review: COMPLETED
     */
    @Query("SELECT s.staffId FROM StaffEntity s WHERE s.staffId IN :ids")
    Set<Long> findExistingIdsByIdIn(@Param("ids") List<Long> ids);

    Optional<StaffEntity> findTopByRoleIdAndIsActiveTrue(Long roleId);

    @Query("""
SELECT s 
FROM StaffEntity s 
JOIN RoleEntity r ON s.roleId = r.roleId
WHERE s.facilityId = :facilityId 
  AND r.name = 'Admin' 
  AND s.isActive = true
""")
    Optional<StaffEntity> findFirstAdminByFacilityId(@Param("facilityId") Long facilityId);

   /* @Query("SELECT s FROM StaffEntity s join RoleEntity r on s.roleId = r.roleId WHERE s.facilityId = :facilityId AND r.name = 'Admin' AND s.isActive = true ")
    Optional<StaffEntity> findAdminByStaffIdAndIsActiveTrue(@NotNull Long facilityId,
                                                            Pageable pageable);*/

    /*@Query("""
        SELECT new sentia.aryamba.clinic_mgmt.modules.facilitymgmt.models.FacilityDetailsWithAdminDetails(
            v.visitId,
            v.consultationMode,
            d.firstName,
            v.visitCategory,
            v.visitType,
              v.visitTime,
            v.complaints,
            v.diagnosis,
            v.followupDate,
            v.visitDate,
            v.risks,
            v.planOfManagement

        )
        FROM FacilityEntity f
        LEFT JOIN StaffEntity s ON f.facilityId = s.facilityId
        WHERE v.patientId = :patientId
        ORDER BY v.visitId DESC
    """)
    List<VisitListItemDTO> getVisitList(@Param("patientId") String patientId);*/
}
