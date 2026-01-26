package sentia.aryamba.clinic_mgmt.modules.appointments.repos;

import jakarta.validation.constraints.NotNull;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.ApptPaymentEntity;

import java.util.List;
import java.util.Optional;
import java.util.Set;

@Repository
public interface ApptPaymentRepo extends JpaRepository<ApptPaymentEntity, Long> {

    /**
     * Finds the appointment ID associated with the given payment gateway order ID.
     * Code Review: COMPLETED
     */
    @Query("SELECT p.apptId FROM ApptPaymentEntity p WHERE p.pgOrderId = :pgOrderId")
    Optional<Long> findApptIdByPgOrderId(@Param("pgOrderId") String pgOrderId);

    /**
     * Finds the facility ID associated with the given payment gateway order ID.
     * Code Review: COMPLETED
     */
    @Query("SELECT a.facilityId FROM ApptEntity a JOIN ApptPaymentEntity p ON a.apptId = p.apptId WHERE p.pgOrderId = :pgOrderId")
    Optional<Long> findFacilityIdByPgOrderId(@Param("pgOrderId") String pgOrderId);


    /**
     * Finds existing appointment payment IDs from the provided list.
     * Code Review: COMPLETED
     */
    @Query("SELECT p.apptPaymentId FROM ApptPaymentEntity p WHERE p.apptPaymentId IN :ids")
    Set<Long> findExistingIdsByIdIn(@Param("ids") List<Long> ids);

    /**
     * Finds the appointment payment entity by appointment ID.
     * Code Review: COMPLETED
     */
    Optional<ApptPaymentEntity> findByApptId(@NotNull Long apptId);
}

