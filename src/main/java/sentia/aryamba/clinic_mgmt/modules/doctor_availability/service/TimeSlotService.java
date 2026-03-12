package sentia.aryamba.clinic_mgmt.modules.doctor_availability.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import sentia.aryamba.clinic_mgmt.modules.doctor_availability.repository.DoctorTimeslotRepository;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class TimeSlotService {

    private final DoctorTimeslotRepository doctorTimeslotRepository;

    public boolean areSlotsBooked(Long doctorId, LocalDateTime start, LocalDateTime end) {

        return doctorTimeslotRepository
                .existsByDoctorIdAndStatusAndIsActiveTrueAndSlotStartBetween(
                        doctorId,"Booked",
                        start,
                        end
                );
    }
}
