package sentia.aryamba.clinic_mgmt.modules.session.repos;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import sentia.aryamba.clinic_mgmt.modules.session.entities.AccountSetupEntity;

import java.util.Optional;

@Repository
public interface AccountSetupRepo extends JpaRepository<AccountSetupEntity, Long> {


    Optional<AccountSetupEntity> findByToken(String token);

    Optional<AccountSetupEntity> findByFacilityIdAndToken(Long facilityId, String token);

    /**
     * Find the most recent valid (non-invalidated) account setup for a staff member.
     */
    Optional<AccountSetupEntity> findFirstByFacilityIdAndStaffIdAndIsInvalidatedFalseOrderByCreatedAtDesc(Long facilityId, Long staffId);

    /**
     * Find the most recent valid (non-invalidated) account setup for a patient.
     */
    Optional<AccountSetupEntity> findFirstByFacilityIdAndPatientIdAndIsInvalidatedFalseOrderByCreatedAtDesc(Long facilityId, String patientId);

    /**
     * Invalidate all account setup tokens for a staff member.
     */
    @SuppressWarnings("UnusedReturnValue")
    @Modifying
    @Query("UPDATE AccountSetupEntity a SET a.isInvalidated = true, a.updatedAt = CURRENT_TIMESTAMP WHERE a.facilityId = :facilityId AND a.staffId = :staffId AND a.isInvalidated = false")
    int invalidateAllForStaff(Long facilityId, Long staffId);

    /**
     * Invalidate all account setup tokens for a patient.
     */
    @SuppressWarnings("UnusedReturnValue")
    @Modifying
    @Query("UPDATE AccountSetupEntity a SET a.isInvalidated = true, a.updatedAt = CURRENT_TIMESTAMP WHERE a.facilityId = :facilityId AND a.patientId = :patientId AND a.isInvalidated = false")
    int invalidateAllForPatient(Long facilityId, String patientId);


    //#region Find Latest with Fallback
    @Query("""
            SELECT a FROM AccountSetupEntity a
            WHERE a.facilityId = :facilityId
            AND a.staffId = :staffId
            ORDER BY
                CASE WHEN a.isInvalidated = false THEN 0 ELSE 1 END,
                a.createdAt DESC,
                a.accountSetupId DESC
            """)
    Page<AccountSetupEntity> findByFacilityIdAndStaffIdPageable(
            @Param("facilityId") Long facilityId,
            @Param("staffId") Long staffId,
            Pageable pageable
    );

    default Optional<AccountSetupEntity> findFirstByFacilityIdAndStaffId(Long facilityId, Long staffId) {
        return findByFacilityIdAndStaffIdPageable(facilityId, staffId, PageRequest.of(0, 1))
                .getContent()
                .stream()
                .findFirst();
    }


    @Query("""
            SELECT a FROM AccountSetupEntity a
            WHERE a.facilityId = :facilityId
            AND a.patientId = :patientId
            ORDER BY
                CASE WHEN a.isInvalidated = false THEN 0 ELSE 1 END,
                a.createdAt DESC,
                a.accountSetupId DESC
            """)
    Page<AccountSetupEntity> findByFacilityIdAndPatientIdPageable(
            @Param("facilityId") Long facilityId,
            @Param("patientId") String patientId,
            Pageable pageable
    );

    default Optional<AccountSetupEntity> findFirstByFacilityIdAndPatientId(Long facilityId, String patientId) {
        return findByFacilityIdAndPatientIdPageable(facilityId, patientId, PageRequest.of(0, 1))
                .getContent()
                .stream()
                .findFirst();
    }
    //#endregion


}