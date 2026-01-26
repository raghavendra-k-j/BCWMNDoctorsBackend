package sentia.aryamba.clinic_mgmt.modules.slotmgmt.repos;

import org.springframework.data.jpa.repository.JpaRepository;
import sentia.aryamba.clinic_mgmt.modules.slotmgmt.entity.DoctorSlotEntity;

import java.util.Optional;

public interface DoctorSlotRepo extends JpaRepository<DoctorSlotEntity, Long>, QueryDoctorSlotRepo {

    /**
     * Find the slot by facility id and slot id
     * Code Review: COMPLETED
     */
    Optional<DoctorSlotEntity> findByFacilityIdAndSlotId(Long facilityId, Long slotId);
}

