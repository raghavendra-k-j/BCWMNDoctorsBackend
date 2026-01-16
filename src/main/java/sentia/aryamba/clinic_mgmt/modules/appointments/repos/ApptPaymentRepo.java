package sentia.aryamba.clinic_mgmt.modules.appointments.repos;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.ApptPaymentEntity;

import java.util.Optional;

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
}

