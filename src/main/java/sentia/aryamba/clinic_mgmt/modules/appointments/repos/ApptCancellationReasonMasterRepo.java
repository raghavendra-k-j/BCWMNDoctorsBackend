package sentia.aryamba.clinic_mgmt.modules.appointments.repos;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.ApptCancellationReasonMasterEntity;

import java.util.List;
import java.util.Optional;

@Repository
public interface ApptCancellationReasonMasterRepo extends JpaRepository<ApptCancellationReasonMasterEntity, Long> {

    Optional<ApptCancellationReasonMasterEntity> findByFacilityIdAndApptCancellationReasonCodeAndIsActiveTrue(
            Long facilityId,
            String apptCancellationReasonCode
    );

    List<ApptCancellationReasonMasterEntity> findAllByFacilityIdAndIsActiveTrueAndShowToStaffTrueOrderByStaffDisplayOrderAscLabelAsc(
            Long facilityId
    );

    List<ApptCancellationReasonMasterEntity> findAllByFacilityIdAndIsActiveTrueAndShowToPatientTrueOrderByPatientDisplayOrderAscLabelAsc(
            Long facilityId
    );

    List<ApptCancellationReasonMasterEntity> findAllByFacilityIdAndIsActiveTrueAndShowInAvailabilityModificationTrueOrderByAvailabilityModificationDisplayOrderAscLabelAsc(
            Long facilityId
    );
}
