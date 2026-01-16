package sentia.aryamba.clinic_mgmt.modules.doctor_availability.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import sentia.aryamba.clinic_mgmt.modules.doctor_availability.entity.DoctorTimeslot;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

@Repository
public interface DoctorTimeslotRepository extends JpaRepository<DoctorTimeslot, Long> {

    List<DoctorTimeslot> findByDoctorId(Long doctorId);

    List<DoctorTimeslot> findByDoctorIdAndSlotDateBetween(Long doctorId, LocalDate start, LocalDate end);

    void deleteByDoctorIdAndSlotDateBetween(Long doctorId, LocalDate start, LocalDate end);

    List<DoctorTimeslot> findByDoctorIdAndIsActiveAndSlotDateAndSlotStartBetweenAndSlotEndBetween(
            Long doctorId,
            boolean isActive,
            LocalDate slotDate,
            LocalDateTime startFrom,
            LocalDateTime startTo,
            LocalDateTime endFrom,
            LocalDateTime endTo
    );

    List<DoctorTimeslot> findBySlotDateAndIsActiveTrue(LocalDate date);
}