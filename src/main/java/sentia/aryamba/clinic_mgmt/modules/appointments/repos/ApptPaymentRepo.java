package sentia.aryamba.clinic_mgmt.modules.appointments.repos;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.ApptPaymentEntity;

import java.util.List;
import java.util.Optional;
import java.util.Set;

@Repository
public interface ApptPaymentRepo extends JpaRepository<ApptPaymentEntity, Long> {
	Optional<ApptPaymentEntity> findFirstByApptId(Long apptId);
	
	/**
	 * Find the latest payment for an appointment (ordered by created date descending).
	 * Used for refund processing.
	 */
	Optional<ApptPaymentEntity> findFirstByApptIdOrderByCreatedAtDesc(Long apptId);

	/**
	 * Fetches payment by ID with PESSIMISTIC_WRITE lock.
	 * Prevents concurrent modifications during payment capture/update operations.
	 */
	@Lock(LockModeType.PESSIMISTIC_WRITE)
	@Query("SELECT p FROM ApptPaymentEntity p WHERE p.apptPaymentId = :apptPaymentId")
	Optional<ApptPaymentEntity> findByIdWithLock(@Param("apptPaymentId") Long apptPaymentId);

	/**
	 * Fetches payment by PG Order ID with PESSIMISTIC_WRITE lock.
	 * Used for webhook processing to prevent race conditions.
	 */
	@Lock(LockModeType.PESSIMISTIC_WRITE)
	@Query("SELECT p FROM ApptPaymentEntity p WHERE p.pgOrderId = :pgOrderId")
	Optional<ApptPaymentEntity> findByPgOrderIdWithLock(@Param("pgOrderId") String pgOrderId);


	//#region Exclusive Write Lock Methods (FOR UPDATE)

	/**
	 * Acquires an EXCLUSIVE WRITE LOCK (SELECT ... FOR UPDATE) on the payment row by apptId.
	 * Code Review: COMPLETED
	 */
	@Lock(LockModeType.PESSIMISTIC_WRITE)
	@Query("SELECT p FROM ApptPaymentEntity p WHERE p.apptId = :apptId")
	Optional<ApptPaymentEntity> findByApptIdForExclusiveWrite(@Param("apptId") Long apptId);

	/**
	 * Acquires an EXCLUSIVE WRITE LOCK (SELECT ... FOR UPDATE) on the payment row by PG Order ID.
	 * Code Review: COMPLETED
	 */
	@Lock(LockModeType.PESSIMISTIC_WRITE)
	@Query("SELECT p FROM ApptPaymentEntity p WHERE p.pgOrderId = :pgOrderId")
	Optional<ApptPaymentEntity> findByPgOrderIdForExclusiveWrite(@Param("pgOrderId") String pgOrderId);


	//#region Lock-Free Helper Queries (for pre-validation before locking)

	/**
	 * Code Review: COMPLETED
	 */
	@Query("SELECT p.apptId FROM ApptPaymentEntity p WHERE p.pgOrderId = :pgOrderId")
	Optional<Long> findApptIdByPgOrderId(@Param("pgOrderId") String pgOrderId);

	/**
	 * Code Review: COMPLETED
	 */
	@Query("SELECT a.facilityId FROM ApptEntity a JOIN ApptPaymentEntity p ON a.apptId = p.apptId WHERE p.pgOrderId = :pgOrderId")
	Optional<Long> findFacilityIdByPgOrderId(@Param("pgOrderId") String pgOrderId);



	/**
	 * Finds which of the given IDs already exist in the database.
	 * Used for efficient batch collision checking during ID generation.
	 * Code Review: COMPLETED
	 */
	@Query("SELECT p.apptPaymentId FROM ApptPaymentEntity p WHERE p.apptPaymentId IN :ids")
	Set<Long> findExistingIdsByIdIn(@Param("ids") List<Long> ids);

}

