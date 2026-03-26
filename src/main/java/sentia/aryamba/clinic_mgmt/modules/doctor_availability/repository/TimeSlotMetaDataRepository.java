package sentia.aryamba.clinic_mgmt.modules.doctor_availability.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import sentia.aryamba.clinic_mgmt.modules.doctor_availability.entity.DoctorTimeslot;
import sentia.aryamba.clinic_mgmt.modules.doctor_availability.entity.TimeslotsMetadataEntity;

import java.util.Optional;

public interface TimeSlotMetaDataRepository  extends JpaRepository<TimeslotsMetadataEntity, Long> {

    @Query("""
        SELECT MAX(t.lastGeneratedAvailabilityId)
        FROM TimeslotsMetadataEntity t where t.isActive = true
    """)
    Long findMaxLastGeneratedAvailabilityIdAndIsActiveTrue();


    TimeslotsMetadataEntity findTopByDoctorIdAndIsActiveTrueOrderByCreatedAtDesc(Long doctorId);

    Optional<TimeslotsMetadataEntity> findByLastGeneratedAvailabilityId(Long availabilityId);

    TimeslotsMetadataEntity findTopByLastGeneratedAvailabilityIdAndIsActiveTrueOrderByCreatedAtDesc(Long availabilityId);
}
