package sentia.aryamba.clinic_mgmt.modules.doctor_availability.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import sentia.aryamba.clinic_mgmt.modules.doctor_availability.entity.DoctorTimeslot;
import sentia.aryamba.clinic_mgmt.modules.doctor_availability.entity.TimeslotsMetadataEntity;

public interface TimeSlotMetaDataRepository  extends JpaRepository<TimeslotsMetadataEntity, Long> {
}
