package sentia.aryamba.clinic_mgmt.modules.doctor_availability.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import sentia.aryamba.clinic_mgmt.modules.doctor_availability.dto.DoctorAvailabilityDTO;

public interface DoctorAvailabilityService {

    DoctorAvailabilityDTO createDoctorAvailability(DoctorAvailabilityDTO dto);

    DoctorAvailabilityDTO updateDoctorAvailability(Integer availabilityId, DoctorAvailabilityDTO dto);

    DoctorAvailabilityDTO getDoctorAvailabilityById(Integer availabilityId);

    void deleteDoctorAvailability(Integer availabilityId);

    Page<DoctorAvailabilityDTO> searchDoctorAvailability(String doctorId,
                                                         String dayOfWeek,
                                                         Boolean isActive,
                                                         Pageable pageable);
}